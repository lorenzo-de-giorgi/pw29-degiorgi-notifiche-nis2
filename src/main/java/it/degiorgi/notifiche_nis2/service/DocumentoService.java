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
    private final ScadenzeService scadenze;
    private final AuditService audit;
    private final Validator validator;
    private final JsonMapper json;

    public DocumentoService(DocumentoRepository documenti, IncidenteService incidenti,
                            ScadenzeService scadenze,
                            AuditService audit, Validator validator, JsonMapper json) {
        this.documenti = documenti;
        this.incidenti = incidenti;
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

    // ------------------------------------------------------------------ supporto

    private void verificaFlussoAttivo(Incidente incidente) {
        if (!Boolean.TRUE.equals(incidente.getSignificativo())) {
            throw new ConflittoException("L'incidente " + incidente.getCodice()
                    + " non supera i criteri di significatività: il flusso di notifica non è attivo");
        }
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

    private LocalDateTime notificaInviataIl(Long incidenteId) {
        return documenti.findFirstByIncidenteIdAndTipoAndStatoOrderByNumeroVersioneDesc(
                        incidenteId, TipoDocumento.NOTIFICA, StatoDocumento.INVIATO)
                .map(Documento::getInviatoIl).orElse(null);
    }

    // Jackson 3: le eccezioni (JacksonException) sono unchecked, niente try/catch obbligatorio.
    private DatiDocumento leggi(String contenuto) {
        return json.readValue(contenuto, DatiDocumento.class);
    }

    private String scrivi(Object valore) {
        return json.writeValueAsString(valore);
    }
}
