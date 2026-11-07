package it.degiorgi.notifiche_nis2.dto;

import java.time.LocalDateTime;

/** Una voce dello storico delle classificazioni, come compare nei documenti. */
public record RiclassificazioneInfo(
        int versione,
        String codicePrecedente,
        String codiceNuovo,
        String descrizioneNuova,
        LocalDateTime istante,
        String motivazione,
        String utente,
        boolean tardiva) { }
