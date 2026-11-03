package it.degiorgi.notifiche_nis2.dto;

import it.degiorgi.notifiche_nis2.validation.Adempimento.Notifica;
import it.degiorgi.notifiche_nis2.validation.Adempimento.PreNotifica;
import it.degiorgi.notifiche_nis2.validation.Adempimento.RelazioneFinale;
import it.degiorgi.notifiche_nis2.validation.Adempimento.RelazioneIntermedia;
import it.degiorgi.notifiche_nis2.validation.Adempimento.RelazioneProgressi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Contenuto di un documento. Un'unica classe per tutti gli adempimenti:
 * i dati si sovrappongono e così si riusano passando da un documento al successivo.
 * L'obbligatorietà è differenziata con i gruppi di validazione.
 *
 * Riferimento: D.Lgs. 138/2024, art. 25, comma 5.
 */
public class DatiDocumento {

    public enum Valutazione { SI, NO, NON_NOTO }
    public enum Gravita { BASSA, MEDIA, ALTA, CRITICA }
    public enum StatoGestione { IN_CORSO, CONCLUSA }

    /** Sintesi dell'evento: richiesta in ogni documento. */
    @NotBlank(groups = {PreNotifica.class, Notifica.class, RelazioneIntermedia.class,
            RelazioneProgressi.class, RelazioneFinale.class})
    private String descrizioneSintetica;

    /** Lett. a): se l'incidente può derivare da atti illegittimi o malevoli ("ove possibile" -> ammesso NON_NOTO). */
    @NotNull(groups = {PreNotifica.class, Notifica.class})
    private Valutazione origineMalevola;

    /** Lett. a): possibile impatto transfrontaliero. Lett. d): impatto transfrontaliero nella relazione finale. */
    @NotNull(groups = {PreNotifica.class, Notifica.class, RelazioneFinale.class})
    private Valutazione impattoTransfrontaliero;

    /** Lett. b): valutazione iniziale della gravità. */
    @NotNull(groups = {Notifica.class, RelazioneFinale.class})
    private Gravita gravita;

    /** Lett. b): valutazione dell'impatto. */
    @NotBlank(groups = {Notifica.class, RelazioneFinale.class})
    private String impatto;

    /** Lett. b): indicatori di compromissione, "ove disponibili" -> facoltativo. */
    private String indicatoriCompromissione;

    /** Codice della voce di tassonomia: compilato dal sistema con la classificazione corrente. */
    @NotBlank(groups = {Notifica.class, RelazioneFinale.class})
    private String classificazioneCodice;

    /** Lett. c) ed e): aggiornamento della situazione. */
    @NotBlank(groups = {RelazioneIntermedia.class, RelazioneProgressi.class})
    private String aggiornamentoSituazione;

    /** Lett. d) punto 1: descrizione dettagliata, gravità e impatto. */
    @NotBlank(groups = {RelazioneFinale.class})
    private String descrizioneDettagliata;

    /** Lett. d) punto 2: tipo di minaccia o causa originale (root cause). */
    @NotBlank(groups = {RelazioneFinale.class})
    private String tipoMinacciaCausaOriginale;

    /** Lett. d): misure di attenuazione adottate e in corso. */
    @NotBlank(groups = {RelazioneProgressi.class, RelazioneFinale.class})
    private String misureMitigazione;

    /** Lett. d) / e): la relazione finale si invia solo a gestione conclusa. */
    @NotNull(groups = {RelazioneProgressi.class, RelazioneFinale.class})
    private StatoGestione statoGestione;

    /** Compilato dal sistema: storico delle (ri)classificazioni, esposto nella relazione finale. */
    private List<RiclassificazioneInfo> storicoClassificazioni = new ArrayList<>();

    /**
     * Riuso dei dati: copia nei campi di questo oggetto i valori non nulli di {@code altro}.
     * Usato per precompilare un documento dal precedente e per applicare le modifiche dell'utente.
     */
    public void unisci(DatiDocumento altro) {
        if (altro == null) return;
        if (altro.descrizioneSintetica != null) descrizioneSintetica = altro.descrizioneSintetica;
        if (altro.origineMalevola != null) origineMalevola = altro.origineMalevola;
        if (altro.impattoTransfrontaliero != null) impattoTransfrontaliero = altro.impattoTransfrontaliero;
        if (altro.gravita != null) gravita = altro.gravita;
        if (altro.impatto != null) impatto = altro.impatto;
        if (altro.indicatoriCompromissione != null) indicatoriCompromissione = altro.indicatoriCompromissione;
        if (altro.aggiornamentoSituazione != null) aggiornamentoSituazione = altro.aggiornamentoSituazione;
        if (altro.descrizioneDettagliata != null) descrizioneDettagliata = altro.descrizioneDettagliata;
        if (altro.tipoMinacciaCausaOriginale != null) tipoMinacciaCausaOriginale = altro.tipoMinacciaCausaOriginale;
        if (altro.misureMitigazione != null) misureMitigazione = altro.misureMitigazione;
        if (altro.statoGestione != null) statoGestione = altro.statoGestione;
        // classificazioneCodice e storicoClassificazioni sono gestiti dal sistema, non dall'utente.
    }

    public String getDescrizioneSintetica() { return descrizioneSintetica; }
    public void setDescrizioneSintetica(String v) { this.descrizioneSintetica = v; }
    public Valutazione getOrigineMalevola() { return origineMalevola; }
    public void setOrigineMalevola(Valutazione v) { this.origineMalevola = v; }
    public Valutazione getImpattoTransfrontaliero() { return impattoTransfrontaliero; }
    public void setImpattoTransfrontaliero(Valutazione v) { this.impattoTransfrontaliero = v; }
    public Gravita getGravita() { return gravita; }
    public void setGravita(Gravita v) { this.gravita = v; }
    public String getImpatto() { return impatto; }
    public void setImpatto(String v) { this.impatto = v; }
    public String getIndicatoriCompromissione() { return indicatoriCompromissione; }
    public void setIndicatoriCompromissione(String v) { this.indicatoriCompromissione = v; }
    public String getClassificazioneCodice() { return classificazioneCodice; }
    public void setClassificazioneCodice(String v) { this.classificazioneCodice = v; }
    public String getAggiornamentoSituazione() { return aggiornamentoSituazione; }
    public void setAggiornamentoSituazione(String v) { this.aggiornamentoSituazione = v; }
    public String getDescrizioneDettagliata() { return descrizioneDettagliata; }
    public void setDescrizioneDettagliata(String v) { this.descrizioneDettagliata = v; }
    public String getTipoMinacciaCausaOriginale() { return tipoMinacciaCausaOriginale; }
    public void setTipoMinacciaCausaOriginale(String v) { this.tipoMinacciaCausaOriginale = v; }
    public String getMisureMitigazione() { return misureMitigazione; }
    public void setMisureMitigazione(String v) { this.misureMitigazione = v; }
    public StatoGestione getStatoGestione() { return statoGestione; }
    public void setStatoGestione(StatoGestione v) { this.statoGestione = v; }
    public List<RiclassificazioneInfo> getStoricoClassificazioni() { return storicoClassificazioni; }
    public void setStoricoClassificazioni(List<RiclassificazioneInfo> v) { this.storicoClassificazioni = v; }
}
