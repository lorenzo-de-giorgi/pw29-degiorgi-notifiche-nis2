package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "servizio_critico")
public class ServizioCritico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organizzazione_id")
    private Organizzazione organizzazione;

    @Column(nullable = false, unique = true, length = 50)
    private String codice;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(length = 1000)
    private String descrizione;

    public Long getId() { return id; }
    public Organizzazione getOrganizzazione() { return organizzazione; }
    public void setOrganizzazione(Organizzazione organizzazione) { this.organizzazione = organizzazione; }
    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
}
