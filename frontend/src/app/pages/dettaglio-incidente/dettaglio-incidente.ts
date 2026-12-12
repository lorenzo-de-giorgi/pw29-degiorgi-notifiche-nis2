import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { messaggioErrore } from '../../core/errori';
import { DettaglioIncidente as Dettaglio, TIPI_DOCUMENTO, TipoDocumento, VoceTassonomia } from '../../core/models';

interface GruppoVoci {
  predicato: VoceTassonomia;
  valori: VoceTassonomia[];
}

@Component({
  selector: 'app-dettaglio-incidente',
  imports: [DatePipe, FormsModule, RouterLink],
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

  protected readonly tipi = TIPI_DOCUMENTO;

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
  protected statoAdempimento(tipo: TipoDocumento): 'inviato' | 'bozza' | 'da fare' {
    const docs = this.dettaglio()?.documenti.filter((d) => d.tipo === tipo) ?? [];
    if (docs.some((d) => d.stato === 'INVIATO')) return 'inviato';
    return docs.length ? 'bozza' : 'da fare';
  }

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
