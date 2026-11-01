package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {
    List<Incidente> findAllByOrderByMomentoConoscenzaDesc();
}
