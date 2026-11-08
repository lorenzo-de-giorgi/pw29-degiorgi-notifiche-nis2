package it.degiorgi.notifiche_nis2;

import it.degiorgi.notifiche_nis2.domain.Classificazione;
import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.Incidente;
import it.degiorgi.notifiche_nis2.domain.TipoDocumento;
import it.degiorgi.notifiche_nis2.repository.DocumentoRepository;
import it.degiorgi.notifiche_nis2.service.ClassificazioneService;
import it.degiorgi.notifiche_nis2.service.DocumentoService;
import it.degiorgi.notifiche_nis2.service.IncidenteService;
import it.degiorgi.notifiche_nis2.service.TracciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Scenario completo di riclassificazione tardiva:
 * ransomware sulla biglietteria -> pre-notifica -> notifica (classificato come ransomware)
 * -> l'analisi forense rivela un'esfiltrazione -> riclassificazione DOPO la notifica a 72h
 * -> relazione finale.
 *
 * Verifica che i documenti già trasmessi restino immutati e produce la traccia di esecuzione
 * (stato e identificativi di versione prima e dopo) in docs/traccia-riclassificazione.md.
 */
@SpringBootTest
@ActiveProfiles("test")
class RiclassificazioneTardivaTest {

    @Autowired IncidenteService incidenti;
    @Autowired DocumentoService documenti;
    @Autowired ClassificazioneService classificazioni;
    @Autowired TracciaService traccia;
    @Autowired DocumentoRepository documentoRepository;
    @Autowired JsonMapper json;

    @Test
    void riclassificazioneDopoLaNotificaA72Ore() throws Exception {
        Incidente i = incidenti.crea(Scenari.biglietteriaFerma(300), "referente.csirt");
        Long id = i.getId();

        classificazioni.classifica(id, "malicious-code:ransomware", null, "referente.csirt");               // ransomware
        documenti.salvaBozza(id, TipoDocumento.PRE_NOTIFICA, Scenari.preNotificaCompleta(), "referente.csirt");
        Documento pre = documenti.invia(id, TipoDocumento.PRE_NOTIFICA, "referente.csirt");
        documenti.salvaBozza(id, TipoDocumento.NOTIFICA, Scenari.integrazioneNotifica(), "referente.csirt");
        Documento notifica = documenti.invia(id, TipoDocumento.NOTIFICA, "referente.csirt");

        String prima = traccia.markdown(id, "PRIMA della riclassificazione");
        String hashPre = pre.getHashSha256();
        String hashNotifica = notifica.getHashSha256();
        String snapshotNotifica = notifica.getSnapshot();

        // --- riclassificazione tardiva
        Classificazione nuova = classificazioni.classifica(id, "impact:data-exfiltration",
                "L'analisi forense ha rilevato esfiltrazione di dati prima della cifratura", "referente.csirt");
        assertThat(nuova.isTardiva()).isTrue();
        assertThat(nuova.getNumeroVersione()).isEqualTo(2);

        // --- relazione finale
        documenti.salvaBozza(id, TipoDocumento.RELAZIONE_FINALE, Scenari.integrazioneRelazioneFinale(), "referente.csirt");
        Documento finale = documenti.invia(id, TipoDocumento.RELAZIONE_FINALE, "referente.csirt");

        String dopo = traccia.markdown(id, "DOPO la riclassificazione e la relazione finale");

        // 1. i documenti trasmessi sono immutati (stesso snapshot e stesso hash)
        Documento notificaRiletta = documentoRepository.findById(notifica.getId()).orElseThrow();
        assertThat(notificaRiletta.getSnapshot()).isEqualTo(snapshotNotifica);
        assertThat(notificaRiletta.getHashSha256()).isEqualTo(hashNotifica);
        assertThat(documentoRepository.findById(pre.getId()).orElseThrow().getHashSha256()).isEqualTo(hashPre);
        assertThat(json.readTree(snapshotNotifica).path("classificazione").path("codice").asString()).isEqualTo("malicious-code:ransomware");

        // 2. la relazione finale espone precedente, nuova, momento e motivazione
        JsonNode cambio = json.readTree(finale.getSnapshot()).path("riclassificazioni").get(0);
        assertThat(cambio.path("codicePrecedente").asString()).isEqualTo("malicious-code:ransomware");
        assertThat(cambio.path("codiceNuovo").asString()).isEqualTo("impact:data-exfiltration");
        assertThat(cambio.path("motivazione").asString()).contains("esfiltrazione");
        assertThat(cambio.path("istante").isMissingNode()).isFalse();
        assertThat(cambio.path("tardiva").asBoolean()).isTrue();
        assertThat(json.readTree(finale.getSnapshot()).path("classificazione").path("codice").asString()).isEqualTo("impact:data-exfiltration");

        // 3. traccia di esecuzione da allegare al report
        String report = "# Traccia di esecuzione - riclassificazione tardiva\n\n"
                + "Generata automaticamente da `RiclassificazioneTardivaTest`. Incidente " + i.getCodice() + ".\n\n"
                + prima + "\n" + dopo;
        Path file = Path.of("docs", "traccia-riclassificazione.md");
        Files.createDirectories(file.getParent());
        Files.writeString(file, report, StandardCharsets.UTF_8);
    }
}
