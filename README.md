# Notifiche di incidente significativo al CSIRT Italia

Project Work n. 29 – Lorenzo De Giorgi (L-31, Università Telematica Pegaso)

Web application full stack per redigere e gestire le notifiche di incidente significativo al CSIRT Italia, secondo l'art. 25 del D.Lgs. 138/2024 (recepimento della direttiva NIS2) e la tassonomia cyber dell'ACN (TC-ACN). L'organizzazione usata come esempio, BusBaleno S.p.A., è fittizia.

## Cosa fa

- Registra un incidente e valuta in automatico se è **significativo**, applicando le regole definite dall'organizzazione per i propri servizi critici (R1–R5).
- Calcola le **scadenze** dell'art. 25, c. 5: pre-notifica entro 24 ore, notifica entro 72 ore, relazione finale entro un mese.
- Classifica l'incidente con la **tassonomia TC-ACN** e conserva lo storico delle riclassificazioni, segnalando quelle tardive.
- Guida la **compilazione dei cinque adempimenti**: ogni documento parte dai dati del precedente e non può essere inviato se mancano i campi obbligatori per quella lettera.
- All'invio **congela il documento** in uno snapshot JSON con impronta SHA-256, esportabile in PDF e JSON.
- Mostra la **traccia degli invii** e il **registro di audit** di tutte le operazioni.

L'invio non arriva davvero al CSIRT: il documento finalizzato si carica a mano sul portale dei servizi dell'ACN.

## Tecnologie

| Parte | Tecnologie |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Data JPA, Bean Validation, Flyway, OpenPDF, springdoc-openapi |
| Frontend | Angular 22, Tailwind CSS 4, icone Lucide |
| Database | H2 su file (sviluppo), PostgreSQL 16 (Docker) |
| Build | Maven Wrapper, npm, Docker Compose |

## Requisiti

- **Java 21**
- **Node.js 24** (o 22) con npm, solo se si lavora sul frontend
- **Docker Desktop**, solo per l'avvio con PostgreSQL

## Avvio

### Con Docker (consigliato per la prova)

```bash
docker compose up --build
```

Apre l'applicazione su http://localhost:8080 con PostgreSQL. Il primo avvio scarica le immagini e richiede qualche minuto. Per fermare: `docker compose down`.

### App unica senza Docker

```bash
cd frontend
npm install
npm run build
cd ..
./mvnw spring-boot:run
```

`npm run build` compila Angular in `src/main/resources/static`, da dove lo serve Spring Boot: l'applicazione è su http://localhost:8080 con il database H2 nella cartella `data/`. Su Windows usare `mvnw.cmd` al posto di `./mvnw`.

### Sviluppo

In due terminali:

```bash
./mvnw spring-boot:run
```

```bash
cd frontend
npx ng serve
```

L'interfaccia è su http://localhost:4200 e si ricarica a ogni modifica; le chiamate `/api` vengono inoltrate al backend sulla porta 8080.

## Indirizzi utili

| Indirizzo | Cosa c'è |
|---|---|
| http://localhost:8080 | Applicazione |
| http://localhost:8080/swagger-ui.html | Documentazione interattiva delle API |
| http://localhost:8080/h2-console | Console del database H2 (solo senza Docker): JDBC URL `jdbc:h2:file:./data/pw29db`, utente `sa`, password vuota |

Per ripartire con un database pulito in sviluppo basta cancellare la cartella `data/`: al riavvio Flyway ricrea schema, tassonomia e contesto.

## Test

```bash
./mvnw clean verify
```

Diciotto test coprono le soglie di significatività, il calcolo delle scadenze, i campi obbligatori di ogni adempimento, l'immutabilità dei documenti inviati, la riclassificazione tardiva e il conteggio delle voci della tassonomia.

## Struttura

```
├── src/main/java/…/notifiche_nis2/   backend Spring Boot
├── src/main/resources/db/migration/  migrazioni Flyway (schema, tassonomia, contesto)
├── src/test/                         test
├── frontend/                         applicazione Angular
├── docs/                             documentazione
├── Dockerfile
└── docker-compose.yml
```

## Documentazione

| Documento | Contenuto |
|---|---|
| [architettura.md](docs/architettura.md) | Strati, servizi, API REST, frontend, flusso di una notifica |
| [modello-dati.md](docs/modello-dati.md) | Diagramma entità-relazione e tabelle |
| [contesto-e-soglie.md](docs/contesto-e-soglie.md) | Organizzazione, servizi critici e regole di significatività |
| [matrice-campi.md](docs/matrice-campi.md) | Campi obbligatori per ogni adempimento (generata dal codice) |
| [traccia-riclassificazione.md](docs/traccia-riclassificazione.md) | Esempio di riclassificazione tardiva, generato da un test |
| [come-aggiornare-tassonomia.md](docs/come-aggiornare-tassonomia.md) | Procedura per una nuova versione della TC-ACN |
| [discrepanze-tassonomia.md](docs/discrepanze-tassonomia.md) | Differenze tra la tassonomia ufficiale e il modello adottato |
| [query-conteggio.sql](docs/query-conteggio.sql) | Query di verifica del numero di voci della tassonomia |
| [registro-decisioni.md](docs/registro-decisioni.md) | Scelte progettuali e motivazioni |
| [screenshot/](docs/screenshot) | Schermate dell'applicazione con dati di prova |

## Riferimenti normativi

- D.Lgs. 4 settembre 2024, n. 138, art. 25 (obblighi di notifica degli incidenti)
- Direttiva (UE) 2022/2555 (NIS2)
- Tassonomia cyber dell'ACN (TC-ACN), versione 2.0 del 3 novembre 2025
