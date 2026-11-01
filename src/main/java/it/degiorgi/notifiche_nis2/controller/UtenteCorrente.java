package it.degiorgi.notifiche_nis2.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Prototipo senza autenticazione: l'utente arriva dall'header X-Utente.
 * Sviluppo futuro: sostituire con Spring Security (vedi registro delle decisioni).
 */
@Component
public class UtenteCorrente {

    private final String predefinito;

    public UtenteCorrente(@Value("${app.utente-default}") String predefinito) {
        this.predefinito = predefinito;
    }

    public String da(String header) {
        return header == null || header.isBlank() ? predefinito : header.trim();
    }
}
