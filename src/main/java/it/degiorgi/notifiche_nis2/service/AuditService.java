package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.EventoAudit;
import it.degiorgi.notifiche_nis2.repository.EventoAuditRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final EventoAuditRepository repository;

    public AuditService(EventoAuditRepository repository) {
        this.repository = repository;
    }

    public void registra(String utente, String azione, String entita, Long entitaId, String dettaglio) {
        repository.save(new EventoAudit(utente, azione, entita, entitaId, dettaglio));
    }
}
