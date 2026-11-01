package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Una riga per ogni (ri)classificazione: lo storico è append-only.
 * La classificazione corrente è quella con numero di versione più alto.
 */
@Entity
public class Classificazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "voce_id")
    private VoceTassonomia voce;

    @Column(nullable = false)
    private Integer numeroVersione;

    @Column(nullable = false)
    private LocalDateTime istante;

    @Column(length = 1000)
    private String motivazione;

    @Column(nullable = false, length = 100)
    private String utente;

    /** TRUE se la classificazione è cambiata dopo l'invio della notifica a 72 ore. */
    @Column(nullable = false)
    private boolean tardiva;

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public void setIncidente(Incidente incidente) { this.incidente = incidente; }
    public VoceTassonomia getVoce() { return voce; }
    public void setVoce(VoceTassonomia voce) { this.voce = voce; }
    public Integer getNumeroVersione() { return numeroVersione; }
    public void setNumeroVersione(Integer numeroVersione) { this.numeroVersione = numeroVersione; }
    public LocalDateTime getIstante() { return istante; }
    public void setIstante(LocalDateTime istante) { this.istante = istante; }
    public String getMotivazione() { return motivazione; }
    public void setMotivazione(String motivazione) { this.motivazione = motivazione; }
    public String getUtente() { return utente; }
    public void setUtente(String utente) { this.utente = utente; }
    public boolean isTardiva() { return tardiva; }
    public void setTardiva(boolean tardiva) { this.tardiva = tardiva; }
}
