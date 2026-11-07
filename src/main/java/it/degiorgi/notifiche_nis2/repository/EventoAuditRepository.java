package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.EventoAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoAuditRepository extends JpaRepository<EventoAudit, Long> {
    List<EventoAudit> findTop200ByOrderByIstanteDesc();
}
