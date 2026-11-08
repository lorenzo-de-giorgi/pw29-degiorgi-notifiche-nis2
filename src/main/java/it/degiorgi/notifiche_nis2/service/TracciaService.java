package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.dto.RiclassificazioneInfo;
import it.degiorgi.notifiche_nis2.dto.RigaTraccia;
import it.degiorgi.notifiche_nis2.repository.DocumentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Traccia di esecuzione: stato e identificativi di versione dei documenti di un incidente
 * in un dato momento, più lo storico delle classificazioni. Si fotografa prima e dopo la
 * riclassificazione per dimostrare che i documenti trasmessi restano immutati.
 */
@Service
@Transactional(readOnly = true)
public class TracciaService {

    private final DocumentoRepository documenti;
    private final ClassificazioneService classificazioni;

    public TracciaService(DocumentoRepository documenti, ClassificazioneService classificazioni) {
        this.documenti = documenti;
        this.classificazioni = classificazioni;
    }

    public List<RigaTraccia> documenti(Long incidenteId) {
        return documenti.findByIncidenteIdOrderByIdAsc(incidenteId).stream().map(this::riga).toList();
    }

    public String markdown(Long incidenteId, String titolo) {
        StringBuilder sb = new StringBuilder("### ").append(titolo).append("\n\n");
        sb.append("| Documento | Tipo | Stato | Inviato il | Hash SHA-256 (12 car.) | Classificazione all'invio |\n");
        sb.append("|---|---|---|---|---|---|\n");
        for (RigaTraccia r : documenti(incidenteId)) {
            sb.append("| ").append(r.codiceVersione())
              .append(" | ").append(r.tipo())
              .append(" | ").append(r.stato())
              .append(" | ").append(r.inviatoIl() == null ? "-" : r.inviatoIl())
              .append(" | ").append(r.hashSha256() == null ? "-" : r.hashSha256().substring(0, 12))
              .append(" | ").append(r.classificazioneAllInvio() == null ? "-" : r.classificazioneAllInvio())
              .append(" |\n");
        }
        sb.append("\n| Versione | Precedente | Nuova | Istante | Tardiva | Motivazione |\n|---|---|---|---|---|---|\n");
        for (RiclassificazioneInfo c : classificazioni.storico(incidenteId)) {
            sb.append("| v").append(c.versione())
              .append(" | ").append(c.codicePrecedente() == null ? "-" : c.codicePrecedente())
              .append(" | ").append(c.codiceNuovo())
              .append(" | ").append(c.istante())
              .append(" | ").append(c.tardiva() ? "sì" : "no")
              .append(" | ").append(c.motivazione() == null ? "-" : c.motivazione())
              .append(" |\n");
        }
        return sb.toString();
    }

    private RigaTraccia riga(Documento d) {
        String classificazione = d.getClassificazione() == null ? null
                : d.getClassificazione().getVoce().getCodice() + " (v" + d.getClassificazione().getNumeroVersione() + ")";
        return new RigaTraccia(d.getId(), d.getCodiceVersione(), d.getTipo().name(), d.getStato().name(),
                d.getInviatoIl(), d.getHashSha256(), classificazione);
    }
}
