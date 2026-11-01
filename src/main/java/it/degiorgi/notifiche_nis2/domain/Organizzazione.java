package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
public class Organizzazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String denominazione;

    @Column(nullable = false, length = 200)
    private String settore;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TipoSoggetto tipoSoggetto;

    @Column(nullable = false, length = 200)
    private String referenteCsirt;

    public Long getId() { return id; }
    public String getDenominazione() { return denominazione; }
    public void setDenominazione(String denominazione) { this.denominazione = denominazione; }
    public String getSettore() { return settore; }
    public void setSettore(String settore) { this.settore = settore; }
    public TipoSoggetto getTipoSoggetto() { return tipoSoggetto; }
    public void setTipoSoggetto(TipoSoggetto tipoSoggetto) { this.tipoSoggetto = tipoSoggetto; }
    public String getReferenteCsirt() { return referenteCsirt; }
    public void setReferenteCsirt(String referenteCsirt) { this.referenteCsirt = referenteCsirt; }
}
