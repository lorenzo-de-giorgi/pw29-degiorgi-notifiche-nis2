package it.degiorgi.notifiche_nis2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Le pagine dell'app Angular (es. /incidenti/3) esistono solo nel browser: se l'utente
 * ricarica la pagina o apre un link diretto, Spring restituisce index.html e il router
 * di Angular mostra la pagina giusta. Le API restano sotto /api.
 */
@Controller
public class FrontendController {

    @GetMapping({"/incidenti", "/incidenti/**", "/audit"})
    public String app() {
        return "forward:/index.html";
    }
}
