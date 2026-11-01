package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.RegolaSignificativita;
import it.degiorgi.notifiche_nis2.dto.EsitoValutazione;
import it.degiorgi.notifiche_nis2.repository.RegolaSignificativitaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Applica i criteri di significatività definiti nel contesto organizzativo.
 * Un incidente è significativo se almeno una regola attiva è soddisfatta:
 * solo in quel caso si attiva il flusso di notifica.
 */
@Service
public class SignificativitaService {

    private final RegolaSignificativitaRepository regole;

    public SignificativitaService(RegolaSignificativitaRepository regole) {
        this.regole = regole;
    }

    public EsitoValutazione valuta(Incidente incidente) {
        List<String> attivate = new ArrayList<>();
        for (RegolaSignificativita r : regole.findByAttivaTrueOrderByCodice()) {
            if (siApplica(r, incidente) && r.getOperatore().applica(valore(r, incidente), r.getSoglia())) {
                attivate.add(r.getCodice() + ": " + r.getDescrizione());
            }
        }
        return new EsitoValutazione(!attivate.isEmpty(), attivate);
    }

    /** Una regola senza servizio vale per tutti; altrimenti solo per il servizio indicato. */
    private boolean siApplica(RegolaSignificativita r, Incidente i) {
        return r.getServizio() == null || r.getServizio().getId().equals(i.getServizio().getId());
    }

    /** Estrae dall'incidente il valore della grandezza su cui la regola confronta la soglia. */
    private BigDecimal valore(RegolaSignificativita r, Incidente i) {
        return switch (r.getGrandezza()) {
            case UTENTI_IMPATTATI -> BigDecimal.valueOf(i.getUtentiImpattati());
            case DURATA_INTERRUZIONE_MINUTI -> BigDecimal.valueOf(i.getDurataInterruzioneMinuti());
            case DATI_PERSONALI -> i.isDatiPersonaliCoinvolti() ? BigDecimal.ONE : BigDecimal.ZERO;
            case DATI_PAGAMENTO -> i.isDatiPagamentoCoinvolti() ? BigDecimal.ONE : BigDecimal.ZERO;
        };
    }
}
