// Interfaccia web del prototipo: pagine statiche che chiamano le API REST con fetch().
'use strict';

const UTENTE = 'referente.csirt';
const PASSI = ['PRE_NOTIFICA', 'NOTIFICA', 'RELAZIONE_INTERMEDIA', 'RELAZIONE_PROGRESSI', 'RELAZIONE_FINALE'];
const ETICHETTE = {
  PRE_NOTIFICA: '1. Pre-notifica (24h)', NOTIFICA: '2. Notifica (72h)',
  RELAZIONE_INTERMEDIA: 'Relazione intermedia', RELAZIONE_PROGRESSI: 'Relazione sui progressi',
  RELAZIONE_FINALE: '3. Relazione finale'
};

// Campi del modulo per ogni adempimento. L'obbligatorietà viene letta dalla matrice generata dal codice.
const CAMPI = [
  { nome: 'descrizioneSintetica', etichetta: 'Descrizione sintetica', tipo: 'textarea', per: PASSI },
  { nome: 'origineMalevola', etichetta: 'Atti illegittimi o malevoli?', tipo: 'select', valori: ['SI', 'NO', 'NON_NOTO'], per: ['PRE_NOTIFICA', 'NOTIFICA'] },
  { nome: 'impattoTransfrontaliero', etichetta: 'Impatto transfrontaliero?', tipo: 'select', valori: ['SI', 'NO', 'NON_NOTO'], per: ['PRE_NOTIFICA', 'NOTIFICA', 'RELAZIONE_FINALE'] },
  { nome: 'gravita', etichetta: 'Gravità', tipo: 'select', valori: ['BASSA', 'MEDIA', 'ALTA', 'CRITICA'], per: ['NOTIFICA', 'RELAZIONE_FINALE'] },
  { nome: 'impatto', etichetta: 'Impatto', tipo: 'textarea', per: ['NOTIFICA', 'RELAZIONE_FINALE'] },
  { nome: 'indicatoriCompromissione', etichetta: 'Indicatori di compromissione (se disponibili)', tipo: 'textarea', per: ['NOTIFICA', 'RELAZIONE_FINALE'] },
  { nome: 'aggiornamentoSituazione', etichetta: 'Aggiornamento della situazione', tipo: 'textarea', per: ['RELAZIONE_INTERMEDIA', 'RELAZIONE_PROGRESSI'] },
  { nome: 'descrizioneDettagliata', etichetta: 'Descrizione dettagliata', tipo: 'textarea', per: ['RELAZIONE_FINALE'] },
  { nome: 'tipoMinacciaCausaOriginale', etichetta: 'Tipo di minaccia / causa originale', tipo: 'textarea', per: ['RELAZIONE_FINALE'] },
  { nome: 'misureMitigazione', etichetta: 'Misure di attenuazione', tipo: 'textarea', per: ['RELAZIONE_PROGRESSI', 'RELAZIONE_FINALE'] },
  { nome: 'statoGestione', etichetta: 'Stato della gestione', tipo: 'select', valori: ['IN_CORSO', 'CONCLUSA'], per: ['RELAZIONE_PROGRESSI', 'RELAZIONE_FINALE'] }
];

const stato = { incidente: null, passo: 'PRE_NOTIFICA', obbligatori: {} };
const $ = (id) => document.getElementById(id);
const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const data = (v) => v ? new Date(v).toLocaleString('it-IT', { dateStyle: 'short', timeStyle: 'short' }) : '-';

async function api(metodo, url, corpo) {
  const r = await fetch(url, {
    method: metodo,
    headers: { 'Content-Type': 'application/json', 'X-Utente': UTENTE },
    body: corpo === undefined ? undefined : JSON.stringify(corpo)
  });
  const testo = await r.text();
  let dati = testo;
  try { dati = testo ? JSON.parse(testo) : null; } catch (e) { /* risposta testuale */ }
  if (!r.ok) {
    let msg = (dati && dati.detail) || `Errore ${r.status}`;
    if (dati && dati.campiMancanti) msg += '\nCampi mancanti: ' + dati.campiMancanti.join(', ');
    if (dati && dati.errori) msg += '\n' + dati.errori.join('\n');
    throw new Error(msg);
  }
  return dati;
}

