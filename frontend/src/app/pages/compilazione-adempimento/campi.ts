// Descrizione dei campi di DatiDocumento per il modulo di compilazione.
// L'obbligatorietà NON è scritta qui: arriva dalla matrice generata dal backend.

export type TipoCampo = 'testo' | 'area' | 'valutazione' | 'gravita' | 'statoGestione';

export interface Campo {
  nome: string;
  etichetta: string;
  tipo: TipoCampo;
  aiuto: string;
}

export const CAMPI: Campo[] = [
  { nome: 'descrizioneSintetica', etichetta: 'Descrizione sintetica', tipo: 'area', aiuto: 'Sintesi dell’evento, richiesta in ogni documento' },
  { nome: 'origineMalevola', etichetta: 'Possibile origine illegittima o malevola', tipo: 'valutazione', aiuto: 'Art. 25, c. 5, lett. a' },
  { nome: 'impattoTransfrontaliero', etichetta: 'Impatto transfrontaliero', tipo: 'valutazione', aiuto: 'Lett. a (possibile) e lett. d (nella relazione finale)' },
  { nome: 'gravita', etichetta: 'Gravità', tipo: 'gravita', aiuto: 'Lett. b: valutazione iniziale della gravità' },
  { nome: 'impatto', etichetta: 'Impatto', tipo: 'area', aiuto: 'Lett. b: valutazione dell’impatto' },
  { nome: 'indicatoriCompromissione', etichetta: 'Indicatori di compromissione (IoC)', tipo: 'area', aiuto: 'Lett. b: ove disponibili' },
  { nome: 'aggiornamentoSituazione', etichetta: 'Aggiornamento della situazione', tipo: 'area', aiuto: 'Lett. c ed e' },
  { nome: 'descrizioneDettagliata', etichetta: 'Descrizione dettagliata', tipo: 'area', aiuto: 'Lett. d, punto 1: incidente, gravità e impatto' },
  { nome: 'tipoMinacciaCausaOriginale', etichetta: 'Tipo di minaccia o causa originale', tipo: 'area', aiuto: 'Lett. d, punto 2' },
  { nome: 'misureMitigazione', etichetta: 'Misure di attenuazione adottate e in corso', tipo: 'area', aiuto: 'Lett. d ed e' },
  { nome: 'statoGestione', etichetta: 'Stato della gestione', tipo: 'statoGestione', aiuto: 'La relazione finale richiede la gestione conclusa' },
];

export const OPZIONI: Record<'valutazione' | 'gravita' | 'statoGestione', { valore: string; etichetta: string }[]> = {
  valutazione: [
    { valore: 'SI', etichetta: 'Sì' },
    { valore: 'NO', etichetta: 'No' },
    { valore: 'NON_NOTO', etichetta: 'Non ancora noto' },
  ],
  gravita: [
    { valore: 'BASSA', etichetta: 'Bassa' },
    { valore: 'MEDIA', etichetta: 'Media' },
    { valore: 'ALTA', etichetta: 'Alta' },
    { valore: 'CRITICA', etichetta: 'Critica' },
  ],
  statoGestione: [
    { valore: 'IN_CORSO', etichetta: 'In corso' },
    { valore: 'CONCLUSA', etichetta: 'Conclusa' },
  ],
};
