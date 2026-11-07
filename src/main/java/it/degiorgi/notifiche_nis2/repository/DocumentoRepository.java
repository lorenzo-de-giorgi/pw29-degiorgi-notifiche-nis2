package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.StatoDocumento;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findByIncidenteIdOrderByIdAsc(Long incidenteId);

    List<Documento> findByIncidenteIdAndTipoOrderByNumeroVersioneDesc(Long incidenteId, TipoDocumento tipo);

    Optional<Documento> findFirstByIncidenteIdAndTipoAndStatoOrderByNumeroVersioneDesc(
            Long incidenteId, TipoDocumento tipo, StatoDocumento stato);

    boolean existsByIncidenteIdAndStato(Long incidenteId, StatoDocumento stato);
}
