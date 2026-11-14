package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Classificazione;
import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.Organizzazione;
import it.degiorgi.notifiche_nis2.domain.StatoDocumento;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
import it.degiorgi.notifiche_nis2.dto.RiclassificazioneInfo;
import it.degiorgi.notifiche_nis2.exception.ConflittoException;
import it.degiorgi.notifiche_nis2.exception.DocumentoIncompletoException;
import it.degiorgi.notifiche_nis2.exception.RisorsaNonTrovataException;
import it.degiorgi.notifiche_nis2.repository.DocumentoRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Gestione dei tre adempimenti (più relazioni intermedie e sui progressi):
 * bozze, riuso dei dati, validazione differenziata, invio con snapshot immutabile.
 */
@Service
@Transactional
public class DocumentoService {

    public static final String SCHEMA_SNAPSHOT = "pw29-notifica-incidente/1.0";

    private final DocumentoRepository documenti;
    private final IncidenteService incidenti;
    private final ClassificazioneService classificazioni;
    private final ScadenzeService scadenze;
    private final AuditService audit;
    private final Validator validator;
    private final JsonMapper json;

    public DocumentoService(DocumentoRepository documenti, IncidenteService incidenti,
                            ClassificazioneService classificazioni,
                            ScadenzeService scadenze,
                            AuditService audit, Validator validator, JsonMapper json) {
        this.documenti = documenti;
        this.incidenti = incidenti;
        this.classificazioni = classificazioni;
        this.scadenze = scadenze;
        this.audit = audit;
        this.validator = validator;
        this.json = json;
    }

    // ------------------------------------------------------------------ lettura

