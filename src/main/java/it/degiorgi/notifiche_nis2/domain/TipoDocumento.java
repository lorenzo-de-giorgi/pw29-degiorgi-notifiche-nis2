package it.degiorgi.notifiche_nis2.domain;

import it.degiorgi.notifiche_nis2.validation.Adempimento;

/**
 * Tipi di documento previsti dall'art. 25, comma 5, del D.Lgs. 138/2024.
 * Ogni tipo indica il gruppo di validazione Bean Validation da applicare all'invio
 * e se ammette più invii per lo stesso incidente.
 */
public enum TipoDocumento {
    PRE_NOTIFICA("Pre-notifica (art. 25, c. 5, lett. a)", "PN", Adempimento.PreNotifica.class, false),
    NOTIFICA("Notifica (art. 25, c. 5, lett. b)", "NT", Adempimento.Notifica.class, false),
    RELAZIONE_INTERMEDIA("Relazione intermedia (art. 25, c. 5, lett. c)", "RI", Adempimento.RelazioneIntermedia.class, true),
    RELAZIONE_PROGRESSI("Relazione mensile sui progressi (art. 25, c. 5, lett. e)", "RP", Adempimento.RelazioneProgressi.class, true),
    RELAZIONE_FINALE("Relazione finale (art. 25, c. 5, lett. d)", "RF", Adempimento.RelazioneFinale.class, false);

    private final String etichetta;
    private final String sigla;
    private final Class<?> gruppoValidazione;
    private final boolean multiplo;

    TipoDocumento(String etichetta, String sigla, Class<?> gruppoValidazione, boolean multiplo) {
        this.etichetta = etichetta;
        this.sigla = sigla;
        this.gruppoValidazione = gruppoValidazione;
        this.multiplo = multiplo;
    }

    public String getEtichetta() { return etichetta; }
    public String getSigla() { return sigla; }
    public Class<?> getGruppoValidazione() { return gruppoValidazione; }
    public boolean isMultiplo() { return multiplo; }

    /** Documento da cui riusare (precompilare) i dati. */
    public TipoDocumento precedente() {
        return switch (this) {
            case PRE_NOTIFICA -> null;
            case NOTIFICA -> PRE_NOTIFICA;
            case RELAZIONE_INTERMEDIA, RELAZIONE_PROGRESSI, RELAZIONE_FINALE -> NOTIFICA;
        };
    }

    /** Documento che deve essere già stato inviato prima di poter inviare questo. */
    public TipoDocumento richiedeInviato() {
        return precedente();
    }
}
