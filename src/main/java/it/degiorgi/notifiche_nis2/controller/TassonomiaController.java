package it.degiorgi.notifiche_nis2.controller;

import it.degiorgi.notifiche_nis2.domain.VersioneTassonomia;
import it.degiorgi.notifiche_nis2.domain.VoceTassonomia;
import it.degiorgi.notifiche_nis2.export.MatriceCampi;
import it.degiorgi.notifiche_nis2.service.TassonomiaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Tassonomia e matrice")
public class TassonomiaController {

    private final TassonomiaService tassonomia;

    public TassonomiaController(TassonomiaService tassonomia) {
        this.tassonomia = tassonomia;
    }

    @GetMapping("/tassonomia/vigente")
    @Operation(summary = "Voci della versione vigente (popolano i menu di classificazione)")
    public List<VoceTassonomia> vigente() {
        return tassonomia.vociVigenti();
    }

    @GetMapping("/tassonomia/versioni")
    @Operation(summary = "Versioni caricate, con data di acquisizione")
    public List<VersioneTassonomia> versioni() {
        return tassonomia.versioni();
    }

    @GetMapping("/tassonomia/conteggio")
    @Operation(summary = "Esito della query di conteggio confrontato con il documento ufficiale")
    public Map<String, Object> conteggio() {
        return tassonomia.conteggio();
    }

    @GetMapping(value = "/matrice", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Matrice campi x adempimento generata dal codice")
    public String matrice() {
        return MatriceCampi.markdown();
    }
}
