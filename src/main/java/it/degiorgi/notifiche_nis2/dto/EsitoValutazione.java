package it.degiorgi.notifiche_nis2.dto;

import java.util.List;

/** Risultato dell'applicazione delle regole di significatività. */
public record EsitoValutazione(boolean significativo, List<String> regoleAttivate) { }
