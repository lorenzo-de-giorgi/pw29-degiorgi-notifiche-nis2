# Contesto organizzativo e criteri di significatività

> Organizzazione **fittizia** creata per il Project Work. Nessun dato reale.

## Organizzazione

| | |
|---|---|
| Denominazione | BusBaleno S.p.A. (fittizia) |
| Settore | Trasporti – trasporto pubblico locale su gomma |
| Classificazione NIS2 | Soggetto **importante** (D.Lgs. 138/2024, Allegato IV) |
| Utenza | circa 50.000 passeggeri al giorno |
| Ruolo che usa l'applicazione | Referente CSIRT |

## Servizi critici

| Codice | Servizio | Perché è critico |
| --- | --- | --- |
| `BIGLIETTERIA` | Biglietteria online (sito e app, pagamento elettronico) | Senza gli utneti non posso acquistare biglietti per il viaggio; tratta dati sensibili (dati di pagamento) |
| `AVM` | Localizzazione automatica dei mezzi | Serve per gestire il servizio e le emergenze dalla centrale operativa: impatta sulla sicurezza |
| `INFOMOBILITA` | App di infomobilità (orari e passaggi in tempo reale) | Informazi agli utenti; esistono alternative (paline, sito, orari statici) |

## Criteri e soglie di significatività

Un incidente viene considerato significativo, e attiva il flusso di notifica al CSIRT Italia, quando **almeno una** regola è soddisfatta.
Le soglie traducono in numeri i criteri dell'art. 25 del D.Lgs. 138/2024 (grave perturbazione dei servizi, danni considerevoli a persone) e le fattispecie degli Allegati 3 e 4 della Determinazione ACN 379907/2025.

| Regola | Servizio | Condizione | Motivazione |
|---|---|---|---|
| R1 | Biglietteria | interruzione **> 120 minuti** | Oltre due ore copre un'intera fascia di punta: gli utenti non possono acquistare titoli di viaggio |
| R2 | AVM | interruzione **> 60 minuti** | Senza localizzazione la centrale non segue i mezzi né gestisce le emergenze: soglia bassa perché tocca la sicurezza |
| R3 | tutti | utenti colpiti **≥ 5.000** | Circa il 10% dell'utenza giornaliera: impatto esteso a prescindere dal servizio |
| R4 | tutti | dati di pagamento coinvolti | Rischio concreto di frode per gli utenti, indipendentemente dalla durata |
| R5 | Infomobilità | interruzione **> 240 minuti** | Servizio informativo con alternative disponibili: soglia più alta |

Queste regole sono **dati**, non codice: sono configurabili e si trovano nella tabella `regola_significativita` (migrazione `V3__contesto.sql`) e possono essere modificate senza ricompilare il progetto.
Ogni regola che viene creata presenta la sua motivazione salvata accanto e quando un incidente risulta significativo viene registrato in modo da salvare quale regola è scattata.

## Verifica

Il test `SogliaSignificativitaTest` controlla il confine della regola R1:
- biglietteria ferma **121 minuti** → significativo (R1);
- biglietteria ferma **120 minuti** → non significativo.