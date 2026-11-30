# Come aggiornare la tassonomia

La versione vigente è la TC-ACN v2.0 (03/11/2025), caricata da `V2__tassonomia_tc_acn.sql`.
Se ACN pubblica una nuova versione **non si modifica la V2**: Flyway rifiuterebbe una migrazione già applicata, e le classificazioni già fatte devono restare collegate alla versione con cui sono state fatte.

## Procedura

1. Scaricare il documento ufficiale e il file strutturato aggiornati; salvare il PDF in `docs/allegati/`.
2. Creare un nuovo script, ad esempio `V4__tassonomia_tc_acn_x.sql`, che:
   - porta la versione corrente a non vigente:
     ```sql
     UPDATE versione_tassonomia SET vigente = FALSE WHERE vigente = TRUE;
     ```
   - inserisce la nuova versione con fonte, data di acquisizione e numeri attesi (`categorie_attese`, `sottocategorie_attese`), con `vigente = TRUE`;
   - inserisce le nuove voci collegate alla nuova versione.
3. Aggiornare i numeri attesi in `TassonomiaConteggioTest`, avviare `./mvnw clean verify` e verificare `coincide = true`.
4. Aggiornare `docs/discrepanze-tassonomia.md` con le differenze della nuova versione.

## Cosa succede ai dati esistenti

- Le classificazioni già fatte restano valide e puntano alle voci della vecchia versione.
- I documenti già inviati non cambiano: lo snapshot contiene la classificazione dell'epoca.
- Le nuove classificazioni accettano solo voci della versione vigente.
- Il codice Java non cambia.