    @Transactional(readOnly = true)
    public Documento trova(Long documentoId) {
        return documenti.findById(documentoId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Documento " + documentoId + " non trovato"));
    }

    /** JSON strutturato: lo snapshot congelato se inviato, altrimenti la bozza corrente. */
    @Transactional(readOnly = true)
    public String json(Long documentoId) {
        Documento d = trova(documentoId);
        if (d.isInviato()) return d.getSnapshot();
        return scrivi(costruisciSnapshot(d, leggi(d.getContenuto()), null));
    }

    /**
     * Riuso dei dati: restituisce il contenuto proposto per un adempimento,
     * partendo dalla bozza esistente o, se assente, dal documento precedente della catena
     * (pre-notifica -> notifica -> relazioni).
     */
    @Transactional(readOnly = true)
    public DatiDocumento precompila(Long incidenteId, TipoDocumento tipo) {
        Incidente incidente = incidenti.trova(incidenteId);
        DatiDocumento dati = new DatiDocumento();
        dati.setDescrizioneSintetica(incidente.getTitolo());

        Optional<Documento> bozza = ultimo(incidenteId, tipo).filter(d -> !d.isInviato());
        if (bozza.isPresent()) {
            dati.unisci(leggi(bozza.get().getContenuto()));
        } else if (tipo.precedente() != null) {
            ultimo(incidenteId, tipo.precedente()).ifPresent(p -> dati.unisci(leggi(p.getContenuto())));
        }
        compilaCampiDiSistema(incidenteId, dati);
        return dati;
    }

    // ------------------------------------------------------------------ bozze

    public Documento salvaBozza(Long incidenteId, TipoDocumento tipo, DatiDocumento input, String utente) {
        Incidente incidente = incidenti.trova(incidenteId);
        verificaFlussoAttivo(incidente);

        Optional<Documento> ultimo = ultimo(incidenteId, tipo);
        Documento doc;
        if (ultimo.isPresent() && !ultimo.get().isInviato()) {
            doc = ultimo.get();                                   // aggiorno la bozza esistente
        } else if (ultimo.isPresent() && !tipo.isMultiplo()) {
            throw new ConflittoException(tipo.getEtichetta() + " già inviata ("
                    + ultimo.get().getCodiceVersione() + "): il documento trasmesso è immutabile");
        } else {
            doc = nuovo(incidente, tipo, ultimo.map(Documento::getNumeroVersione).orElse(0) + 1);
        }

        DatiDocumento dati = precompila(incidenteId, tipo);       // riuso dei dati già inseriti
        dati.unisci(input);                                       // modifiche dell'operatore
        doc.setContenuto(scrivi(dati));
        doc.setScadenza(scadenze.termine(tipo, incidente.getMomentoConoscenza(), notificaInviataIl(incidenteId)));
        doc.setAggiornatoIl(LocalDateTime.now());
        Documento salvato = documenti.save(doc);
        audit.registra(utente, "SALVA_BOZZA", "Documento", salvato.getId(), salvato.getCodiceVersione());
        return salvato;
    }

    // ------------------------------------------------------------------ invio

    /**
     * Valida la bozza con il gruppo dell'adempimento e la congela:
     * snapshot JSON + hash SHA-256 + stato INVIATO. Da qui il documento è immutabile.
     */
    public Documento invia(Long incidenteId, TipoDocumento tipo, String utente) {
        Incidente incidente = incidenti.trova(incidenteId);
        verificaFlussoAttivo(incidente);

        Documento doc = ultimo(incidenteId, tipo).filter(d -> !d.isInviato())
                .orElseThrow(() -> new RisorsaNonTrovataException(
                        "Nessuna bozza di " + tipo.getEtichetta() + " da inviare"));

        TipoDocumento prerequisito = tipo.richiedeInviato();
        if (prerequisito != null && notInviato(incidenteId, prerequisito)) {
            throw new ConflittoException("Prima va inviata la " + prerequisito.getEtichetta());
        }

        DatiDocumento dati = leggi(doc.getContenuto());
        compilaCampiDiSistema(incidenteId, dati);

        List<String> mancanti = valida(tipo, dati);
        if (!mancanti.isEmpty()) {
            throw new DocumentoIncompletoException(tipo.name(), mancanti);
        }

        Classificazione classificazione = classificazioni.corrente(incidenteId).orElse(null);
        LocalDateTime adesso = LocalDateTime.now();
        doc.setInviatoIl(adesso);
        doc.setStato(StatoDocumento.INVIATO);
        doc.setClassificazione(classificazione);
        doc.setContenuto(scrivi(dati));
        String snapshot = scrivi(costruisciSnapshot(doc, dati, classificazione));
        doc.setSnapshot(snapshot);
        doc.setHashSha256(sha256(snapshot));
        doc.setAggiornatoIl(adesso);

        audit.registra(utente, "INVIA_DOCUMENTO", "Documento", doc.getId(),
                doc.getCodiceVersione() + " hash=" + doc.getHashSha256());
        return doc;
    }

    /**
     * Validazione differenziata: applica SOLO il gruppo dell'adempimento.
     * Restituisce i campi mancanti (lista vuota = documento completo).
     */
    public List<String> valida(TipoDocumento tipo, DatiDocumento dati) {
        Set<ConstraintViolation<DatiDocumento>> violazioni = validator.validate(dati, tipo.getGruppoValidazione());
        List<String> mancanti = new ArrayList<>(violazioni.stream()
                .map(v -> v.getPropertyPath().toString())
                .sorted()
                .toList());
        if (tipo == TipoDocumento.RELAZIONE_FINALE
                && dati.getStatoGestione() == DatiDocumento.StatoGestione.IN_CORSO) {
            mancanti.add("statoGestione (incidente ancora in corso: inviare una RELAZIONE_PROGRESSI;"
                    + " la relazione finale va inviata entro un mese dalla conclusione)");
        }
        return mancanti;
    }

    // ------------------------------------------------------------------ supporto

    private void verificaFlussoAttivo(Incidente incidente) {
        if (!Boolean.TRUE.equals(incidente.getSignificativo())) {
            throw new ConflittoException("L'incidente " + incidente.getCodice()
                    + " non supera i criteri di significatività: il flusso di notifica non è attivo");
        }
    }

    private void compilaCampiDiSistema(Long incidenteId, DatiDocumento dati) {
        dati.setClassificazioneCodice(classificazioni.corrente(incidenteId)
                .map(c -> c.getVoce().getCodice()).orElse(null));
        dati.setStoricoClassificazioni(classificazioni.storico(incidenteId));
    }

    private Documento nuovo(Incidente incidente, TipoDocumento tipo, int numeroVersione) {
        Documento d = new Documento();
        d.setIncidente(incidente);
        d.setTipo(tipo);
        d.setNumeroVersione(numeroVersione);
        d.setCodiceVersione(incidente.getCodice() + "/" + tipo.getSigla() + "/v" + numeroVersione);
        d.setStato(StatoDocumento.BOZZA);
        d.setCreatoIl(LocalDateTime.now());
        return d;
    }

    private Optional<Documento> ultimo(Long incidenteId, TipoDocumento tipo) {
        return documenti.findByIncidenteIdAndTipoOrderByNumeroVersioneDesc(incidenteId, tipo).stream().findFirst();
    }

    private boolean notInviato(Long incidenteId, TipoDocumento tipo) {
        return documenti.findFirstByIncidenteIdAndTipoAndStatoOrderByNumeroVersioneDesc(
                incidenteId, tipo, StatoDocumento.INVIATO).isEmpty();
    }

    private LocalDateTime notificaInviataIl(Long incidenteId) {
        return documenti.findFirstByIncidenteIdAndTipoAndStatoOrderByNumeroVersioneDesc(
                        incidenteId, TipoDocumento.NOTIFICA, StatoDocumento.INVIATO)
                .map(Documento::getInviatoIl).orElse(null);
    }

    /** Struttura del documento esportato in JSON (e base del PDF). */
    private Map<String, Object> costruisciSnapshot(Documento d, DatiDocumento dati, Classificazione c) {
        Incidente i = d.getIncidente();
        Organizzazione o = i.getServizio().getOrganizzazione();
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("schema", SCHEMA_SNAPSHOT);

        Map<String, Object> documento = new LinkedHashMap<>();
        documento.put("codiceVersione", d.getCodiceVersione());
        documento.put("tipo", d.getTipo().name());
        documento.put("adempimento", d.getTipo().getEtichetta());
        documento.put("numeroVersione", d.getNumeroVersione());
        documento.put("stato", d.getStato().name());
        documento.put("scadenza", d.getScadenza());
        documento.put("inviatoIl", d.getInviatoIl());
        s.put("documento", documento);

        Map<String, Object> org = new LinkedHashMap<>();
        org.put("denominazione", o.getDenominazione());
        org.put("settore", o.getSettore());
        org.put("tipoSoggetto", o.getTipoSoggetto().name());
        org.put("referenteCsirt", o.getReferenteCsirt());
        s.put("organizzazione", org);

        Map<String, Object> inc = new LinkedHashMap<>();
        inc.put("codice", i.getCodice());
        inc.put("titolo", i.getTitolo());
        inc.put("servizioCoinvolto", i.getServizio().getNome());
        inc.put("momentoConoscenza", i.getMomentoConoscenza());
        inc.put("utentiImpattati", i.getUtentiImpattati());
        inc.put("durataInterruzioneMinuti", i.getDurataInterruzioneMinuti());
        inc.put("datiPersonaliCoinvolti", i.isDatiPersonaliCoinvolti());
        inc.put("datiPagamentoCoinvolti", i.isDatiPagamentoCoinvolti());
        inc.put("criteriSignificativitaSoddisfatti", i.getRegoleAttivate());
        s.put("incidente", inc);

        if (c != null) {
            Map<String, Object> cl = new LinkedHashMap<>();
            cl.put("versioneClassificazione", c.getNumeroVersione());
            cl.put("codice", c.getVoce().getCodice());
            cl.put("descrizione", c.getVoce().getDescrizione());
            cl.put("versioneTassonomia", c.getVoce().getVersione().getCodice());
            s.put("classificazione", cl);
        }

        s.put("dati", dati);

        // La relazione finale espone esplicitamente i cambi di classificazione:
        // precedente, nuova, momento e motivazione.
        if (d.getTipo() == TipoDocumento.RELAZIONE_FINALE) {
            List<RiclassificazioneInfo> cambi = dati.getStoricoClassificazioni().stream()
                    .filter(r -> r.codicePrecedente() != null)
                    .toList();
            s.put("riclassificazioni", cambi);
        }
        return s;
    }

    // Jackson 3: le eccezioni (JacksonException) sono unchecked, niente try/catch obbligatorio.
    private DatiDocumento leggi(String contenuto) {
        return json.readValue(contenuto, DatiDocumento.class);
    }

    private String scrivi(Object valore) {
        return json.writeValueAsString(valore);
    }

    static String sha256(String testo) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(testo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
