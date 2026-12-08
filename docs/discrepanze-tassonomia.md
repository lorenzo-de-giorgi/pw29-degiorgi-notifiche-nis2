# Tabella delle discrepanze tra la tassonomia ufficiale e il modello adottato

| | |
| --- | --- |
| Documento ufficiale | ACN - *Tassonomia Cyber dell'ACN* (TC-ACN), **versione 2.0** del 03/11/2025, https://www.acn.gov.it/portale/w/la-tassonomia-cyber-dellacn |
| Formato strutturato | Namespace `acn` del repository MISP taxonomies (`acn/machinetag.json`), https://github.com/MISP/misp-taxonomies/tree/main/acn |
| Data di acquisizione | 01/11/2026 – da ricontrollare prima della consegna; PDF in `docs/allegati/` |
| Versione caricata | `TC-ACN-2.0`, script `V2__tassonomia_tc_acn.sql` |

## Struttura ufficiale e modello adottato

| | Tassonomia ufficiale (v2.0) | Modello dell'applicazione |
|---|---|---|
| Livelli | 3: macrocategoria → predicato → valore | 2: `CATEGORIA` → `SOTTOCATEGORIA` |
| Numerosità | 4 macrocategorie, 21 predicati, 219 valori | 21 categorie, 219 sottocategorie |
| Uso | Vettore: un valore per ogni predicato pertinente | Una classificazione = un valore, versionata nel tempo |

## Discrepanze e adattamenti

## Discrepanze e adattamenti

| # | Voce ufficiale | Adattamento | Motivazione |
|---|---|---|---|
| 1 | Livello **macrocategoria** (BC, TT, TA, AC) | Riportata all'inizio della descrizione del predicato ("TT Threat Type - Malicious Code") | La traccia chiede categorie e sottocategorie; il terzo livello serve solo a raggruppare. Il file strutturato non contiene la macrocategoria: l'attribuzione segue il documento ACN |
| 2 | **Predicati** (21, es. `malicious-code`) | Caricati come `CATEGORIA` con lo stesso codice | Il nome del predicato è univoco e coincide con il machine tag `acn:<predicato>` |
| 3 | **Valori** (219) | Caricati come `SOTTOCATEGORIA` con codice `predicato:valore` (es. `malicious-code:ransomware`) | Lo stesso valore compare in più predicati (`other`, `unknown`…): serve il predicato nel codice per avere una chiave univoca |
| 4 | Codice più lungo: 81 caratteri | Colonna `voce_tassonomia.codice` a 100 caratteri | Contenere tutti i codici senza troncarli |
| 5 | Valori di `involved-asset` (98) con gerarchia nel nome (`hardware-network-device_router`) | Sottocategorie piatte, codice invariato | Un terzo livello solo per un predicato complicherebbe il modello; la gerarchia resta leggibile nel codice |
| 6 | Classificazione come **vettore di 21 predicati** | Un solo valore per versione di classificazione | Semplifica la riclassificazione e il confronto "precedente → nuova" richiesto dalla traccia. Sviluppo futuro: classificazione multi-valore |
| 7 | Descrizioni in inglese (`expanded`) più una descrizione estesa | Caricata solo l'etichetta `expanded` | Fedeltà all'originale ed etichette brevi nell'interfaccia |
| 8 | Concetti che sono sia predicato sia valore di un altro predicato (`brand-abuse` e `fraud:brand-abuse`, `availability` e `impact:availability`…) | Caricati entrambi, distinti dal codice | Riflettono prospettive diverse del documento ufficiale |
| 9 | Differenze rispetto alla v1.0 (22 predicati, 144 valori): eliminato il predicato del sistema operativo, `involved-asset` esteso a 98 valori | Caricata solo la v2.0 | Il prototipo parte dalla versione vigente; una versione successiva si aggiunge con un nuovo script |
| 10 | Fattispecie di **incidente significativo** (Allegati 3 e 4, Determinazione 379907/2025) | Non caricate come tassonomia: gestite dalle regole `regola_significativita` | Gli allegati dicono *quando* notificare, la TC-ACN *come* classificare |

## Conteggio

Esito della query in `docs/query-conteggio.sql` dopo le migrazioni V1–V3 (verificato anche da `TassonomiaConteggioTest`):

| Livello | Caricate | Documento ufficiale |
|---|---|---|
| CATEGORIA (predicati) | 21 | 21 |
| SOTTOCATEGORIA (valori) | 219 | 219 |

Valori per predicato: BC impact 9, root-cause 5, severity 4, victim-geography 8 · TT active-scanning 4, availability 6, brand-abuse 5, fraud 6, data-exposure 5, information-gathering 4, malicious-code 18, social-engineering 7, vulnerability 7 · TA adversary-motivation 6, adversary-type 4 · AC abusive-content 3, asset-source-geography 2, involved-asset 98, outlook 3, physical-security 4, vector 11.