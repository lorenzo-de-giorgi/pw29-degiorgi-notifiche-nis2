package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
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

    public static DatiDocumento preNotificaCompleta() {
        DatiDocumento d = new DatiDocumento();
        d.setDescrizioneSintetica("Cifratura dei server della biglietteria online");
        d.setOrigineMalevola(DatiDocumento.Valutazione.SI);
        d.setImpattoTransfrontaliero(DatiDocumento.Valutazione.NO);
        return d;
    }

    public static DatiDocumento integrazioneNotifica() {
        DatiDocumento d = new DatiDocumento();
        d.setGravita(DatiDocumento.Gravita.ALTA);
        d.setImpatto("Biglietteria online ferma per 5 ore nella fascia di punta.");
        d.setIndicatoriCompromissione("hash del file cifrante; IP di comando e controllo (fittizi)");
        return d;
    }

    public static DatiDocumento integrazioneRelazioneFinale() {
        DatiDocumento d = new DatiDocumento();
        d.setDescrizioneDettagliata("Accesso iniziale tramite credenziali VPN di un fornitore, poi cifratura dei server applicativi.");
        d.setTipoMinacciaCausaOriginale("Credenziali di un fornitore esposte, senza autenticazione a più fattori.");
        d.setMisureMitigazione("Ripristino da backup, MFA obbligatoria per i fornitori, rotazione delle credenziali.");
        d.setStatoGestione(DatiDocumento.StatoGestione.CONCLUSA);
        return d;
    }
}
