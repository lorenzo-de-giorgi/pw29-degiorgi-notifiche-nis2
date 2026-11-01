package it.degiorgi.notifiche_nis2.dto;

import it.degiorgi.notifiche_nis2.domain.TipoDocumento;

import java.time.LocalDateTime;

/** Scadenza di un adempimento: null in "termine" se non ancora calcolabile. */
public record Scadenza(TipoDocumento tipo, LocalDateTime termine, boolean adempiuto, boolean inRitardo) { }
