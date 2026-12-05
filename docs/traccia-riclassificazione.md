# Traccia di esecuzione - riclassificazione tardiva

Generata automaticamente da `RiclassificazioneTardivaTest`. Incidente INC-2026-006.

### PRIMA della riclassificazione

| Documento | Tipo | Stato | Inviato il | Hash SHA-256 (12 car.) | Classificazione all'invio |
|---|---|---|---|---|---|
| INC-2026-006/PN/v1 | PRE_NOTIFICA | INVIATO | 2026-12-05T11:05:34.540020 | 7000d1a8c7de | malicious-code:ransomware (v1) |
| INC-2026-006/NT/v1 | NOTIFICA | INVIATO | 2026-12-05T11:05:34.547975 | fca6b8f710dd | malicious-code:ransomware (v1) |

| Versione | Precedente | Nuova | Istante | Tardiva | Motivazione |
|---|---|---|---|---|---|
| v1 | - | malicious-code:ransomware | 2026-12-05T11:05:34.532247 | no | - |

### DOPO la riclassificazione e la relazione finale

| Documento | Tipo | Stato | Inviato il | Hash SHA-256 (12 car.) | Classificazione all'invio |
|---|---|---|---|---|---|
| INC-2026-006/PN/v1 | PRE_NOTIFICA | INVIATO | 2026-12-05T11:05:34.540020 | 7000d1a8c7de | malicious-code:ransomware (v1) |
| INC-2026-006/NT/v1 | NOTIFICA | INVIATO | 2026-12-05T11:05:34.547975 | fca6b8f710dd | malicious-code:ransomware (v1) |
| INC-2026-006/RF/v1 | RELAZIONE_FINALE | INVIATO | 2026-12-05T11:05:34.565950 | b1c2e230ff30 | impact:data-exfiltration (v2) |

| Versione | Precedente | Nuova | Istante | Tardiva | Motivazione |
|---|---|---|---|---|---|
| v1 | - | malicious-code:ransomware | 2026-12-05T11:05:34.532247 | no | - |
| v2 | malicious-code:ransomware | impact:data-exfiltration | 2026-12-05T11:05:34.555281 | sì | L'analisi forense ha rilevato esfiltrazione di dati prima della cifratura |
