package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.ServizioCritico;
import it.degiorgi.notifiche_nis2.domain.StatoDocumento;
import it.degiorgi.notifiche_nis2.domain.StatoIncidente;
import it.degiorgi.notifiche_nis2.dto.DettaglioIncidente;
import it.degiorgi.notifiche_nis2.dto.EsitoValutazione;
import it.degiorgi.notifiche_nis2.dto.NuovoIncidente;
import it.degiorgi.notifiche_nis2.exception.ConflittoException;
import it.degiorgi.notifiche_nis2.exception.RisorsaNonTrovataException;
import it.degiorgi.notifiche_nis2.repository.DocumentoRepository;
import it.degiorgi.notifiche_nis2.repository.IncidenteRepository;
import it.degiorgi.notifiche_nis2.repository.ServizioCriticoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository incidenti;
    private final ServizioCriticoRepository servizi;
    private final DocumentoRepository documenti;
    private final SignificativitaService significativita;
    private final ScadenzeService scadenze;
    private final ClassificazioneService classificazioni;
    private final AuditService audit;

    public IncidenteService(IncidenteRepository incidenti, ServizioCriticoRepository servizi,
                            DocumentoRepository documenti, ScadenzeService scadenze,
                            ClassificazioneService classificazioni,
                            SignificativitaService significativita, AuditService audit) {
        this.incidenti = incidenti;
        this.servizi = servizi;
        this.documenti = documenti;
        this.scadenze = scadenze;
        this.classificazioni = classificazioni;
        this.significativita = significativita;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<Incidente> elenco() {
        return incidenti.findAllByOrderByMomentoConoscenzaDesc();
    }

    @Transactional(readOnly = true)
    public Incidente trova(Long id) {
        return incidenti.findById(id)
                .orElseThrow(() -> new RisorsaNonTrovataException("Incidente " + id + " non trovato"));
    }

    /** Crea l'incidente e applica subito le regole di significatività. */
    public Incidente crea(NuovoIncidente richiesta, String utente) {
        Incidente i = new Incidente();
        applica(i, richiesta);
        i.setCodice(String.format("INC-%d-%03d", Year.now().getValue(), incidenti.count() + 1));
        i.setStato(StatoIncidente.APERTO);
        i.setCreatoIl(LocalDateTime.now());
        valuta(i);
        Incidente salvato = incidenti.save(i);
        audit.registra(utente, "CREA_INCIDENTE", "Incidente", salvato.getId(),
                salvato.getCodice() + " significativo=" + salvato.getSignificativo());
        return salvato;
    }

    /** Aggiorna le grandezze dell'incidente: ammesso solo finché nessun documento è stato inviato. */
    public Incidente aggiorna(Long id, NuovoIncidente richiesta, String utente) {
        Incidente i = trova(id);
        if (documenti.existsByIncidenteIdAndStato(id, StatoDocumento.INVIATO)) {
            throw new ConflittoException("L'incidente ha già documenti inviati: i dati comuni non sono più modificabili");
        }
        applica(i, richiesta);
        valuta(i);
        audit.registra(utente, "AGGIORNA_INCIDENTE", "Incidente", id, "significativo=" + i.getSignificativo());
        return i;
    }

    /** Ricalcola la significatività (es. dopo una modifica delle regole). */
    public EsitoValutazione rivaluta(Long id, String utente) {
        Incidente i = trova(id);
        EsitoValutazione esito = valuta(i);
        audit.registra(utente, "VALUTA_SIGNIFICATIVITA", "Incidente", id, String.join("; ", esito.regoleAttivate()));
        return esito;
    }

    @Transactional(readOnly = true)
    public DettaglioIncidente dettaglio(Long id) {
        Incidente i = trova(id);
        var docs = documenti.findByIncidenteIdOrderByIdAsc(id);
        return new DettaglioIncidente(
                i,
                scadenze.calcola(i, docs, LocalDateTime.now()),
                classificazioni.storico(id),
                docs.stream().map(DettaglioIncidente.VistaDocumento::da).toList());
    }

    private EsitoValutazione valuta(Incidente i) {
        EsitoValutazione esito = significativita.valuta(i);
        i.setSignificativo(esito.significativo());
        i.setRegoleAttivate(esito.regoleAttivate().isEmpty() ? null : String.join("; ", esito.regoleAttivate()));
        i.setValutatoIl(LocalDateTime.now());
        return esito;
    }

    private void applica(Incidente i, NuovoIncidente r) {
        ServizioCritico servizio = servizi.findByCodice(r.servizioCodice())
                .orElseThrow(() -> new IllegalArgumentException("Servizio sconosciuto: " + r.servizioCodice()));
        i.setTitolo(r.titolo());
        i.setDescrizione(r.descrizione());
        i.setServizio(servizio);
        i.setMomentoConoscenza(r.momentoConoscenza());
        i.setUtentiImpattati(r.utentiImpattati());
        i.setDurataInterruzioneMinuti(r.durataInterruzioneMinuti());
        i.setDatiPersonaliCoinvolti(r.datiPersonaliCoinvolti());
        i.setDatiPagamentoCoinvolti(r.datiPagamentoCoinvolti());
    }
}
