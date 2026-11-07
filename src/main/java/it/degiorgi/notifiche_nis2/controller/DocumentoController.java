package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.dto.DatiDocumento;
import it.degiorgi.notifiche_nis2.dto.DettaglioIncidente.VistaDocumento;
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
    private final UtenteCorrente utente;

    public DocumentoController(DocumentoService documenti,
                               UtenteCorrente utente) {
        this.documenti = documenti;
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
}
