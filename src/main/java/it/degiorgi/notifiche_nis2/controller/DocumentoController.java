package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
import it.degiorgi.notifiche_nis2.dto.DettaglioIncidente.VistaDocumento;
import it.degiorgi.notifiche_nis2.export.PdfExporter;
import it.degiorgi.notifiche_nis2.service.DocumentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Documenti", description = "Pre-notifica, notifica, relazioni: bozze, invio, export")
public class DocumentoController {

    private final DocumentoService documenti;
    private final PdfExporter pdf;
    private final UtenteCorrente utente;

    public DocumentoController(DocumentoService documenti,
                               PdfExporter pdf,
                               UtenteCorrente utente) {
        this.documenti = documenti;
        this.pdf = pdf;
        this.utente = utente;
    }

    @GetMapping("/incidenti/{id}/documenti/{tipo}/precompilato")
    @Operation(summary = "Contenuto proposto per l'adempimento (riuso dei dati già inseriti)")
    public DatiDocumento precompilato(@PathVariable Long id, @PathVariable TipoDocumento tipo) {
        return documenti.precompila(id, tipo);
    }

    @PutMapping("/incidenti/{id}/documenti/{tipo}")
    @Operation(summary = "Salva in bozza (crea o aggiorna)")
    public VistaDocumento salvaBozza(@PathVariable Long id, @PathVariable TipoDocumento tipo,
                                     @RequestBody DatiDocumento dati,
                                     @RequestHeader(value = "X-Utente", required = false) String u) {
        return VistaDocumento.da(documenti.salvaBozza(id, tipo, dati, utente.da(u)));
    }

    @PostMapping("/incidenti/{id}/documenti/{tipo}/invio")
    @Operation(summary = "Valida e invia: il documento diventa immutabile")
    public VistaDocumento invia(@PathVariable Long id, @PathVariable TipoDocumento tipo,
                                @RequestHeader(value = "X-Utente", required = false) String u) {
        return VistaDocumento.da(documenti.invia(id, tipo, utente.da(u)));
    }

    @GetMapping(value = "/documenti/{docId}/json", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export strutturato (JSON)")
    public ResponseEntity<String> json(@PathVariable Long docId) {
        Documento d = documenti.trova(docId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomeFile(d) + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(documenti.json(docId));
    }

    @GetMapping(value = "/documenti/{docId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Export stampabile (PDF)")
    public ResponseEntity<byte[]> pdf(@PathVariable Long docId) {
        Documento d = documenti.trova(docId);
        byte[] contenuto = pdf.genera(documenti.json(docId), d.getHashSha256());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomeFile(d) + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenuto);
    }

    private String nomeFile(Documento d) {
        return d.getCodiceVersione().replace('/', '_');
    }
}
