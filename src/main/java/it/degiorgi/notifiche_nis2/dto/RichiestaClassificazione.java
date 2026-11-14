package it.degiorgi.notifiche_nis2.dto;

import jakarta.validation.constraints.NotBlank;

public record RichiestaClassificazione(@NotBlank String codiceVoce, String motivazione) { }
