package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.RegolaSignificativita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegolaSignificativitaRepository extends JpaRepository<RegolaSignificativita, Long> {
    List<RegolaSignificativita> findByAttivaTrueOrderByCodice();
}
