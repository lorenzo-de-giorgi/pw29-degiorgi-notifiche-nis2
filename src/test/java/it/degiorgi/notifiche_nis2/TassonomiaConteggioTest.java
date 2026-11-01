package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.service.TassonomiaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Il numero di categorie e sottocategorie caricate (query di conteggio) deve coincidere
 * con quello dichiarato per la versione vigente, preso dal documento ufficiale.
 */
@SpringBootTest
@ActiveProfiles("test")
class TassonomiaConteggioTest {

    @Autowired TassonomiaService tassonomia;

    @Test
    void conteggioCoincideConIlDocumentoUfficiale() {
        Map<String, Object> esito = tassonomia.conteggio();
        System.out.println("Esito query di conteggio: " + esito);
        assertThat(esito.get("coincide")).as("conteggio %s", esito).isEqualTo(true);
    }

    @Test
    void esisteUnaSolaVersioneVigente() {
        assertThat(tassonomia.versioni().stream().filter(v -> v.isVigente()).count()).isEqualTo(1);
    }
}
