package it.degiorgi.notifiche_nis2.export;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

/**
 * Versione stampabile del documento, generata dallo stesso JSON dello snapshot:
 * PDF e JSON hanno così sempre lo stesso contenuto.
 */
@Component
public class PdfExporter {

    private static final Font TITOLO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
    private static final Font SEZIONE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    private static final Font NORMALE = FontFactory.getFont(FontFactory.HELVETICA, 9);
    private static final Font ETICHETTA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font AVVISO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.NORMAL,
            new java.awt.Color(180, 0, 0));

    private final JsonMapper json;

    public PdfExporter(JsonMapper json) {
        this.json = json;
    }

    public byte[] genera(String snapshotJson, String hash) {
        try {
            Map<String, Object> s = json.readValue(snapshotJson, new TypeReference<>() { });
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document pdf = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(pdf, out);
            pdf.open();

            @SuppressWarnings("unchecked")
            Map<String, Object> documento = (Map<String, Object>) s.get("documento");
            pdf.add(new Paragraph(String.valueOf(documento.get("adempimento")), TITOLO));
            pdf.add(new Paragraph("Destinatario: CSIRT Italia - Agenzia per la Cybersicurezza Nazionale", NORMALE));
            if (!"INVIATO".equals(documento.get("stato"))) {
                pdf.add(new Paragraph("BOZZA - documento non ancora trasmesso", AVVISO));
            }
            pdf.add(new Paragraph(" "));

            for (Map.Entry<String, Object> sezione : s.entrySet()) {
                if ("schema".equals(sezione.getKey())) continue;
                pdf.add(new Paragraph(titoloSezione(sezione.getKey()), SEZIONE));
                PdfPTable tabella = new PdfPTable(new float[]{1.3f, 3f});
                tabella.setWidthPercentage(100);
                tabella.setSpacingBefore(4);
                tabella.setSpacingAfter(10);
                aggiungi(tabella, "", sezione.getValue());
                pdf.add(tabella);
            }
            if (hash != null) {
                pdf.add(new Paragraph("Impronta SHA-256 dello snapshot JSON: " + hash, NORMALE));
            }
            pdf.close();
            return out.toByteArray();
        } catch (JacksonException | DocumentException e) {
            throw new IllegalStateException("Generazione PDF non riuscita", e);
        }
    }

    /** Appiattisce mappe e liste annidate in righe "chiave | valore". */
    private void aggiungi(PdfPTable t, String prefisso, Object valore) {
        if (valore instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) {
                aggiungi(t, prefisso.isEmpty() ? String.valueOf(e.getKey()) : prefisso + "." + e.getKey(), e.getValue());
            }
        } else if (valore instanceof List<?> l) {
            if (l.isEmpty()) {
                riga(t, prefisso, "-");
            }
            for (int k = 0; k < l.size(); k++) {
                aggiungi(t, prefisso + "[" + (k + 1) + "]", l.get(k));
            }
        } else {
            riga(t, prefisso.isEmpty() ? "valore" : prefisso, valore == null ? "-" : String.valueOf(valore));
        }
    }

    private void riga(PdfPTable t, String chiave, String valore) {
        t.addCell(new PdfPCell(new Phrase(chiave, ETICHETTA)));
        t.addCell(new PdfPCell(new Phrase(valore, NORMALE)));
    }

    private String titoloSezione(String chiave) {
        return switch (chiave) {
            case "documento" -> "Dati del documento";
            case "organizzazione" -> "Soggetto notificante";
            case "incidente" -> "Incidente";
            case "classificazione" -> "Classificazione (tassonomia)";
            case "dati" -> "Contenuto dell'adempimento";
            case "riclassificazioni" -> "Riclassificazioni intervenute";
            default -> chiave;
        };
    }
}
