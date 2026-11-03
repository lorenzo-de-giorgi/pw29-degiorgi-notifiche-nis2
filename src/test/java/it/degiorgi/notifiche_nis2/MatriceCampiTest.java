package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.export.MatriceCampi;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Genera docs/matrice-campi.md dalle annotazioni del codice: la tabella nel report
 * va copiata da questo file, così coincide per costruzione con la validazione.
 */
class MatriceCampiTest {

    @Test
    void generaMatriceECampioneDiControllo() throws Exception {
        String matrice = MatriceCampi.markdown();

        assertThat(matrice).contains("| gravita |  | X |");                 // non richiesta in pre-notifica, sì in notifica
        assertThat(matrice).contains("| indicatoriCompromissione |  |  |"); // facoltativo ovunque

        Path file = Path.of("docs", "matrice-campi.md");
        Files.createDirectories(file.getParent());
        Files.writeString(file, matrice, StandardCharsets.UTF_8);
        assertThat(Files.readString(file)).isEqualTo(matrice);
    }
}
