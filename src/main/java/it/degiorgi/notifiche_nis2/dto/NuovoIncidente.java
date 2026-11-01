package it.degiorgi.notifiche_nis2.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDateTime;

/** Richiesta di creazione o aggiornamento di un incidente. */
public record NuovoIncidente(
        @NotBlank String titolo,
        String descrizione,
        @NotBlank String servizioCodice,
        @NotNull @PastOrPresent LocalDateTime momentoConoscenza,
        @NotNull @Min(0) Integer utentiImpattati,
        @NotNull @Min(0) Integer durataInterruzioneMinuti,
        boolean datiPersonaliCoinvolti,
        boolean datiPagamentoCoinvolti) { }
