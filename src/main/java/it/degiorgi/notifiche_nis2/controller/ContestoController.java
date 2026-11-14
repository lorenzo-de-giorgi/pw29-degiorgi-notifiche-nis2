package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.EventoAudit;
import it.degiorgi.notifiche_nis2.repository.EventoAuditRepository;
import it.degiorgi.notifiche_nis2.repository.OrganizzazioneRepository;
import it.degiorgi.notifiche_nis2.repository.RegolaSignificativitaRepository;
import it.degiorgi.notifiche_nis2.repository.ServizioCriticoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Contesto", description = "Organizzazione, servizi critici, regole di significatività, audit")
public class ContestoController {

    private final OrganizzazioneRepository organizzazioni;
    private final ServizioCriticoRepository servizi;
    private final RegolaSignificativitaRepository regole;
    private final EventoAuditRepository audit;

    public ContestoController(OrganizzazioneRepository organizzazioni, ServizioCriticoRepository servizi,
                              EventoAuditRepository audit,
                              RegolaSignificativitaRepository regole) {
        this.organizzazioni = organizzazioni;
        this.servizi = servizi;
        this.regole = regole;
        this.audit = audit;
    }

    @GetMapping("/contesto")
    @Operation(summary = "Contesto organizzativo e criteri di significatività dichiarati")
    public Map<String, Object> contesto() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("organizzazioni", organizzazioni.findAll());
        m.put("servizi", servizi.findAll());
        m.put("regole", regole.findByAttivaTrueOrderByCodice());
        return m;
    }

    @GetMapping("/audit")
    @Operation(summary = "Ultime 200 operazioni registrate")
    public List<EventoAudit> audit() {
        return audit.findTop200ByOrderByIstanteDesc();
    }
}
