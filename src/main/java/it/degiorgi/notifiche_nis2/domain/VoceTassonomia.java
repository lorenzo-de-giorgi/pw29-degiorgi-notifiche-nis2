package it.degiorgi.notifiche_nis2.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "voce_tassonomia")
public class VoceTassonomia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "versione_id")
    private VersioneTassonomia versione;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "padre_id")
    private VoceTassonomia padre;

    @Column(nullable = false, length = 100)
    private String codice;

    @Column(nullable = false, length = 1000)
    private String descrizione;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private LivelloVoce livello;

    public Long getId() { return id; }
    public VersioneTassonomia getVersione() { return versione; }
    public VoceTassonomia getPadre() { return padre; }
    public String getCodicePadre() { return padre == null ? null : padre.getCodice(); }
    public String getCodice() { return codice; }
    public String getDescrizione() { return descrizione; }
    public LivelloVoce getLivello() { return livello; }

    /** Etichetta leggibile, es. "malicious-code > malicious-code:ransomware Ransomware". */
    public String etichetta() {
        return (padre != null ? padre.getCodice() + " > " : "") + codice + " " + descrizione;
    }
}
