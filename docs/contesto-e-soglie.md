# Contestualizzazione: organizzazione, servizi critici e criteri di significatività

**Organizzazione**: BusBaleno S.p.A. (fittizia) – "arrivi in un baleno". Gestisce il trasporto pubblico locale su gomma in un bacino provinciale. Rientra nel settore Trasporti ed è un soggetto **importante**: si applicano gli incidenti significativi di base dell'Allegato 3 della Determinazione ACN 379907/2025.

| Servizio critico | Codice | Perché è critico |
|---|---|---|
| Biglietteria online | BIGLIETTERIA | Unico canale di acquisto digitale, pagamenti elettronici |
| Localizzazione mezzi (AVM) | AVM | Usato dalla centrale operativa per sicurezza e regolarità del servizio |
| App infomobilità | INFOMOBILITA | Informazione agli utenti; esistono canali alternativi |

## Regole

Un incidente è significativo se **almeno una** regola attiva è soddisfatta (OR logico). Le regole sono righe della tabella `regola_significativita`, caricate da `V3__contesto.sql`.

| Regola | Servizio | Espressione | Motivazione |
|---|---|---|---|
| R1 | Biglietteria | `DURATA_INTERRUZIONE_MINUTI > 120` | Due ore coprono un'intera fascia di punta: gli utenti non possono acquistare titoli validi |
| R2 | AVM | `DURATA_INTERRUZIONE_MINUTI > 60` | Senza AVM la centrale operativa non gestisce emergenze e deviazioni |
| R3 | Tutti | `UTENTI_IMPATTATI >= 5000` | Circa il 10% degli utenti giornalieri stimati |
| R4 | Tutti | `DATI_PAGAMENTO = 1` | Rischio di frode per gli utenti, indipendente dalla durata |
| R5 | Infomobilità | `DURATA_INTERRUZIONE_MINUTI > 240` | Servizio informativo con alternative (paline, sito): soglia più alta |

## Test di soglia

| Scenario | Valori | Esito atteso | Test |
|---|---|---|---|
| Appena sopra | Biglietteria, 121 minuti, 100 utenti, nessun dato di pagamento | Significativo (R1): flusso attivo | `SogliaSignificativitaTest.sopraSoglia_121minuti_attivaIlFlusso` |
| Sulla soglia | Biglietteria, 120 minuti, 100 utenti, nessun dato di pagamento | Non significativo: flusso non attivo | `SogliaSignificativitaTest.sottoSoglia_120minuti_nonAttivaIlFlusso` |
