package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.Scadenza;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Vincoli temporali dell'art. 25, comma 5, D.Lgs. 138/2024:
 * pre-notifica entro 24 ore e notifica entro 72 ore dalla conoscenza (T0);
 * relazione finale entro un mese dalla trasmissione della notifica.
 */
@Service
public class ScadenzeService {

    public static final int ORE_PRE_NOTIFICA = 24;
    public static final int ORE_NOTIFICA = 72;
    public static final int MESI_RELAZIONE_FINALE = 1;

    /** Termine di un adempimento; null se non ancora calcolabile o senza termine fisso. */
    public LocalDateTime termine(TipoDocumento tipo, LocalDateTime t0, LocalDateTime notificaInviataIl) {
        return switch (tipo) {
            case PRE_NOTIFICA -> t0.plusHours(ORE_PRE_NOTIFICA);
            case NOTIFICA -> t0.plusHours(ORE_NOTIFICA);
            case RELAZIONE_FINALE, RELAZIONE_PROGRESSI ->
                    notificaInviataIl == null ? null : notificaInviataIl.plusMonths(MESI_RELAZIONE_FINALE);
            case RELAZIONE_INTERMEDIA -> null; // su richiesta del CSIRT Italia
        };
    }

    public List<Scadenza> calcola(Incidente incidente, List<Documento> documenti, LocalDateTime adesso) {
        LocalDateTime notificaInviata = inviatoIl(documenti, TipoDocumento.NOTIFICA);
        List<Scadenza> risultato = new ArrayList<>();
        for (TipoDocumento tipo : List.of(TipoDocumento.PRE_NOTIFICA, TipoDocumento.NOTIFICA, TipoDocumento.RELAZIONE_FINALE)) {
            LocalDateTime termine = termine(tipo, incidente.getMomentoConoscenza(), notificaInviata);
            LocalDateTime inviato = inviatoIl(documenti, tipo);
            boolean adempiuto = inviato != null;
            boolean inRitardo = termine != null &&
                    (adempiuto ? inviato.isAfter(termine) : adesso.isAfter(termine));
            risultato.add(new Scadenza(tipo, termine, adempiuto, inRitardo));
        }
        return risultato;
    }

    private LocalDateTime inviatoIl(List<Documento> documenti, TipoDocumento tipo) {
        return documenti.stream()
                .filter(d -> d.getTipo() == tipo && d.isInviato())
                .map(Documento::getInviatoIl)
                .min(LocalDateTime::compareTo)
                .orElse(null);
    }
}
