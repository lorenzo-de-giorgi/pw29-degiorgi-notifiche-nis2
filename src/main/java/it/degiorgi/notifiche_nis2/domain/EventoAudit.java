package it.degiorgi.notifiche_nis2.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Registro delle operazioni: chi ha fatto cosa, su quale entità, quando. */
@Entity
@Table(name = "evento_audit")
public class EventoAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime istante;

    @Column(nullable = false, length = 100)
    private String utente;

    @Column(nullable = false, length = 50)
    private String azione;

    @Column(nullable = false, length = 50)
    private String entita;

    private Long entitaId;

    @Column(length = 2000)
    private String dettaglio;

    protected EventoAudit() { }

    public EventoAudit(String utente, String azione, String entita, Long entitaId, String dettaglio) {
        this.istante = LocalDateTime.now();
        this.utente = utente;
        this.azione = azione;
        this.entita = entita;
        this.entitaId = entitaId;
        this.dettaglio = dettaglio;
    }

    public Long getId() { return id; }
    public LocalDateTime getIstante() { return istante; }
    public String getUtente() { return utente; }
    public String getAzione() { return azione; }
    public String getEntita() { return entita; }
    public Long getEntitaId() { return entitaId; }
    public String getDettaglio() { return dettaglio; }
}
