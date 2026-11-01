package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.service.ScadenzeService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Vincoli temporali dell'art. 25, comma 5: test unitari senza Spring. */
class ScadenzeServiceTest {

    private final ScadenzeService scadenze = new ScadenzeService();
    private final LocalDateTime t0 = LocalDateTime.of(2027, 1, 11, 9, 0);

    @Test
    void preNotificaEntro24Ore() {
        assertThat(scadenze.termine(TipoDocumento.PRE_NOTIFICA, t0, null))
                .isEqualTo(LocalDateTime.of(2027, 1, 12, 9, 0));
    }

    @Test
    void notificaEntro72Ore() {
        assertThat(scadenze.termine(TipoDocumento.NOTIFICA, t0, null))
                .isEqualTo(LocalDateTime.of(2027, 1, 14, 9, 0));
    }

    @Test
    void relazioneFinaleUnMeseDopoLaNotificaNonDopoLaScoperta() {
        LocalDateTime notifica = LocalDateTime.of(2027, 1, 13, 16, 30);
        assertThat(scadenze.termine(TipoDocumento.RELAZIONE_FINALE, t0, notifica))
                .isEqualTo(LocalDateTime.of(2027, 2, 13, 16, 30));
    }

    @Test
    void relazioneFinaleNonCalcolabilePrimaDellaNotifica() {
        assertThat(scadenze.termine(TipoDocumento.RELAZIONE_FINALE, t0, null)).isNull();
    }
}
