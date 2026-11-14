package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.Classificazione;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassificazioneRepository extends JpaRepository<Classificazione, Long> {
    List<Classificazione> findByIncidenteIdOrderByNumeroVersione(Long incidenteId);
    Optional<Classificazione> findFirstByIncidenteIdOrderByNumeroVersioneDesc(Long incidenteId);
}
