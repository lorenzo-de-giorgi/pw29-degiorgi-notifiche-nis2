package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/** Dati comuni dell'incidente, inseriti una volta e riusati da tutti i documenti. */
@Entity
public class Incidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codice;

    @Column(nullable = false, length = 300)
    private String titolo;

    @Column(length = 4000)
    private String descrizione;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servizio_id")
    private ServizioCritico servizio;

    /** T0: momento in cui l'organizzazione è venuta a conoscenza dell'incidente. */
    @Column(nullable = false)
    private LocalDateTime momentoConoscenza;

    @Column(nullable = false)
    private Integer utentiImpattati;

    @Column(nullable = false)
    private Integer durataInterruzioneMinuti;

    @Column(nullable = false)
    private boolean datiPersonaliCoinvolti;

    @Column(nullable = false)
    private boolean datiPagamentoCoinvolti;

    /** NULL = non ancora valutato. */
    private Boolean significativo;

    @Column(length = 500)
    private String regoleAttivate;

    private LocalDateTime valutatoIl;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatoIncidente stato = StatoIncidente.APERTO;

    @Column(nullable = false)
    private LocalDateTime creatoIl;

    public Long getId() { return id; }
    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }
    public String getTitolo() { return titolo; }
    public void setTitolo(String titolo) { this.titolo = titolo; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public ServizioCritico getServizio() { return servizio; }
    public void setServizio(ServizioCritico servizio) { this.servizio = servizio; }
    public LocalDateTime getMomentoConoscenza() { return momentoConoscenza; }
    public void setMomentoConoscenza(LocalDateTime momentoConoscenza) { this.momentoConoscenza = momentoConoscenza; }
    public Integer getUtentiImpattati() { return utentiImpattati; }
    public void setUtentiImpattati(Integer utentiImpattati) { this.utentiImpattati = utentiImpattati; }
    public Integer getDurataInterruzioneMinuti() { return durataInterruzioneMinuti; }
    public void setDurataInterruzioneMinuti(Integer durataInterruzioneMinuti) { this.durataInterruzioneMinuti = durataInterruzioneMinuti; }
    public boolean isDatiPersonaliCoinvolti() { return datiPersonaliCoinvolti; }
    public void setDatiPersonaliCoinvolti(boolean datiPersonaliCoinvolti) { this.datiPersonaliCoinvolti = datiPersonaliCoinvolti; }
    public boolean isDatiPagamentoCoinvolti() { return datiPagamentoCoinvolti; }
    public void setDatiPagamentoCoinvolti(boolean datiPagamentoCoinvolti) { this.datiPagamentoCoinvolti = datiPagamentoCoinvolti; }
    public Boolean getSignificativo() { return significativo; }
    public void setSignificativo(Boolean significativo) { this.significativo = significativo; }
    public String getRegoleAttivate() { return regoleAttivate; }
    public void setRegoleAttivate(String regoleAttivate) { this.regoleAttivate = regoleAttivate; }
    public LocalDateTime getValutatoIl() { return valutatoIl; }
    public void setValutatoIl(LocalDateTime valutatoIl) { this.valutatoIl = valutatoIl; }
    public StatoIncidente getStato() { return stato; }
    public void setStato(StatoIncidente stato) { this.stato = stato; }
    public LocalDateTime getCreatoIl() { return creatoIl; }
    public void setCreatoIl(LocalDateTime creatoIl) { this.creatoIl = creatoIl; }
}
