# Architettura

L'applicazione è un monolite a strati: un unico jar Spring Boot espone le API REST e serve anche il frontend Angular compilato. Non ci sono servizi esterni: il PDF e il JSON dei documenti si caricano a mano sul portale dell'ACN, e la tassonomia TC-ACN è trascritta nel database tramite una migrazione Flyway.

## Strati

```mermaid
flowchart TB
    B["Browser<br/>Angular 22 + Tailwind CSS 4"]
    subgraph J["Spring Boot 4.1 (Java 21)"]
        C["Controller REST<br/>/api/**"]
        F["FrontendController<br/>index.html per i link diretti"]
        S["Servizi<br/>regole, scadenze, documenti, audit"]
        R["Repository Spring Data JPA"]
    end
    D[("H2 in sviluppo<br/>PostgreSQL 16 in Docker")]
    M["Migrazioni Flyway<br/>V1 schema · V2 tassonomia · V3 contesto"]

    B -- "JSON su HTTP" --> C
    B -- "GET /incidenti/..." --> F
    C --> S --> R --> D
    M --> D
```

| Strato | Pacchetto | Responsabilità |
|---|---|---|
| Presentazione | `frontend/` | Pagine Angular, validazione lato client, chiamate alle API |
| Controller | `controller` | Endpoint REST, conversione tra JSON e DTO, documentazione OpenAPI |
| DTO e validazione | `dto`, `validation` | Oggetti scambiati con il client; gruppi di Bean Validation per adempimento |
| Servizi | `service` | Logica di dominio: significatività, scadenze, classificazione, documenti, traccia, audit |
| Esportazione | `export` | PDF dei documenti (OpenPDF) e matrice dei campi obbligatori |
| Dominio | `domain` | Entità JPA ed enumerazioni |
| Persistenza | `repository` | Interfacce Spring Data JPA |
| Errori | `exception` | Eccezioni di dominio e risposte Problem Details (RFC 9457) |

Hibernate è in modalità `validate`: lo schema lo crea solo Flyway, e all'avvio Hibernate controlla che le entità coincidano.

## Servizi

| Servizio | Cosa fa |
|---|---|
| `SignificativitaService` | Applica le regole R1–R5 del contesto e decide se l'incidente è significativo |
| `ScadenzeService` | Calcola i termini dell'art. 25, c. 5 a partire dal momento di conoscenza (T0) |
| `ClassificazioneService` | Registra classificazioni e riclassificazioni; segna come tardive quelle successive a un invio |
| `DocumentoService` | Precompila, salva in bozza, valida e invia gli adempimenti; all'invio congela lo snapshot JSON e ne calcola l'impronta SHA-256 |
| `TracciaService` | Ricostruisce, per ogni invio, la classificazione vigente in quel momento |
| `TassonomiaService` | Legge la versione vigente della tassonomia TC-ACN |
| `AuditService` | Registra ogni operazione con utente e ora |

## API REST

| Metodo | Percorso | Uso |
|---|---|---|
| GET | `/api/contesto` | Organizzazione, servizi critici e regole di significatività |
| GET | `/api/audit` | Registro di audit |
| GET, POST | `/api/incidenti` | Elenco e registrazione degli incidenti |
| GET, PUT | `/api/incidenti/{id}` | Dettaglio con scadenze, classificazioni e documenti; modifica |
| POST | `/api/incidenti/{id}/valutazione` | Nuova valutazione della significatività |
| POST | `/api/incidenti/{id}/classificazioni` | Classificazione o riclassificazione |
| GET | `/api/incidenti/{id}/traccia` | Traccia degli invii (JSON); `traccia.md` per l'export Markdown |
| GET | `/api/incidenti/{id}/documenti/{tipo}/precompilato` | Dati ripresi dal documento precedente |
| PUT | `/api/incidenti/{id}/documenti/{tipo}` | Salvataggio in bozza |
| POST | `/api/incidenti/{id}/documenti/{tipo}/invio` | Validazione e invio |
| GET | `/api/documenti/{docId}/pdf`, `/json` | Export del documento inviato |
| GET | `/api/tassonomia/vigente`, `/versioni`, `/conteggio` | Tassonomia TC-ACN |
| GET | `/api/matrice` | Matrice dei campi obbligatori per adempimento (Markdown) |

La documentazione interattiva è su `/swagger-ui.html`. L'utente che esegue l'operazione arriva nell'header `X-Utente`: il prototipo non ha autenticazione.

## Frontend

```
frontend/src/app/
├── core/            modelli TypeScript, ApiService, gestione errori, interceptor, icone
└── pages/
    ├── elenco-incidenti/           /incidenti
    ├── nuovo-incidente/            /incidenti/nuovo
    ├── dettaglio-incidente/        /incidenti/:id
    ├── compilazione-adempimento/   /incidenti/:id/documenti/:tipo
    ├── traccia-incidente/          /incidenti/:id/traccia
    └── registro-audit/             /audit
```

Componenti standalone con signals e reactive forms. In sviluppo `ng serve` (porta 4200) inoltra `/api` al backend sulla porta 8080 tramite `proxy.conf.json`. Con `npm run build` l'app compilata finisce in `src/main/resources/static` e la serve Spring Boot.

## Flusso di una notifica

```mermaid
sequenceDiagram
    actor U as Referente CSIRT
    participant A as Angular
    participant API as Spring Boot
    participant DB as Database

    U->>A: Registra l'incidente
    A->>API: POST /api/incidenti
    API->>DB: salva e applica le regole R1–R5
    API-->>A: significativo, scadenze 24 h e 72 h
    U->>A: Classifica (TC-ACN)
    A->>API: POST /classificazioni
    U->>A: Compila la pre-notifica
    A->>API: GET /precompilato
    A->>API: PUT bozza, poi POST /invio
    API->>API: valida i campi obbligatori della lett. a
    API->>DB: snapshot JSON + SHA-256, documento immutabile
    API-->>A: INC-2026-xxx/PN/v1
    Note over A,DB: Notifica, relazioni e relazione finale seguono lo stesso schema
```

## Build ed esecuzione

| Modo | Comandi | Indirizzo |
|---|---|---|
| Sviluppo | `./mvnw spring-boot:run` e, in `frontend/`, `npx ng serve` | http://localhost:4200 |
| App unica | `npm run build` in `frontend/`, poi `./mvnw spring-boot:run` | http://localhost:8080 |
| Docker | `docker compose up --build` | http://localhost:8080 |

Il `Dockerfile` ha tre fasi: Node 24 compila Angular, Maven crea il jar che contiene il frontend, l'immagine finale contiene solo la JRE 21 e il jar. `docker-compose.yml` affianca PostgreSQL 16 (porta 5433 sull'host).
