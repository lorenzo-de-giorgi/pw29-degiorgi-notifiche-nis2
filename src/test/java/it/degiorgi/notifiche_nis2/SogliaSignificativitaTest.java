package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.exception.ConflittoException;
import it.degiorgi.notifiche_nis2.service.DocumentoService;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Due scenari richiesti dalla traccia: un incidente immediatamente SOPRA la soglia
 * dichiarata (attiva il flusso) e uno immediatamente SOTTO (non lo attiva).
 * Regola R1: interruzione della biglietteria online > 120 minuti.
 */
@SpringBootTest
@ActiveProfiles("test")
class SogliaSignificativitaTest {

    @Autowired IncidenteService incidenti;
    @Autowired DocumentoService documenti;

    @Test
    void sopraSoglia_121minuti_attivaIlFlusso() {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(121), "test");

        assertThat(i.getSignificativo()).isTrue();
        assertThat(i.getRegoleAttivate()).startsWith("R1");

        // il flusso è attivo: la bozza di pre-notifica si può creare
        var bozza = documenti.salvaBozza(i.getId(), TipoDocumento.PRE_NOTIFICA, Scenari.preNotificaCompleta(), "test");
        assertThat(bozza.getId()).isNotNull();
    }

    @Test
    void sottoSoglia_120minuti_nonAttivaIlFlusso() {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(120), "test");

        assertThat(i.getSignificativo()).isFalse();
        assertThat(i.getRegoleAttivate()).isNull();

        // il flusso NON è attivo: nessun documento può essere creato
        assertThrows(ConflittoException.class, () ->
                documenti.salvaBozza(i.getId(), TipoDocumento.PRE_NOTIFICA, Scenari.preNotificaCompleta(), "test"));
    }
}
