package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "versione_tassonomia")
public class VersioneTassonomia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codice;

    @Column(nullable = false, length = 500)
    private String fonte;

    @Column(nullable = false)
    private LocalDate dataAcquisizione;

    @Column(nullable = false)
    private boolean vigente;

    @Column(nullable = false)
    private Integer categorieAttese;

    @Column(nullable = false)
    private Integer sottocategorieAttese;

    @Column(length = 1000)
    private String note;

    public Long getId() { return id; }
    public String getCodice() { return codice; }
    public String getFonte() { return fonte; }
    public LocalDate getDataAcquisizione() { return dataAcquisizione; }
    public boolean isVigente() { return vigente; }
    public Integer getCategorieAttese() { return categorieAttese; }
    public Integer getSottocategorieAttese() { return sottocategorieAttese; }
    public String getNote() { return note; }
}
