package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
import it.degiorgi.notifiche_nis2.exception.DocumentoIncompletoException;
import it.degiorgi.notifiche_nis2.service.ClassificazioneService;
import it.degiorgi.notifiche_nis2.service.DocumentoService;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Rifiuto di un documento incompleto per ciascuno dei tre adempimenti. */
@SpringBootTest
@ActiveProfiles("test")
class ValidazioneAdempimentiTest {

    @Autowired IncidenteService incidenti;
    @Autowired DocumentoService documenti;
    @Autowired ClassificazioneService classificazioni;

    @Test
    void preNotificaIncompletaRifiutata() {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "test");
        documenti.salvaBozza(i.getId(), TipoDocumento.PRE_NOTIFICA, new DatiDocumento(), "test");

        var e = assertThrows(DocumentoIncompletoException.class,
                () -> documenti.invia(i.getId(), TipoDocumento.PRE_NOTIFICA, "test"));
        assertThat(e.getCampiMancanti()).contains("origineMalevola", "impattoTransfrontaliero");
    }

    @Test
    void notificaIncompletaRifiutata() {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "test");
        documenti.salvaBozza(i.getId(), TipoDocumento.PRE_NOTIFICA, Scenari.preNotificaCompleta(), "test");
        documenti.invia(i.getId(), TipoDocumento.PRE_NOTIFICA, "test");

        // la notifica eredita i dati della pre-notifica ma mancano gravità, impatto e classificazione
        documenti.salvaBozza(i.getId(), TipoDocumento.NOTIFICA, new DatiDocumento(), "test");
        var e = assertThrows(DocumentoIncompletoException.class,
                () -> documenti.invia(i.getId(), TipoDocumento.NOTIFICA, "test"));
        assertThat(e.getCampiMancanti()).contains("gravita", "impatto", "classificazioneCodice");
        assertThat(e.getCampiMancanti()).doesNotContain("origineMalevola"); // riusato dalla pre-notifica
    }

    @Test
    void relazioneFinaleIncompletaRifiutata() {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "test");
        classificazioni.classifica(i.getId(), "malicious-code:ransomware", null, "test");
        documenti.salvaBozza(i.getId(), TipoDocumento.PRE_NOTIFICA, Scenari.preNotificaCompleta(), "test");
        documenti.invia(i.getId(), TipoDocumento.PRE_NOTIFICA, "test");
        documenti.salvaBozza(i.getId(), TipoDocumento.NOTIFICA, Scenari.integrazioneNotifica(), "test");
        documenti.invia(i.getId(), TipoDocumento.NOTIFICA, "test");

        documenti.salvaBozza(i.getId(), TipoDocumento.RELAZIONE_FINALE, new DatiDocumento(), "test");
        var e = assertThrows(DocumentoIncompletoException.class,
                () -> documenti.invia(i.getId(), TipoDocumento.RELAZIONE_FINALE, "test"));
        assertThat(e.getCampiMancanti()).contains("descrizioneDettagliata", "tipoMinacciaCausaOriginale",
                "misureMitigazione", "statoGestione");
    }

    @Test
    void relazioneFinaleConIncidenteInCorsoRifiutata() {
        DatiDocumento d = Scenari.preNotificaCompleta();
        d.unisci(Scenari.integrazioneNotifica());
        d.unisci(Scenari.integrazioneRelazioneFinale());
        d.setClassificazioneCodice("malicious-code:ransomware");
        d.setStatoGestione(DatiDocumento.StatoGestione.IN_CORSO);
        d.setAggiornamentoSituazione("Ripristino in corso, 70% dei server operativi.");

        assertThat(documenti.valida(TipoDocumento.RELAZIONE_FINALE, d))
                .anyMatch(m -> m.startsWith("statoGestione"));
        assertThat(documenti.valida(TipoDocumento.RELAZIONE_PROGRESSI, d)).isEmpty();
    }

    @Test
    void documentoVuotoRifiutatoPerOgniAdempimento() {
        for (TipoDocumento tipo : TipoDocumento.values()) {
            assertThat(documenti.valida(tipo, new DatiDocumento()))
                    .as("un documento vuoto di tipo %s deve essere rifiutato", tipo)
                    .isNotEmpty();
        }
    }
}
