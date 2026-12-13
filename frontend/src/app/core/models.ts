// Tipi TypeScript che rispecchiano il JSON restituito dalle API REST del backend.

export type TipoDocumento =
  | 'PRE_NOTIFICA'
  | 'NOTIFICA'
  | 'RELAZIONE_INTERMEDIA'
  | 'RELAZIONE_PROGRESSI'
  | 'RELAZIONE_FINALE';

/** I cinque adempimenti dell'art. 25, c. 5. "multiplo" = ammette più invii; "precedente" = da inviare prima. */
export const TIPI_DOCUMENTO: {
  tipo: TipoDocumento;
  etichetta: string;
  lettera: string;
  multiplo: boolean;
  precedente: TipoDocumento | null;
}[] = [
  { tipo: 'PRE_NOTIFICA', etichetta: 'Pre-notifica (24 ore)', lettera: 'lett. a', multiplo: false, precedente: null },
  { tipo: 'NOTIFICA', etichetta: 'Notifica (72 ore)', lettera: 'lett. b', multiplo: false, precedente: 'PRE_NOTIFICA' },
  { tipo: 'RELAZIONE_INTERMEDIA', etichetta: 'Relazione intermedia', lettera: 'lett. c', multiplo: true, precedente: 'NOTIFICA' },
  { tipo: 'RELAZIONE_PROGRESSI', etichetta: 'Relazione sui progressi', lettera: 'lett. e', multiplo: true, precedente: 'NOTIFICA' },
  { tipo: 'RELAZIONE_FINALE', etichetta: 'Relazione finale', lettera: 'lett. d', multiplo: false, precedente: 'NOTIFICA' },
];

export type Valutazione = 'SI' | 'NO' | 'NON_NOTO';
export type Gravita = 'BASSA' | 'MEDIA' | 'ALTA' | 'CRITICA';
export type StatoGestione = 'IN_CORSO' | 'CONCLUSA';

export interface Organizzazione {
  id: number;
  denominazione: string;
  settore: string;
  tipoSoggetto: 'ESSENZIALE' | 'IMPORTANTE';
  referenteCsirt: string;
}

export interface ServizioCritico {
  id: number;
  codice: string;
  nome: string;
  descrizione: string | null;
  organizzazione: Organizzazione;
}

export interface RegolaSignificativita {
  id: number;
  codice: string;
  servizio: ServizioCritico | null;
  grandezza: string;
  operatore: 'GT' | 'GTE' | 'EQ';
  soglia: number;
  descrizione: string;
  motivazione: string;
  attiva: boolean;
}

export interface Contesto {
  organizzazioni: Organizzazione[];
  servizi: ServizioCritico[];
  regole: RegolaSignificativita[];
}

export interface Incidente {
  id: number;
  codice: string;
  titolo: string;
  descrizione: string | null;
  servizio: ServizioCritico;
  momentoConoscenza: string;
  utentiImpattati: number;
  durataInterruzioneMinuti: number;
  datiPersonaliCoinvolti: boolean;
  datiPagamentoCoinvolti: boolean;
  significativo: boolean | null;
  regoleAttivate: string | null;
  valutatoIl: string | null;
  stato: string;
  creatoIl: string;
}

export interface NuovoIncidente {
  titolo: string;
  descrizione?: string;
  servizioCodice: string;
  momentoConoscenza: string;
  utentiImpattati: number;
  durataInterruzioneMinuti: number;
  datiPersonaliCoinvolti: boolean;
  datiPagamentoCoinvolti: boolean;
}

export interface EsitoValutazione {
  significativo: boolean;
  regoleAttivate: string[];
}

export interface Scadenza {
  tipo: TipoDocumento;
  termine: string | null;
  adempiuto: boolean;
  inRitardo: boolean;
}

export interface RiclassificazioneInfo {
  versione: number;
  codicePrecedente: string | null;
  codiceNuovo: string;
  descrizioneNuova: string;
  istante: string;
  motivazione: string | null;
  utente: string;
  tardiva: boolean;
}

export interface VistaDocumento {
  id: number;
  tipo: TipoDocumento;
  codiceVersione: string;
  stato: 'BOZZA' | 'INVIATO';
  scadenza: string | null;
  inviatoIl: string | null;
  hashSha256: string | null;
}

export interface DettaglioIncidente {
  incidente: Incidente;
  scadenze: Scadenza[];
  classificazioni: RiclassificazioneInfo[];
  documenti: VistaDocumento[];
}

export interface DatiDocumento {
  descrizioneSintetica?: string | null;
  origineMalevola?: Valutazione | null;
  impattoTransfrontaliero?: Valutazione | null;
  gravita?: Gravita | null;
  impatto?: string | null;
  indicatoriCompromissione?: string | null;
  classificazioneCodice?: string | null;
  aggiornamentoSituazione?: string | null;
  descrizioneDettagliata?: string | null;
  tipoMinacciaCausaOriginale?: string | null;
  misureMitigazione?: string | null;
  statoGestione?: StatoGestione | null;
  storicoClassificazioni?: RiclassificazioneInfo[];
}

export interface VoceTassonomia {
  id: number;
  codice: string;
  codicePadre: string | null;
  descrizione: string;
  livello: 'CATEGORIA' | 'SOTTOCATEGORIA';
}

export interface EsitoClassificazione {
  versione: number;
  codice: string;
  tardiva: boolean;
}

export interface RigaTraccia {
  documentoId: number;
  codiceVersione: string;
  tipo: TipoDocumento;
  stato: string;
  inviatoIl: string | null;
  hashSha256: string | null;
  classificazioneAllInvio: string | null;
}

export interface EventoAudit {
  id: number;
  istante: string;
  utente: string;
  azione: string;
  entita: string;
  entitaId: number | null;
  dettaglio: string | null;
}

/** Campi obbligatori per ogni adempimento, letti dalla matrice generata dal backend. */
export type CampiObbligatori = Record<TipoDocumento, Set<string>>;
