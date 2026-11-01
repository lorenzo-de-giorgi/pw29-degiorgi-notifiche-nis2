-- V3 - Contesto organizzativo (parametri individuali)
-- Organizzazione inventata: BusBaleno S.p.A., trasporto pubblico locale.
-- Le soglie sono motivate in docs/contesto-e-soglie.md.

INSERT INTO organizzazione (denominazione, settore, tipo_soggetto, referente_csirt)
VALUES ('BusBaleno S.p.A. (fittizia)',
        'Trasporti - trasporto pubblico locale su gomma',
        'IMPORTANTE',
        'Referente CSIRT (demo)');

INSERT INTO servizio_critico (organizzazione_id, codice, nome, descrizione) VALUES
 ((SELECT id FROM organizzazione WHERE denominazione = 'BusBaleno S.p.A. (fittizia)'),
  'BIGLIETTERIA', 'Biglietteria online', 'Vendita di biglietti e abbonamenti tramite sito e app, con pagamento elettronico'),
 ((SELECT id FROM organizzazione WHERE denominazione = 'BusBaleno S.p.A. (fittizia)'),
  'AVM', 'Localizzazione mezzi (AVM)', 'Sistema di localizzazione automatica dei bus usato dalla centrale operativa'),
 ((SELECT id FROM organizzazione WHERE denominazione = 'BusBaleno S.p.A. (fittizia)'),
  'INFOMOBILITA', 'App infomobilità', 'Orari, arrivi in tempo reale e avvisi agli utenti');

-- Regole di significatività: un incidente è significativo se ALMENO UNA regola attiva è soddisfatta.
INSERT INTO regola_significativita (codice, servizio_id, grandezza, operatore, soglia, descrizione, motivazione, attiva) VALUES
 ('R1', (SELECT id FROM servizio_critico WHERE codice = 'BIGLIETTERIA'),
  'DURATA_INTERRUZIONE_MINUTI', 'GT', 120,
  'Interruzione della biglietteria online oltre 120 minuti',
  'Oltre due ore l''interruzione copre un''intera fascia di punta: gli utenti non possono acquistare titoli di viaggio validi.', TRUE),
 ('R2', (SELECT id FROM servizio_critico WHERE codice = 'AVM'),
  'DURATA_INTERRUZIONE_MINUTI', 'GT', 60,
  'Interruzione della localizzazione mezzi oltre 60 minuti',
  'Senza AVM la centrale operativa non può gestire emergenze e deviazioni: oltre un''ora il rischio per la sicurezza diventa rilevante.', TRUE),
 ('R3', NULL,
  'UTENTI_IMPATTATI', 'GTE', 5000,
  'Almeno 5.000 utenti impattati su qualsiasi servizio',
  'Circa il 10% degli utenti giornalieri stimati: soglia oltre la quale l''impatto sul servizio pubblico è esteso.', TRUE),
 ('R4', NULL,
  'DATI_PAGAMENTO', 'EQ', 1,
  'Coinvolgimento di dati di pagamento',
  'Il coinvolgimento di dati di pagamento espone gli utenti a frodi e rende l''incidente rilevante indipendentemente dalla durata.', TRUE),
 ('R5', (SELECT id FROM servizio_critico WHERE codice = 'INFOMOBILITA'),
  'DURATA_INTERRUZIONE_MINUTI', 'GT', 240,
  'Interruzione dell''app infomobilità oltre 240 minuti',
  'Servizio informativo con alternative (paline, sito): soglia più alta rispetto ai servizi operativi.', TRUE);
