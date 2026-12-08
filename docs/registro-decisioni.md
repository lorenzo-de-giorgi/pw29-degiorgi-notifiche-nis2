# Registro delle decisioni

Ogni voce riporta il problema, la decisione presa, le alternative valutate e il motivo della scelta.

| # | Decisione | Alternative scartate |
|---|---|---|
| D1 | Spring Boot 4.1 con Java 21 | Spring Boot 3.x |
| D2 | Schema scritto a mano con Flyway, Hibernate in `validate` | `ddl-auto: update` |
| D3 | Regole di significatività come dati nel database | Regole scritte nel codice |
| D4 | Una sola classe `DatiDocumento` con gruppi di validazione | Una classe per adempimento |
| D5 | Matrice dei campi generata dalle annotazioni | Matrice scritta a mano |
| D6 | Snapshot JSON + SHA-256 all'invio | Bloccare solo la modifica, senza fotografia |
| D7 | Classificazione append-only | Aggiornare la classificazione esistente |
| D8 | Tassonomia a due livelli, codici `predicato:valore` | Tre livelli; codici brevi |
| D9 | Un solo valore di tassonomia per classificazione | Vettore completo di predicati |
| D10 | H2 in sviluppo, PostgreSQL in Docker | Solo PostgreSQL |
| D11 | Errori nel formato Problem Details (RFC 9457) | Messaggi di errore personalizzati |
| D12 | Interfaccia in Angular con Tailwind CSS | JavaScript senza framework; Thymeleaf |
| D13 | Nessuna autenticazione nel prototipo | Spring Security con login |

## D1 – Spring Boot 4.1 con Java 21
**Decisione:** usare la versione proposta da Spring Initializr, con Java 21 (LTS).
**Alternative:** Spring Boot 3.x, più diffuso nelle guide.
**Motivazione:** è la versione corrente e supportata; Java 21 è LTS. Il prezzo è qualche differenza rispetto alla documentazione più diffusa (nomi degli starter, Jackson 3), affrontata durante lo sviluppo.

## D2 – Schema con Flyway e Hibernate in validazione
**Decisione:** lo schema è scritto in SQL nella migrazione V1; Hibernate controlla soltanto che le entità coincidano.
**Alternative:** lasciare che Hibernate crei o aggiorni le tabelle (`ddl-auto: update`).
**Motivazione:** lo schema è documentato e versionato, identico su H2 e PostgreSQL, e i dati di riferimento (tassonomia, contesto) si caricano nello stesso modo. Con `update` lo schema reale dipenderebbe dal codice e non sarebbe controllabile.

## D3 – Regole di significatività come dati
**Decisione:** ogni criterio è una riga di `regola_significativita` (grandezza, operatore, soglia, servizio, motivazione).
**Alternative:** condizioni `if` nel codice Java.
**Motivazione:** le soglie si cambiano senza ricompilare, ognuna porta la sua motivazione e l'esito registra quale regola è scattata. È anche più vicino a come un'organizzazione reale rivede i propri criteri.

## D4 – Una classe per tutti i documenti, gruppi di validazione
**Decisione:** `DatiDocumento` contiene tutti i campi dell'art. 25; ogni campo dichiara per quali adempimenti è obbligatorio.
**Alternative:** una classe diversa per ogni adempimento.
**Motivazione:** permette il riuso dei dati tra adempimenti (la notifica parte dalla pre-notifica) e definisce l'obbligatorietà in un solo punto.

## D5 – Matrice generata dal codice
**Decisione:** la matrice campo × adempimento è prodotta leggendo le annotazioni.
**Alternative:** tabella scritta a mano nella documentazione.
**Motivazione:** una tabella manuale può andare fuori sincrono con il codice; quella generata corrisponde sempre alle regole applicate.

## D6 – Snapshot e impronta SHA-256 all'invio
**Decisione:** all'invio si congela una copia JSON completa del documento e se ne calcola l'hash.
**Alternative:** limitarsi a bloccare le modifiche dei dati dopo l'invio.
**Motivazione:** i dati collegati (incidente, classificazione) possono cambiare anche dopo l'invio; lo snapshot conserva esattamente ciò che è stato trasmesso, e l'hash ne permette la verifica. PDF e JSON nascono dallo stesso snapshot.

## D7 – Classificazione append-only
**Decisione:** ogni (ri)classificazione è una nuova riga, con numero di versione, utente, momento e motivazione.
**Alternative:** aggiornare il valore della classificazione sull'incidente.
**Motivazione:** lo storico serve alla traccia e alla relazione finale (classificazione precedente e nuova); sovrascrivendo si perderebbe.

## D8 – Tassonomia a due livelli con codici `predicato:valore`
**Decisione:** predicati come CATEGORIA, valori come SOTTOCATEGORIA; macrocategoria nella descrizione.
**Alternative:** tre livelli; codici dei soli valori.
**Motivazione:** la traccia chiede categorie e sottocategorie; i valori si ripetono tra predicati (`other`, `unknown`), quindi serve il predicato nel codice. Dettagli in `discrepanze-tassonomia.md`.

## D9 – Un valore di tassonomia per classificazione
**Decisione:** l'incidente riceve un solo valore, il più rappresentativo, per ogni versione della classificazione.
**Alternative:** vettore con un valore per ogni predicato, come previsto dalla TC-ACN.
**Motivazione:** rende semplice e chiara la riclassificazione richiesta dalla traccia. La classificazione multi-valore è indicata come sviluppo futuro.

## D10 – H2 in sviluppo, PostgreSQL in Docker
**Decisione:** H2 su file in modalità PostgreSQL per sviluppare; profilo `postgres` con Docker Compose per l'esercizio.
**Alternative:** solo PostgreSQL anche in sviluppo.
**Motivazione:** H2 non richiede installazioni e i test girano su un database in memoria pulito; le stesse migrazioni garantiscono il comportamento identico su PostgreSQL, verificato con Docker.

## D11 – Problem Details per gli errori
**Decisione:** errori restituiti nel formato standard RFC 9457, con proprietà aggiuntive come `campiMancanti`.
**Alternative:** un formato di errore inventato.
**Motivazione:** è uno standard supportato da Spring, leggibile da qualsiasi client e coerente in tutta l'API.

## D12 – Angular con Tailwind CSS
**Decisione:** interfaccia come applicazione Angular separata che consuma le API REST, con Tailwind CSS per lo stile; il build è servito da Spring Boot.
**Alternative:** JavaScript senza framework (prima versione del prototipo); Thymeleaf lato server.
**Motivazione:** i form reattivi di Angular si adattano alla compilazione guidata degli adempimenti e alla validazione lato client; Tailwind permette un'interfaccia curata senza fogli di stile scritti a mano. Il backend resta indipendente dall'interfaccia, che passa sempre dalle stesse validazioni lato server.

## D13 – Nessuna autenticazione
**Decisione:** l'utente è indicato dall'header `X-Utente` (predefinito `referente.csirt`).
**Alternative:** Spring Security con login e ruoli.
**Motivazione:** la traccia si concentra sul processo di notifica; l'autenticazione è indicata come primo sviluppo futuro per un uso reale.