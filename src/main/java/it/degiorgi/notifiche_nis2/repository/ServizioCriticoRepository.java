package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.ServizioCritico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServizioCriticoRepository extends JpaRepository<ServizioCritico, Long> {
    Optional<ServizioCritico> findByCodice(String codice);
}
