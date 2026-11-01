package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/**
 * Criterio di significatività espresso come regola implementabile:
 * "grandezza operatore soglia", eventualmente limitata a un servizio.
 * Le regole stanno nel database: si cambiano soglie senza ricompilare.
 */
@Entity
@Table(name = "regola_significativita")
public class RegolaSignificativita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codice;

    /** NULL = la regola vale per tutti i servizi. */
    @ManyToOne
    @JoinColumn(name = "servizio_id")
    private ServizioCritico servizio;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 40)
    private Grandezza grandezza;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 5)
    private Operatore operatore;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal soglia;

    @Column(nullable = false, length = 500)
    private String descrizione;

    @Column(nullable = false, length = 1000)
    private String motivazione;

    @Column(nullable = false)
    private boolean attiva = true;

    public Long getId() { return id; }
    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }
    public ServizioCritico getServizio() { return servizio; }
    public void setServizio(ServizioCritico servizio) { this.servizio = servizio; }
    public Grandezza getGrandezza() { return grandezza; }
    public void setGrandezza(Grandezza grandezza) { this.grandezza = grandezza; }
    public Operatore getOperatore() { return operatore; }
    public void setOperatore(Operatore operatore) { this.operatore = operatore; }
    public BigDecimal getSoglia() { return soglia; }
    public void setSoglia(BigDecimal soglia) { this.soglia = soglia; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public String getMotivazione() { return motivazione; }
    public void setMotivazione(String motivazione) { this.motivazione = motivazione; }
    public boolean isAttiva() { return attiva; }
    public void setAttiva(boolean attiva) { this.attiva = attiva; }
}
