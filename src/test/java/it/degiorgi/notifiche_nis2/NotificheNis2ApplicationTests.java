package it.degiorgi.notifiche_nis2;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Verifica che l'applicazione si avvii (profilo di test, H2 in memoria). */
@SpringBootTest
@ActiveProfiles("test")
class NotificheNis2ApplicationTests {

    @Test
    void contextLoads() {
    }

}
