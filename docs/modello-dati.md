# Modello dei dati

Lo schema è creato dalla migrazione `V1__schema.sql` (Flyway). Hibernate è in modalità `validate`: controlla che le entità JPA coincidano con lo schema, senza modificarlo.

## Diagramma entità-relazione

```mermaid
erDiagram
    ORGANIZZAZIONE ||--o{ SERVIZIO_CRITICO : "ha"
    SERVIZIO_CRITICO |o--o{ REGOLA_SIGNIFICATIVITA : "è valutato da"
    SERVIZIO_CRITICO ||--o{ INCIDENTE : "è colpito da"
    VERSIONE_TASSONOMIA ||--o{ VOCE_TASSONOMIA : "contiene"
    VOCE_TASSONOMIA |o--o{ VOCE_TASSONOMIA : "padre di"
    INCIDENTE ||--o{ CLASSIFICAZIONE : "storico"
    VOCE_TASSONOMIA ||--o{ CLASSIFICAZIONE : "usata in"
    INCIDENTE ||--o{ DOCUMENTO : "genera"
    CLASSIFICAZIONE |o--o{ DOCUMENTO : "congelata in"

    ORGANIZZAZIONE { bigint id PK
        string denominazione
        string settore
        string tipo_soggetto
        string referente_csirt }
    SERVIZIO_CRITICO { bigint id PK
        bigint organizzazione_id FK
        string codice UK
        string nome
        string descrizione }
    REGOLA_SIGNIFICATIVITA { bigint id PK
        string codice UK
        bigint servizio_id FK "NULL = tutti"
        string grandezza
        string operatore
        decimal soglia
        string descrizione
        string motivazione
        boolean attiva }
    VERSIONE_TASSONOMIA { bigint id PK
        string codice UK
        string fonte
        date data_acquisizione
        boolean vigente
        int categorie_attese
        int sottocategorie_attese
        string note }
    VOCE_TASSONOMIA { bigint id PK
        bigint versione_id FK
        bigint padre_id FK
        string codice
        string descrizione
        string livello }
    INCIDENTE { bigint id PK
        string codice UK
        string titolo
        bigint servizio_id FK
        timestamp momento_conoscenza
        int utenti_impattati
        int durata_interruzione_minuti
        boolean dati_personali_coinvolti
        boolean dati_pagamento_coinvolti
        boolean significativo
        string regole_attivate
        string stato }
    CLASSIFICAZIONE { bigint id PK
        bigint incidente_id FK
        bigint voce_id FK
        int numero_versione
        timestamp istante
        string motivazione
        string utente
        boolean tardiva }
    DOCUMENTO { bigint id PK
        bigint incidente_id FK
        string tipo
        int numero_versione
        string codice_versione UK
        string stato
        string contenuto
        string snapshot
        string hash_sha256
        bigint classificazione_id FK
        timestamp inviato_il }
    EVENTO_AUDIT { bigint id PK
        timestamp istante
        string utente
        string azione
        string entita
        bigint entita_id
        string dettaglio }
```

`evento_audit` non ha chiavi esterne di proposito: il registro deve restare leggibile anche se un domani un oggetto venisse rimosso.

## Gruppi di tabelle

| Gruppo | Tabelle | Chi le riempie |
|---|---|---|
| Tassonomia ufficiale | `versione_tassonomia`, `voce_tassonomia` | Migrazione V2 (TC-ACN 2.0) |
| Contesto organizzativo | `organizzazione`, `servizio_critico`, `regola_significativita` | Migrazione V3 (BusBaleno) |
| Dati operativi | `incidente`, `classificazione`, `documento`, `evento_audit` | L'applicazione |

## Data dictionary

### organizzazione
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| denominazione | VARCHAR(200) | NOT NULL | Nome dell'organizzazione |
| settore | VARCHAR(200) | NOT NULL | Settore NIS2 |
| tipo_soggetto | VARCHAR(20) | NOT NULL | `ESSENZIALE` o `IMPORTANTE` |
| referente_csirt | VARCHAR(200) | NOT NULL | Referente per le notifiche |

### servizio_critico
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| organizzazione_id | BIGINT | FK, NOT NULL | Organizzazione proprietaria |
| codice | VARCHAR(50) | UNIQUE, NOT NULL | Codice breve (es. `BIGLIETTERIA`) |
| nome | VARCHAR(200) | NOT NULL | Nome leggibile |
| descrizione | VARCHAR(1000) | | Descrizione del servizio |

### regola_significativita
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| codice | VARCHAR(20) | UNIQUE, NOT NULL | Codice della regola (R1…R5) |
| servizio_id | BIGINT | FK | Servizio a cui si applica; NULL = tutti |
| grandezza | VARCHAR(40) | NOT NULL | `DURATA_INTERRUZIONE_MINUTI`, `UTENTI_IMPATTATI`, `DATI_PERSONALI`, `DATI_PAGAMENTO` |
| operatore | VARCHAR(5) | NOT NULL | `GT`, `GTE`, `EQ` |
| soglia | NUMERIC(15,2) | NOT NULL | Valore limite (per i booleani 1 = sì) |
| descrizione | VARCHAR(500) | NOT NULL | Testo mostrato quando la regola scatta |
| motivazione | VARCHAR(1000) | NOT NULL | Perché la soglia ha quel valore |
| attiva | BOOLEAN | NOT NULL, default TRUE | Permette di disattivare senza cancellare |

