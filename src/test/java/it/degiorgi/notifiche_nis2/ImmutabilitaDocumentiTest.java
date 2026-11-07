package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.service.DocumentoService;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica via API REST: un documento inviato non è più modificabile (HTTP 409). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImmutabilitaDocumentiTest {

    @Autowired MockMvc mvc;
    @Autowired JsonMapper json;
    @Autowired IncidenteService incidenti;
    @Autowired DocumentoService documenti;

    @Test
    void documentoInviatoNonModificabile() throws Exception {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "test");
        String corpo = json.writeValueAsString(Scenari.preNotificaCompleta());
        String url = "/api/incidenti/" + i.getId() + "/documenti/" + TipoDocumento.PRE_NOTIFICA;

        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stato").value("BOZZA"));
        mvc.perform(post(url + "/invio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stato").value("INVIATO"));
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void invioIncompletoRestituisce400ConCampiMancanti() throws Exception {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "test");
        String url = "/api/incidenti/" + i.getId() + "/documenti/" + TipoDocumento.PRE_NOTIFICA;

        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(post(url + "/invio"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campiMancanti").isArray());
    }
}
