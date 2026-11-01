package it.degiorgi.notifiche_nis2.service;

import it.degiorgi.notifiche_nis2.domain.VersioneTassonomia;
import it.degiorgi.notifiche_nis2.domain.VoceTassonomia;
import it.degiorgi.notifiche_nis2.exception.RisorsaNonTrovataException;
import it.degiorgi.notifiche_nis2.repository.VersioneTassonomiaRepository;
import it.degiorgi.notifiche_nis2.repository.VoceTassonomiaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TassonomiaService {

    private final VersioneTassonomiaRepository versioni;
    private final VoceTassonomiaRepository voci;

    public TassonomiaService(VersioneTassonomiaRepository versioni, VoceTassonomiaRepository voci) {
        this.versioni = versioni;
        this.voci = voci;
    }

    public VersioneTassonomia versioneVigente() {
        return versioni.findFirstByVigenteTrue()
                .orElseThrow(() -> new IllegalStateException("Nessuna versione di tassonomia vigente"));
    }

    public List<VersioneTassonomia> versioni() {
        return versioni.findAllByOrderByDataAcquisizioneDesc();
    }

    public List<VoceTassonomia> vociVigenti() {
        return voci.findByVersioneVigenteTrueOrderByCodice();
    }

    /** Vincola la classificazione alla tassonomia: accetta solo voci della versione vigente. */
    public VoceTassonomia voceVigente(String codice) {
        return voci.findByVersioneVigenteTrueAndCodice(codice)
                .orElseThrow(() -> new RisorsaNonTrovataException(
                        "La voce '" + codice + "' non appartiene alla tassonomia vigente"));
    }

    /**
     * Esito della query di conteggio confrontato con i numeri attesi dal documento ufficiale.
     * Da riportare nel report.
     */
    public Map<String, Object> conteggio() {
        Map<String, Object> esito = new LinkedHashMap<>();
        long categorie = 0;
        long sottocategorie = 0;
        for (Object[] riga : voci.contaVociVigenti()) {
            String livello = String.valueOf(riga[0]);
            long totale = ((Number) riga[1]).longValue();
            if ("CATEGORIA".equals(livello)) categorie = totale;
            if ("SOTTOCATEGORIA".equals(livello)) sottocategorie = totale;
        }
        VersioneTassonomia v = versioneVigente();
        esito.put("versione", v.getCodice());
        esito.put("dataAcquisizione", v.getDataAcquisizione());
        esito.put("categorieCaricate", categorie);
        esito.put("sottocategorieCaricate", sottocategorie);
        esito.put("categorieAttese", v.getCategorieAttese());
        esito.put("sottocategorieAttese", v.getSottocategorieAttese());
        esito.put("coincide", categorie == v.getCategorieAttese() && sottocategorie == v.getSottocategorieAttese());
        return esito;
    }
}