### versione_tassonomia
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| codice | VARCHAR(50) | UNIQUE, NOT NULL | Es. `TC-ACN-2.0` |
| fonte | VARCHAR(500) | NOT NULL | Documento ufficiale e URL |
| data_acquisizione | DATE | NOT NULL | Quando è stata scaricata |
| vigente | BOOLEAN | NOT NULL | Una sola versione vigente alla volta |
| categorie_attese | INTEGER | NOT NULL | Predicati dichiarati nel documento (21) |
| sottocategorie_attese | INTEGER | NOT NULL | Valori dichiarati nel documento (219) |
| note | VARCHAR(1000) | | Note sull'adattamento |

### voce_tassonomia
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| versione_id | BIGINT | FK, NOT NULL | Versione di appartenenza |
| padre_id | BIGINT | FK (auto-riferimento) | Predicato padre; NULL per le categorie |
| codice | VARCHAR(100) | NOT NULL, UNIQUE con versione | Es. `malicious-code:ransomware` |
| descrizione | VARCHAR(1000) | NOT NULL | Etichetta ufficiale |
| livello | VARCHAR(20) | NOT NULL | `CATEGORIA` o `SOTTOCATEGORIA` |

### incidente
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| codice | VARCHAR(30) | UNIQUE, NOT NULL | Es. `INC-2026-001` |
| titolo | VARCHAR(300) | NOT NULL | Titolo breve |
| descrizione | VARCHAR(4000) | | Descrizione |
| servizio_id | BIGINT | FK, NOT NULL | Servizio colpito |
| momento_conoscenza | TIMESTAMP | NOT NULL | T0, da cui decorrono 24 e 72 ore |
| utenti_impattati | INTEGER | NOT NULL | Utenti colpiti |
| durata_interruzione_minuti | INTEGER | NOT NULL | Durata del disservizio |
| dati_personali_coinvolti | BOOLEAN | NOT NULL | |
| dati_pagamento_coinvolti | BOOLEAN | NOT NULL | |
| significativo | BOOLEAN | | Esito della valutazione; NULL = non valutato |
| regole_attivate | VARCHAR(500) | | Regole scattate |
| valutato_il | TIMESTAMP | | Momento della valutazione |
| stato | VARCHAR(20) | NOT NULL | Stato dell'incidente |
| creato_il | TIMESTAMP | NOT NULL | Data di creazione |

### classificazione
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| incidente_id | BIGINT | FK, NOT NULL | Incidente classificato |
| voce_id | BIGINT | FK, NOT NULL | Voce della tassonomia scelta |
| numero_versione | INTEGER | NOT NULL, UNIQUE con incidente | 1 = prima classificazione, 2… = riclassificazioni |
| istante | TIMESTAMP | NOT NULL | Momento della (ri)classificazione |
| motivazione | VARCHAR(1000) | | Obbligatoria per le riclassificazioni |
| utente | VARCHAR(100) | NOT NULL | Chi l'ha fatta |
| tardiva | BOOLEAN | NOT NULL | TRUE se dopo l'invio della notifica |

### documento
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| incidente_id | BIGINT | FK, NOT NULL | Incidente |
| tipo | VARCHAR(30) | NOT NULL | `PRE_NOTIFICA`, `NOTIFICA`, `RELAZIONE_INTERMEDIA`, `RELAZIONE_PROGRESSI`, `RELAZIONE_FINALE` |
| numero_versione | INTEGER | NOT NULL, UNIQUE con incidente e tipo | Versione del documento |
| codice_versione | VARCHAR(80) | UNIQUE, NOT NULL | Es. `INC-2026-001/NT/v1` |
| stato | VARCHAR(20) | NOT NULL | `BOZZA` o `INVIATO` |
| contenuto | VARCHAR(100000) | NOT NULL | Dati in bozza (JSON) |
| snapshot | VARCHAR(200000) | | Documento congelato all'invio (JSON) |
| hash_sha256 | VARCHAR(64) | | Impronta dello snapshot |
| classificazione_id | BIGINT | FK | Classificazione corrente all'invio |
| scadenza | TIMESTAMP | | Termine di legge |
| creato_il, aggiornato_il | TIMESTAMP | NOT NULL | Date di gestione |
| inviato_il | TIMESTAMP | | Momento dell'invio |

### evento_audit
| Colonna | Tipo | Vincoli | Significato |
|---|---|---|---|
| id | BIGINT | PK | Identificativo |
| istante | TIMESTAMP | NOT NULL | Quando |
| utente | VARCHAR(100) | NOT NULL | Chi |
| azione | VARCHAR(50) | NOT NULL | Es. `CREA_INCIDENTE`, `INVIA_DOCUMENTO` |
| entita | VARCHAR(50) | NOT NULL | Tipo di oggetto |
| entita_id | BIGINT | | Id dell'oggetto |
| dettaglio | VARCHAR(2000) | | Dettaglio dell'operazione |

Indici: `documento(incidente_id)`, `classificazione(incidente_id)`, `evento_audit(entita, entita_id)`.