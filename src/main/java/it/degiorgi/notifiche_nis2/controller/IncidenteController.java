package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.dto.EsitoValutazione;
import it.degiorgi.notifiche_nis2.dto.NuovoIncidente;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidenti")
@Tag(name = "Incidenti", description = "Incidenti, significatività, classificazione, traccia")
public class IncidenteController {

    private final IncidenteService incidenti;
    private final UtenteCorrente utente;

    public IncidenteController(IncidenteService incidenti,
                               UtenteCorrente utente) {
        this.incidenti = incidenti;
        this.utente = utente;
    }

    @GetMapping
    @Operation(summary = "Elenco incidenti")
    public List<Incidente> elenco() {
        return incidenti.elenco();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un incidente e ne valuta la significatività")
    public Incidente crea(@Valid @RequestBody NuovoIncidente richiesta,
                          @RequestHeader(value = "X-Utente", required = false) String u) {
        return incidenti.crea(richiesta, utente.da(u));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Dettaglio dell'incidente")
    public Incidente dettaglio(@PathVariable Long id) {
        return incidenti.trova(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Aggiorna i dati comuni (solo prima del primo invio)")
    public Incidente aggiorna(@PathVariable Long id, @Valid @RequestBody NuovoIncidente richiesta,
                              @RequestHeader(value = "X-Utente", required = false) String u) {
        return incidenti.aggiorna(id, richiesta, utente.da(u));
    }

    @PostMapping("/{id}/valutazione")
    @Operation(summary = "Riapplica le regole di significatività")
    public EsitoValutazione valuta(@PathVariable Long id,
                                   @RequestHeader(value = "X-Utente", required = false) String u) {
        return incidenti.rivaluta(id, utente.da(u));
    }
}