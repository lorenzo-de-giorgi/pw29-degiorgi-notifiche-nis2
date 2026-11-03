package it.degiorgi.notifiche_nis2.export;

import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Genera la matrice "campo x adempimento" LEGGENDO le annotazioni di validazione
 * di {@link DatiDocumento}: la matrice non è scritta a mano, quindi coincide per
 * costruzione con la validazione applicata dal codice.
 *
 * Esecuzione: viene rigenerata dal test MatriceCampiTest in docs/matrice-campi.md,
 * oppure è consultabile da GET /api/matrice.
 */
public final class MatriceCampi {

    private MatriceCampi() { }

    public static String markdown() {
        TipoDocumento[] tipi = TipoDocumento.values();
        StringBuilder sb = new StringBuilder();
        sb.append("# Matrice dei campi obbligatori per adempimento\n\n");
        sb.append("Generata automaticamente da `MatriceCampi` a partire dalle annotazioni di `DatiDocumento`. Non modificare a mano.\n\n");
        sb.append("| Campo");
        for (TipoDocumento t : tipi) sb.append(" | ").append(t.name());
        sb.append(" |\n|---");
        for (int k = 0; k < tipi.length; k++) sb.append("|:---:");
        sb.append("|\n");

        for (Field f : DatiDocumento.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            sb.append("| ").append(f.getName());
            for (TipoDocumento t : tipi) {
                sb.append(" | ").append(obbligatorio(f, t.getGruppoValidazione()) ? "X" : "");
            }
            sb.append(" |\n");
        }
        sb.append("\nX = obbligatorio all'invio. Campi senza X: facoltativi o compilati dal sistema.\n");
        return sb.toString();
    }

    static boolean obbligatorio(Field f, Class<?> gruppo) {
        for (Annotation a : f.getAnnotations()) {
            Class<?>[] gruppi = switch (a) {
                case NotNull n -> n.groups();
                case NotBlank n -> n.groups();
                case NotEmpty n -> n.groups();
                default -> null;
            };
            if (gruppi != null && Arrays.asList(gruppi).contains(gruppo)) return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        Path destinazione = Path.of(args.length > 0 ? args[0] : "docs/matrice-campi.md");
        Files.createDirectories(destinazione.toAbsolutePath().getParent());
        Files.writeString(destinazione, markdown(), StandardCharsets.UTF_8);
        System.out.println("Matrice scritta in " + destinazione.toAbsolutePath());
    }
}
