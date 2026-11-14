package it.degiorgi.notifiche_nis2.dto;

import java.time.LocalDateTime;

/** Riga della traccia di esecuzione: stato e versione di un documento in un dato momento. */
public record RigaTraccia(
        Long documentoId,
        String codiceVersione,
        String tipo,
        String stato,
        LocalDateTime inviatoIl,
        String hashSha256,
        String classificazioneAllInvio) { }