function messaggio(testo, tipo = 'ok') {
  const m = $('messaggio');
  m.textContent = testo;
  m.className = 'messaggio ' + tipo;
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
const nascondiMessaggio = () => $('messaggio').classList.add('nascosto');

function mostra(vista) {
  document.querySelectorAll('main > section').forEach((s) => s.classList.add('nascosto'));
  $('vista-' + vista).classList.remove('nascosto');
  document.querySelectorAll('nav button').forEach((b) => b.classList.toggle('attivo', b.dataset.vista === vista));
}

// ------------------------------------------------------------------ avvio

async function avvio() {
  document.querySelectorAll('nav button').forEach((b) => b.addEventListener('click', () => apriVista(b.dataset.vista)));
  $('torna').addEventListener('click', (e) => { e.preventDefault(); apriVista('elenco'); });
  $('form-incidente').addEventListener('submit', creaIncidente);
  $('btn-classifica').addEventListener('click', classifica);
  $('btn-bozza').addEventListener('click', salvaBozza);
  $('btn-invia').addEventListener('click', invia);
  try {
    const [contesto, matrice] = await Promise.all([api('GET', '/api/contesto'), api('GET', '/api/matrice')]);
    const org = contesto.organizzazioni[0];
    $('org').textContent = org ? `${org.denominazione} · ${org.settore} · soggetto ${org.tipoSoggetto}` : '';
    $('sel-servizio').innerHTML = contesto.servizi.map((s) => `<option value="${esc(s.codice)}">${esc(s.nome)}</option>`).join('');
    stato.obbligatori = leggiMatrice(matrice);
    renderContesto(contesto);
    await apriVista('elenco');
  } catch (e) { messaggio(e.message, 'errore'); }
}

/** Ricava dalla matrice Markdown generata dal backend quali campi sono obbligatori per ogni adempimento. */
function leggiMatrice(md) {
  const righe = md.split('\n').filter((r) => r.startsWith('|'));
  const intestazione = righe[0].split('|').map((c) => c.trim());
  const ris = {};
  righe.slice(2).forEach((r) => {
    const celle = r.split('|').map((c) => c.trim());
    intestazione.forEach((tipo, k) => {
      if (k > 1 && tipo && celle[k] === 'X') (ris[tipo] = ris[tipo] || new Set()).add(celle[1]);
    });
  });
  return ris;
}

async function apriVista(vista) {
  nascondiMessaggio();
  mostra(vista);
  if (vista === 'elenco') await caricaElenco();
  if (vista === 'tassonomia') await caricaTassonomia();
  if (vista === 'nuovo') {
    const adesso = new Date(Date.now() - new Date().getTimezoneOffset() * 60000);
    document.querySelector('[name=momentoConoscenza]').value = adesso.toISOString().slice(0, 16);
  }
}

// ------------------------------------------------------------------ elenco e creazione

async function caricaElenco() {
  const incidenti = await api('GET', '/api/incidenti');
  $('tabella-incidenti').innerHTML = incidenti.length === 0
    ? '<tr><td colspan="5" class="quiet">Nessun incidente. Creane uno da "Nuovo incidente".</td></tr>'
    : incidenti.map((i) => `<tr class="cliccabile" data-id="${i.id}">
        <td>${esc(i.codice)}</td><td>${esc(i.titolo)}</td><td>${esc(i.servizio.nome)}</td>
        <td>${data(i.momentoConoscenza)}</td><td>${badgeSignificativo(i.significativo)}</td></tr>`).join('');
  document.querySelectorAll('#tabella-incidenti tr[data-id]').forEach((tr) =>
    tr.addEventListener('click', () => apriIncidente(tr.dataset.id)));
}

const badgeSignificativo = (s) => s ? '<span class="badge si">Sì</span>' : '<span class="badge no">No</span>';

async function creaIncidente(e) {
  e.preventDefault();
  const f = new FormData(e.target);
  const corpo = {
    titolo: f.get('titolo'), descrizione: f.get('descrizione'), servizioCodice: f.get('servizioCodice'),
    momentoConoscenza: f.get('momentoConoscenza') + ':00',
    utentiImpattati: Number(f.get('utentiImpattati')), durataInterruzioneMinuti: Number(f.get('durataInterruzioneMinuti')),
    datiPersonaliCoinvolti: f.get('datiPersonaliCoinvolti') === 'on', datiPagamentoCoinvolti: f.get('datiPagamentoCoinvolti') === 'on'
  };
  try {
    const i = await api('POST', '/api/incidenti', corpo);
    e.target.reset();
    await apriIncidente(i.id);
    messaggio(i.significativo
      ? `Incidente ${i.codice} SIGNIFICATIVO: flusso di notifica attivato.\nRegole: ${i.regoleAttivate}`
      : `Incidente ${i.codice} non significativo: nessuna regola soddisfatta, il flusso di notifica non si attiva.`,
      i.significativo ? 'ok' : 'errore');
  } catch (err) { messaggio(err.message, 'errore'); }
}

// ------------------------------------------------------------------ dettaglio

async function apriIncidente(id) {
  mostra('dettaglio');
  const [d, voci] = await Promise.all([api('GET', '/api/incidenti/' + id), api('GET', '/api/tassonomia/vigente')]);
  stato.incidente = d;
  const i = d.incidente;
  $('intestazione-incidente').innerHTML = `
    <h2>${esc(i.codice)} · ${esc(i.titolo)} ${badgeSignificativo(i.significativo)}</h2>
    <p class="quiet">Servizio: ${esc(i.servizio.nome)} · T0: ${data(i.momentoConoscenza)} ·
      utenti impattati: ${i.utentiImpattati} · interruzione: ${i.durataInterruzioneMinuti} min ·
      dati personali: ${i.datiPersonaliCoinvolti ? 'sì' : 'no'} · dati di pagamento: ${i.datiPagamentoCoinvolti ? 'sì' : 'no'}</p>
    <p class="quiet">${i.significativo ? 'Criteri soddisfatti: ' + esc(i.regoleAttivate) : 'Nessun criterio di significatività soddisfatto: flusso non attivo.'}</p>`;

  $('lista-scadenze').innerHTML = d.scadenze.map((s) => `<li>${ETICHETTE[s.tipo]}: <strong>${s.termine ? data(s.termine) : 'dopo la notifica'}</strong>
      ${s.adempiuto ? '<span class="badge si">inviata</span>' : ''} ${s.inRitardo ? '<span class="badge ritardo">in ritardo</span>' : ''}</li>`).join('');

  const corrente = d.classificazioni[d.classificazioni.length - 1];
  $('classificazione-corrente').textContent = corrente ? `Corrente: ${corrente.codiceNuovo} ${corrente.descrizioneNuova} (v${corrente.versione})` : 'Non ancora classificato';
  $('sel-voce').innerHTML = voci.filter((v) => v.livello === 'SOTTOCATEGORIA')
    .map((v) => `<option value="${esc(v.codice)}">${esc(v.codicePadre)} › ${esc(v.codice)} ${esc(v.descrizione)}</option>`).join('');
  $('storico-classificazioni').innerHTML = d.classificazioni.map((c) => `<li>v${c.versione}: ${esc(c.codicePrecedente || '—')} → <strong>${esc(c.codiceNuovo)}</strong>
      · ${data(c.istante)} ${c.tardiva ? '<span class="badge ritardo">tardiva</span>' : ''}<br><span class="quiet">${esc(c.motivazione || '')}</span></li>`).join('');

  $('tabella-documenti').innerHTML = d.documenti.length === 0 ? '<tr><td colspan="7" class="quiet">Nessun documento</td></tr>'
    : d.documenti.map((doc) => `<tr><td>${esc(doc.codiceVersione)}</td><td>${esc(doc.tipo)}</td>
        <td><span class="badge ${doc.stato === 'INVIATO' ? 'si' : 'bozza'}">${esc(doc.stato)}</span></td>
        <td>${data(doc.scadenza)}</td><td>${data(doc.inviatoIl)}</td><td><code>${esc((doc.hashSha256 || '').slice(0, 12))}</code></td>
        <td><a href="/api/documenti/${doc.id}/pdf" target="_blank">PDF</a> · <a href="/api/documenti/${doc.id}/json" target="_blank">JSON</a></td></tr>`).join('');
  $('link-traccia').href = `/api/incidenti/${id}/traccia.md`;

  $('passi').innerHTML = PASSI.map((p) => {
    const inviato = d.documenti.some((doc) => doc.tipo === p && doc.stato === 'INVIATO');
    return `<button data-passo="${p}" class="${p === stato.passo ? 'attivo' : ''}">${ETICHETTE[p]}${inviato ? ' ✓' : ''}</button>`;
  }).join('');
  document.querySelectorAll('#passi button').forEach((b) => b.addEventListener('click', () => apriPasso(b.dataset.passo)));
  await apriPasso(stato.passo);
}

async function apriPasso(passo) {
  stato.passo = passo;
  document.querySelectorAll('#passi button').forEach((b) => b.classList.toggle('attivo', b.dataset.passo === passo));
  const i = stato.incidente.incidente;
  const inviato = stato.incidente.documenti.some((d) => d.tipo === passo && d.stato === 'INVIATO')
    && !['RELAZIONE_INTERMEDIA', 'RELAZIONE_PROGRESSI'].includes(passo);
  const form = $('form-documento');
  const obbl = stato.obbligatori[passo] || new Set();

  if (!i.significativo) {
    form.innerHTML = '<p class="quiet largo">Il flusso di notifica non è attivo per questo incidente.</p>';
    $('btn-bozza').disabled = $('btn-invia').disabled = true;
    return;
  }
  const dati = await api('GET', `/api/incidenti/${i.id}/documenti/${passo}/precompilato`);
  form.innerHTML = CAMPI.filter((c) => c.per.includes(passo)).map((c) => {
    const etichetta = `${esc(c.etichetta)}${obbl.has(c.nome) ? ' <span class="obbl">*</span>' : ''}`;
    const valore = dati[c.nome] ?? '';
    if (c.tipo === 'select') {
      return `<label>${etichetta}<select name="${c.nome}"><option value="">—</option>${c.valori.map((v) =>
        `<option ${v === valore ? 'selected' : ''}>${v}</option>`).join('')}</select></label>`;
    }
    return `<label class="largo">${etichetta}<textarea name="${c.nome}" rows="2">${esc(valore)}</textarea></label>`;
  }).join('') + `<p class="quiet largo">Classificazione inserita automaticamente: <strong>${esc(dati.classificazioneCodice || 'nessuna')}</strong>.
      ${inviato ? ' Documento già inviato: immutabile.' : ''}</p>`;
  form.classList.toggle('bloccato', inviato);
  form.querySelectorAll('input, select, textarea').forEach((el) => { el.disabled = inviato; });
  $('btn-bozza').disabled = $('btn-invia').disabled = inviato;
}

function leggiForm() {
  const corpo = {};
  $('form-documento').querySelectorAll('[name]').forEach((el) => { corpo[el.name] = el.value === '' ? null : el.value; });
  return corpo;
}

async function salvaBozza() {
  const id = stato.incidente.incidente.id;
  try {
    const d = await api('PUT', `/api/incidenti/${id}/documenti/${stato.passo}`, leggiForm());
    await apriIncidente(id);
    messaggio(`Bozza salvata: ${d.codiceVersione}`);
  } catch (e) { messaggio(e.message, 'errore'); }
}

async function invia() {
  const id = stato.incidente.incidente.id;
  try {
    await api('PUT', `/api/incidenti/${id}/documenti/${stato.passo}`, leggiForm());
    const d = await api('POST', `/api/incidenti/${id}/documenti/${stato.passo}/invio`);
    await apriIncidente(id);
    messaggio(`${ETICHETTE[stato.passo]} inviata: ${d.codiceVersione}\nHash SHA-256: ${d.hashSha256}`);
  } catch (e) { messaggio(e.message, 'errore'); }
}

async function classifica() {
  const id = stato.incidente.incidente.id;
  try {
    const r = await api('POST', `/api/incidenti/${id}/classificazioni`,
      { codiceVoce: $('sel-voce').value, motivazione: $('motivazione').value || null });
    $('motivazione').value = '';
    await apriIncidente(id);
    messaggio(`Classificazione v${r.versione}: ${r.codice}${r.tardiva ? ' (riclassificazione tardiva: i documenti già inviati restano invariati)' : ''}`);
  } catch (e) { messaggio(e.message, 'errore'); }
}

// ------------------------------------------------------------------ contesto e tassonomia

function renderContesto(c) {
  const servizio = (id) => (c.servizi.find((s) => s.id === id) || {}).nome || 'Tutti i servizi';
  $('contenuto-contesto').innerHTML = `
    <div class="scheda"><h3>Servizi critici</h3><ul class="lista">${c.servizi.map((s) =>
      `<li><strong>${esc(s.nome)}</strong> (${esc(s.codice)}) — ${esc(s.descrizione)}</li>`).join('')}</ul></div>
    <div class="scheda"><h3>Regole di significatività</h3><p class="quiet">Un incidente è significativo se almeno una regola è soddisfatta.</p>
    <table><thead><tr><th>Codice</th><th>Servizio</th><th>Regola</th><th>Motivazione</th></tr></thead><tbody>${c.regole.map((r) =>
      `<tr><td>${esc(r.codice)}</td><td>${esc(r.servizio ? r.servizio.nome : servizio(null))}</td>
       <td><code>${esc(r.grandezza)} ${esc(r.operatore)} ${esc(r.soglia)}</code><br>${esc(r.descrizione)}</td><td>${esc(r.motivazione)}</td></tr>`).join('')}</tbody></table></div>`;
}

async function caricaTassonomia() {
  const [voci, conteggio] = await Promise.all([api('GET', '/api/tassonomia/vigente'), api('GET', '/api/tassonomia/conteggio')]);
  $('conteggio').textContent = `Versione ${conteggio.versione} (acquisita il ${conteggio.dataAcquisizione}): ` +
    `${conteggio.categorieCaricate} categorie e ${conteggio.sottocategorieCaricate} sottocategorie caricate; ` +
    `attese ${conteggio.categorieAttese} e ${conteggio.sottocategorieAttese} → ${conteggio.coincide ? 'coincide' : 'NON coincide'}.`;
  $('tabella-voci').innerHTML = voci.map((v) => `<tr><td>${esc(v.codice)}</td><td>${esc(v.codicePadre || '')}</td>
    <td>${esc(v.livello)}</td><td>${esc(v.descrizione)}</td></tr>`).join('');
}

avvio();
