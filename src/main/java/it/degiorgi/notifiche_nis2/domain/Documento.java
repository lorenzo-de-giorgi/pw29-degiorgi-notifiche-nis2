package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * Documento di un adempimento. In BOZZA il contenuto è modificabile;
 * all'invio viene congelato uno snapshot JSON con hash SHA-256 e da quel
 * momento il servizio rifiuta ogni modifica.
 */
@Entity
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TipoDocumento tipo;

    @Column(nullable = false)
    private Integer numeroVersione;

    /** Identificativo leggibile, es. INC-2026-001/NT/v1. */
    @Column(nullable = false, unique = true, length = 80)
    private String codiceVersione;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatoDocumento stato = StatoDocumento.BOZZA;

    @Column(nullable = false, length = 100000)
    private String contenuto;

    @Column(length = 200000)
    private String snapshot;

    @Column(length = 64)
    private String hashSha256;

    /** Classificazione in vigore al momento dell'invio. */
    @ManyToOne
    @JoinColumn(name = "classificazione_id")
    private Classificazione classificazione;

    private LocalDateTime scadenza;

    @Column(nullable = false)
    private LocalDateTime creatoIl;

    @Column(nullable = false)
    private LocalDateTime aggiornatoIl;

    private LocalDateTime inviatoIl;

    public boolean isInviato() { return stato == StatoDocumento.INVIATO; }

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public void setIncidente(Incidente incidente) { this.incidente = incidente; }
    public TipoDocumento getTipo() { return tipo; }
    public void setTipo(TipoDocumento tipo) { this.tipo = tipo; }
    public Integer getNumeroVersione() { return numeroVersione; }
    public void setNumeroVersione(Integer numeroVersione) { this.numeroVersione = numeroVersione; }
    public String getCodiceVersione() { return codiceVersione; }
    public void setCodiceVersione(String codiceVersione) { this.codiceVersione = codiceVersione; }
    public StatoDocumento getStato() { return stato; }
    public void setStato(StatoDocumento stato) { this.stato = stato; }
    public String getContenuto() { return contenuto; }
    public void setContenuto(String contenuto) { this.contenuto = contenuto; }
    public String getSnapshot() { return snapshot; }
    public void setSnapshot(String snapshot) { this.snapshot = snapshot; }
    public String getHashSha256() { return hashSha256; }
    public void setHashSha256(String hashSha256) { this.hashSha256 = hashSha256; }
    public Classificazione getClassificazione() { return classificazione; }
    public void setClassificazione(Classificazione classificazione) { this.classificazione = classificazione; }
    public LocalDateTime getScadenza() { return scadenza; }
    public void setScadenza(LocalDateTime scadenza) { this.scadenza = scadenza; }
    public LocalDateTime getCreatoIl() { return creatoIl; }
    public void setCreatoIl(LocalDateTime creatoIl) { this.creatoIl = creatoIl; }
    public LocalDateTime getAggiornatoIl() { return aggiornatoIl; }
    public void setAggiornatoIl(LocalDateTime aggiornatoIl) { this.aggiornatoIl = aggiornatoIl; }
    public LocalDateTime getInviatoIl() { return inviatoIl; }
    public void setInviatoIl(LocalDateTime inviatoIl) { this.inviatoIl = inviatoIl; }
}
