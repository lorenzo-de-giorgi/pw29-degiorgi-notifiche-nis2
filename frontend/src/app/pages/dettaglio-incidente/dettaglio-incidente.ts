import { NgIcon } from '@ng-icons/core';
import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { messaggioErrore } from '../../core/errori';
import { DettaglioIncidente as Dettaglio, TIPI_DOCUMENTO, TipoDocumento, VoceTassonomia } from '../../core/models';

interface Fermata {
  tipo: TipoDocumento;
  nome: string;
  lettera: string;
  stato: 'inviato' | 'in ritardo' | 'bozza' | 'da fare' | 'scaduto';
  termine: string | null;
  /** Adempimento dovuto solo in certi casi (relazione intermedia e sui progressi). */
  facoltativo: boolean;
  /** Tempo rimanente, solo per gli adempimenti non ancora inviati con un termine futuro. */
  mancano: string | null;
  /** Meno di 24 ore alla scadenza (ambra) o meno di 6 (rosso). */
  vicina: boolean;
  urgente: boolean;
}

const NOMI_BREVI: Record<TipoDocumento, string> = {
  PRE_NOTIFICA: 'Pre-notifica',
  NOTIFICA: 'Notifica',
  RELAZIONE_INTERMEDIA: 'Relazione intermedia',
  RELAZIONE_PROGRESSI: 'Relazione sui progressi',
  RELAZIONE_FINALE: 'Relazione finale',
};

/** Quando va inviato l'adempimento, se il backend non fornisce una data precisa. */
const QUANDO: Record<TipoDocumento, string> = {
  PRE_NOTIFICA: 'entro 24 ore',
  NOTIFICA: 'entro 72 ore',
  RELAZIONE_INTERMEDIA: 'su richiesta del CSIRT',
  RELAZIONE_PROGRESSI: 'se ancora in corso',
  RELAZIONE_FINALE: 'entro un mese dalla notifica',
};

interface GruppoVoci {
  predicato: VoceTassonomia;
  valori: VoceTassonomia[];
}

@Component({
  selector: 'app-dettaglio-incidente',
  imports: [DatePipe, FormsModule, RouterLink, NgIcon],
  templateUrl: './dettaglio-incidente.html',
})
export class DettaglioIncidente implements OnInit {
  private readonly api = inject(ApiService);

  /** Id dell'incidente, letto dalla rotta /incidenti/:id. */
  readonly id = input.required<string>();

  protected readonly dettaglio = signal<Dettaglio | null>(null);
  protected readonly errore = signal<string | null>(null);
  protected readonly messaggio = signal<string | null>(null);

  // ---- classificazione
  protected readonly voci = signal<VoceTassonomia[]>([]);
  protected readonly filtro = signal('');
  protected codiceScelto = '';
  protected motivazione = '';

  protected readonly classificazioneCorrente = computed(() => this.dettaglio()?.classificazioni.at(-1) ?? null);

  /** Voci della tassonomia raggruppate per predicato e filtrate dal testo di ricerca. */
  protected readonly gruppi = computed<GruppoVoci[]>(() => {
    const f = this.filtro().trim().toLowerCase();
    const tutte = this.voci();
    return tutte
      .filter((v) => v.livello === 'CATEGORIA')
      .map((p) => ({
        predicato: p,
        valori: tutte.filter(
          (v) =>
            v.codicePadre === p.codice &&
            (!f || v.codice.toLowerCase().includes(f) || v.descrizione.toLowerCase().includes(f)),
        ),
      }))
      .filter((g) => g.valori.length > 0);
  });

  protected readonly quando = QUANDO;

  /** Le cinque "fermate" del percorso di notifica, con stato e termine di ciascun adempimento. */
  protected readonly fermate = computed<Fermata[]>(() => {
    const d = this.dettaglio();
    if (!d) return [];
    return TIPI_DOCUMENTO.map((t) => {
      const scadenza = d.scadenze.find((s) => s.tipo === t.tipo);
      const docs = d.documenti.filter((doc) => doc.tipo === t.tipo);
      const inviato = docs.some((doc) => doc.stato === 'INVIATO');
      let stato: Fermata['stato'] = inviato ? 'inviato' : docs.length ? 'bozza' : 'da fare';
      if (inviato && scadenza?.inRitardo) stato = 'in ritardo';
      else if (!inviato && scadenza?.inRitardo) stato = 'scaduto';
      const termine = scadenza?.termine ?? null;
      const ore = termine && !inviato ? (new Date(termine).getTime() - Date.now()) / 3_600_000 : null;
      const mancano = ore !== null && ore > 0 ? (ore < 1 ? 'manca meno di un’ora' : ore < 2 ? 'manca 1 ora' : `mancano ${Math.floor(ore)} ore`) : null;
      return {
        tipo: t.tipo,
        nome: NOMI_BREVI[t.tipo],
        lettera: t.lettera,
        stato,
        termine,
        facoltativo: t.multiplo,
        mancano,
        vicina: ore !== null && ore > 0 && ore <= 24,
        urgente: ore !== null && ore > 0 && ore <= 6,
      };
    });
  });

  ngOnInit(): void {
    // Messaggio passato dalla pagina di compilazione dopo un invio riuscito.
    const msg = history.state?.messaggio;
    if (typeof msg === 'string') this.messaggio.set(msg);
    this.carica();
    this.api.tassonomia().subscribe((v) => this.voci.set(v));
  }

  protected carica(): void {
    this.api.dettaglio(+this.id()).subscribe({
      next: (d) => this.dettaglio.set(d),
      error: (e) => this.errore.set(messaggioErrore(e)),
    });
  }

  protected classifica(): void {
    this.errore.set(null);
    this.messaggio.set(null);
    this.api.classifica(+this.id(), this.codiceScelto, this.motivazione).subscribe({
      next: (esito) => {
        this.messaggio.set(
          `Classificazione v${esito.versione}: ${esito.codice}` +
            (esito.tardiva ? ' — riclassificazione tardiva (dopo l’invio della notifica)' : ''),
        );
        this.codiceScelto = '';
        this.motivazione = '';
        this.carica();
      },
      error: (e) => this.errore.set(messaggioErrore(e)),
    });
  }

  /** Stato di un adempimento per i pulsanti della compilazione guidata. */
  protected etichetta(tipo: TipoDocumento): string {
    return TIPI_DOCUMENTO.find((t) => t.tipo === tipo)?.etichetta ?? tipo;
  }

  protected urlPdf(docId: number): string {
    return this.api.urlPdf(docId);
  }

  protected urlJson(docId: number): string {
    return this.api.urlJson(docId);
  }
}
