package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.Classificazione;
import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.dto.DettaglioIncidente;
import it.degiorgi.notifiche_nis2.dto.EsitoValutazione;
import it.degiorgi.notifiche_nis2.dto.NuovoIncidente;
import it.degiorgi.notifiche_nis2.dto.RichiestaClassificazione;
import it.degiorgi.notifiche_nis2.dto.RigaTraccia;
import it.degiorgi.notifiche_nis2.service.ClassificazioneService;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import it.degiorgi.notifiche_nis2.service.TracciaService;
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
    private final ClassificazioneService classificazioni;
    private final TracciaService traccia;
    private final UtenteCorrente utente;

    public IncidenteController(IncidenteService incidenti,
                               ClassificazioneService classificazioni,
                               TracciaService traccia,
                               UtenteCorrente utente) {
        this.incidenti = incidenti;
        this.classificazioni = classificazioni;
        this.traccia = traccia;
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
    @Operation(summary = "Dettaglio con scadenze, classificazioni e documenti")
    public DettaglioIncidente dettaglio(@PathVariable Long id) {
        return incidenti.dettaglio(id);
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

    @PostMapping("/{id}/classificazioni")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Classifica o riclassifica l'incidente (voce della tassonomia vigente)")
    public Map<String, Object> classifica(@PathVariable Long id, @Valid @RequestBody RichiestaClassificazione r,
                                          @RequestHeader(value = "X-Utente", required = false) String u) {
        Classificazione c = classificazioni.classifica(id, r.codiceVoce(), r.motivazione(), utente.da(u));
        return Map.of("versione", c.getNumeroVersione(), "codice", c.getVoce().getCodice(), "tardiva", c.isTardiva());
    }

    @GetMapping("/{id}/traccia")
    @Operation(summary = "Traccia di esecuzione: stato e versione dei documenti")
    public List<RigaTraccia> traccia(@PathVariable Long id) {
        return traccia.documenti(id);
    }

    @GetMapping(value = "/{id}/traccia.md", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Traccia di esecuzione in Markdown, da allegare al report")
    public String tracciaMarkdown(@PathVariable Long id) {
        return traccia.markdown(id, "Traccia incidente " + id);
    }
}
