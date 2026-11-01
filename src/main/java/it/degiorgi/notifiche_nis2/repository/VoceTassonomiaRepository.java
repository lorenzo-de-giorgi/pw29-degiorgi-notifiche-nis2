package it.degiorgi.notifiche_nis2.repository;

import it.degiorgi.notifiche_nis2.domain.VoceTassonomia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VoceTassonomiaRepository extends JpaRepository<VoceTassonomia, Long> {

    List<VoceTassonomia> findByVersioneVigenteTrueOrderByCodice();

    Optional<VoceTassonomia> findByVersioneVigenteTrueAndCodice(String codice);

    /**
     * Query di conteggio richiesta dalla traccia: numero di categorie e sottocategorie
     * caricate per la versione vigente. Il risultato va riportato nel report e deve
     * coincidere con il documento ufficiale allegato (vedi docs/query-conteggio.sql).
     */
    @Query(value = """
            SELECT v.livello AS livello, COUNT(*) AS totale
            FROM voce_tassonomia v
            JOIN versione_tassonomia t ON v.versione_id = t.id
            WHERE t.vigente = TRUE
            GROUP BY v.livello
            ORDER BY v.livello
            """, nativeQuery = true)
    List<Object[]> contaVociVigenti();
}
