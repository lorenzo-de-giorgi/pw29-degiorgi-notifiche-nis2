-- Query di conteggio della tassonomia vigente, da confrontare con il documento ufficiale.
-- Esito atteso per TC-ACN 2.0: 21 categorie, 219 sottocategorie, coincide = true.

SELECT t.codice AS versione,
       t.data_acquisizione,
       COUNT(*) FILTER (WHERE v.livello = 'CATEGORIA') AS categorie_caricate,
       t.categorie_attese,
       COUNT(*) FILTER (WHERE v.livello = 'SOTTOCATEGORIA') AS sottocategorie_caricate,
       t.sottocategorie_attese,
       COUNT(*) FILTER (WHERE v.livello = 'CATEGORIA')      = t.categorie_attese
   AND COUNT(*) FILTER (WHERE v.livello = 'SOTTOCATEGORIA') = t.sottocategorie_attese AS coincide
FROM versione_tassonomia t
JOIN voce_tassonomia AS v ON v.versione_id = t.id
WHERE t.vigente
GROUP BY t.id, t.codice, t.data_acquisizione, t.categorie_attese, t.sottocategorie_attese;

-- Dettaglio: valori per ciascun predicato
SELECT p.codice AS predicato, COUNT(*) AS valori
FROM voce_tassonomia v
JOIN voce_tassonomia p ON v.padre_id = p.id
JOIN versione_tassonomia t ON v.versione_id = t.id
WHERE t.vigente
GROUP BY p.codice
ORDER BY p.codice;