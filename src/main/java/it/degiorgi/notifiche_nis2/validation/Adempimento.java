package it.degiorgi.notifiche_nis2.validation;

/**
 * Gruppi di validazione Bean Validation, uno per adempimento.
 * Ogni campo di {@link it.degiorgi.notifiche_nis2.dto.DatiDocumento} dichiara
 * con {@code groups = ...} per quali adempimenti è obbligatorio.
 * Da queste stesse annotazioni viene generata la matrice dei campi obbligatori.
 */
public final class Adempimento {

    private Adempimento() { }

    public interface PreNotifica { }
    public interface Notifica { }
    public interface RelazioneIntermedia { }
    public interface RelazioneProgressi { }
    public interface RelazioneFinale { }
}
