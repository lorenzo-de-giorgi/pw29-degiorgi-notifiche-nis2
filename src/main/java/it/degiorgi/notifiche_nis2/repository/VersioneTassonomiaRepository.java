package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.VersioneTassonomia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VersioneTassonomiaRepository extends JpaRepository<VersioneTassonomia, Long> {
    Optional<VersioneTassonomia> findFirstByVigenteTrue();
    List<VersioneTassonomia> findAllByOrderByDataAcquisizioneDesc();
}
