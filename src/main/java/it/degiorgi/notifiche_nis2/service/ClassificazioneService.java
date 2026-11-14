package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Classificazione;
import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.StatoDocumento;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.domain.VoceTassonomia;
import it.degiorgi.notifiche_nis2.dto.RiclassificazioneInfo;
import it.degiorgi.notifiche_nis2.exception.RisorsaNonTrovataException;
import it.degiorgi.notifiche_nis2.repository.ClassificazioneRepository;
import it.degiorgi.notifiche_nis2.repository.DocumentoRepository;
import it.degiorgi.notifiche_nis2.repository.IncidenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Classificazione e riclassificazione dell'incidente.
 * Ogni cambio crea una NUOVA riga: le precedenti non vengono mai modificate,
 * e i documenti già inviati conservano nello snapshot la classificazione dell'epoca.
 */
@Service
@Transactional
public class ClassificazioneService {

    private final ClassificazioneRepository classificazioni;
    private final IncidenteRepository incidenti;
    private final DocumentoRepository documenti;
    private final TassonomiaService tassonomia;
    private final AuditService audit;

    public ClassificazioneService(ClassificazioneRepository classificazioni, IncidenteRepository incidenti,
                                  DocumentoRepository documenti, TassonomiaService tassonomia, AuditService audit) {
        this.classificazioni = classificazioni;
        this.incidenti = incidenti;
        this.documenti = documenti;
        this.tassonomia = tassonomia;
        this.audit = audit;
    }

    public Classificazione classifica(Long incidenteId, String codiceVoce, String motivazione, String utente) {
        Incidente incidente = incidenti.findById(incidenteId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Incidente " + incidenteId + " non trovato"));
        VoceTassonomia voce = tassonomia.voceVigente(codiceVoce);
        Optional<Classificazione> corrente = corrente(incidenteId);

        if (corrente.isPresent()) {
            if (corrente.get().getVoce().getId().equals(voce.getId())) {
                throw new IllegalArgumentException("L'incidente è già classificato come " + codiceVoce);
            }
            if (motivazione == null || motivazione.isBlank()) {
                throw new IllegalArgumentException("La riclassificazione richiede una motivazione");
            }
        }

        boolean notificaInviata = documenti
                .findFirstByIncidenteIdAndTipoAndStatoOrderByNumeroVersioneDesc(
                        incidenteId, TipoDocumento.NOTIFICA, StatoDocumento.INVIATO)
                .isPresent();

        Classificazione c = new Classificazione();
        c.setIncidente(incidente);
        c.setVoce(voce);
        c.setNumeroVersione(corrente.map(x -> x.getNumeroVersione() + 1).orElse(1));
        c.setIstante(LocalDateTime.now());
        c.setMotivazione(motivazione);
        c.setUtente(utente);
        c.setTardiva(corrente.isPresent() && notificaInviata);
        Classificazione salvata = classificazioni.save(c);

        audit.registra(utente, corrente.isPresent() ? "RICLASSIFICA" : "CLASSIFICA", "Incidente", incidenteId,
                corrente.map(x -> x.getVoce().getCodice() + " -> ").orElse("") + codiceVoce
                        + (salvata.isTardiva() ? " (tardiva, dopo notifica 72h)" : "")
                        + (motivazione != null ? " motivo: " + motivazione : ""));
        return salvata;
    }

    @Transactional(readOnly = true)
    public Optional<Classificazione> corrente(Long incidenteId) {
        return classificazioni.findFirstByIncidenteIdOrderByNumeroVersioneDesc(incidenteId);
    }

    /** Storico leggibile: per ogni versione, voce precedente, nuova, momento e motivazione. */
    @Transactional(readOnly = true)
    public List<RiclassificazioneInfo> storico(Long incidenteId) {
        List<RiclassificazioneInfo> risultato = new ArrayList<>();
        String precedente = null;
        for (Classificazione c : classificazioni.findByIncidenteIdOrderByNumeroVersione(incidenteId)) {
            risultato.add(new RiclassificazioneInfo(
                    c.getNumeroVersione(), precedente, c.getVoce().getCodice(), c.getVoce().getDescrizione(),
                    c.getIstante(), c.getMotivazione(), c.getUtente(), c.isTardiva()));
            precedente = c.getVoce().getCodice();
        }
        return risultato;
    }
}
