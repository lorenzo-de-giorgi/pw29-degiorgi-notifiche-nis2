package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.dto.NuovoIncidente;

import java.time.LocalDateTime;

/** Dati di prova coerenti con il contesto di BusBaleno S.p.A. (fittizia). Nessun dato reale. */
public final class Scenari {

    private Scenari() { }

    public static NuovoIncidente biglietteriaFerma(int minuti) {
        return new NuovoIncidente(
                "Biglietteria online non disponibile",
                "Il sito e l'app non permettono l'acquisto dei titoli di viaggio.",
                "BIGLIETTERIA",
                LocalDateTime.now().minusHours(1),
                100,          // sotto la soglia R3 (5.000 utenti)
                minuti,
                false,
                false);       // nessun dato di pagamento: R4 non scatta
    }
}
