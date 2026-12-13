import { NgIcon } from '@ng-icons/core';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, switchMap } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messaggioErrore, problema } from '../../core/errori';
import { DatiDocumento, DettaglioIncidente, TIPI_DOCUMENTO, TipoDocumento } from '../../core/models';
import { CAMPI, Campo, OPZIONI } from './campi';

@Component({
  selector: 'app-compilazione-adempimento',
  imports: [ReactiveFormsModule, RouterLink, NgIcon],
  templateUrl: './compilazione-adempimento.html',
})
export class CompilazioneAdempimento implements OnInit {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  /** Parametri della rotta /incidenti/:id/documenti/:tipo. */
  readonly id = input.required<string>();
  readonly tipo = input.required<TipoDocumento>();

  protected readonly campi = CAMPI;
  protected readonly form = new FormGroup<Record<string, FormControl<string | null>>>(
    Object.fromEntries(CAMPI.map((c) => [c.nome, new FormControl<string | null>(null)])),
  );

  protected readonly dettaglio = signal<DettaglioIncidente | null>(null);
  protected readonly obbligatori = signal<Set<string>>(new Set());
  protected readonly classificazione = signal<string | null>(null);
  protected readonly mancantiServer = signal<Set<string>>(new Set());
  protected readonly errore = signal<string | null>(null);
  protected readonly messaggio = signal<string | null>(null);
  protected readonly lavoro = signal(false);

  protected readonly info = computed(() => TIPI_DOCUMENTO.find((t) => t.tipo === this.tipo())!);

  /** Documento già inviato e non ripetibile: il modulo diventa di sola lettura. */
  protected readonly bloccato = computed(() => {
    const d = this.dettaglio();
    return (
      !!d &&
      !this.info().multiplo &&
      d.documenti.some((doc) => doc.tipo === this.tipo() && doc.stato === 'INVIATO')
    );
  });

  /** Adempimento precedente non ancora inviato (es. notifica senza pre-notifica). */
  protected readonly precedenteMancante = computed(() => {
    const d = this.dettaglio();
    const prec = this.info().precedente;
    if (!d || !prec) return null;
    const inviato = d.documenti.some((doc) => doc.tipo === prec && doc.stato === 'INVIATO');
    return inviato ? null : TIPI_DOCUMENTO.find((t) => t.tipo === prec)!.etichetta;
  });

  ngOnInit(): void {
    const id = +this.id();
    forkJoin({
      dettaglio: this.api.dettaglio(id),
      dati: this.api.precompilato(id, this.tipo()),
      matrice: this.api.campiObbligatori(),
    }).subscribe({
      next: ({ dettaglio, dati, matrice }) => {
        this.dettaglio.set(dettaglio);
        this.obbligatori.set(matrice[this.tipo()]);
        this.classificazione.set(dati.classificazioneCodice ?? null);
        this.form.patchValue(dati as Record<string, string | null>);
        // Validazione lato client allineata alla matrice; quella vera resta sul server.
        for (const c of CAMPI) {
          if (matrice[this.tipo()].has(c.nome)) this.form.controls[c.nome].addValidators(Validators.required);
        }
        this.form.updateValueAndValidity();
        for (const ctrl of Object.values(this.form.controls)) ctrl.updateValueAndValidity({ emitEvent: false });
        if (this.bloccato()) this.form.disable();
      },
      error: (e) => this.errore.set(messaggioErrore(e)),
    });
  }

  /** Valori ammessi per i campi a scelta (Sì/No, gravità, stato della gestione). */
  protected opzioniDi(c: Campo): { valore: string; etichetta: string }[] {
    return c.tipo === 'area' || c.tipo === 'testo' ? [] : OPZIONI[c.tipo];
  }

  protected obbligatorio(c: Campo): boolean {
    return this.obbligatori().has(c.nome);
  }

  protected evidenziato(c: Campo): boolean {
    const ctrl = this.form.controls[c.nome];
    return this.mancantiServer().has(c.nome) || (ctrl.invalid && ctrl.touched);
  }

  /** Solo i campi compilati: il backend unisce i dati senza cancellare quelli già salvati. */
  private dati(): DatiDocumento {
    const valori = Object.entries(this.form.getRawValue()).filter(([, v]) => v !== null && v !== '');
    return Object.fromEntries(valori) as DatiDocumento;
  }

  protected salvaBozza(): void {
    this.esegui(this.api.salvaBozza(+this.id(), this.tipo(), this.dati()), 'Bozza salvata.');
  }

  protected invia(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      const mancanti = CAMPI.filter((c) => this.form.controls[c.nome].invalid).map((c) => c.nome);
      this.errore.set(this.elencoMancanti(mancanti));
      this.mostraErrore();
      return;
    }
    const id = +this.id();
    this.esegui(
      this.api.salvaBozza(id, this.tipo(), this.dati()).pipe(switchMap(() => this.api.invia(id, this.tipo()))),
      null,
      true,
    );
  }

  private esegui(richiesta: ReturnType<ApiService['salvaBozza']>, ok: string | null, torna = false): void {
    this.lavoro.set(true);
    this.errore.set(null);
    this.messaggio.set(null);
    this.mancantiServer.set(new Set());
    richiesta.subscribe({
      next: (doc) => {
        this.lavoro.set(false);
        if (torna) {
          this.router.navigate(['/incidenti', this.id()], {
            state: { messaggio: `${this.info().etichetta} inviata: ${doc.codiceVersione}` },
          });
        } else {
          this.messaggio.set(ok);
        }
      },
      error: (e) => {
        this.lavoro.set(false);
        const mancanti = problema(e).campiMancanti ?? [];
        this.mancantiServer.set(new Set(mancanti));
        this.errore.set(mancanti.length ? this.elencoMancanti(mancanti) : messaggioErrore(e));
        this.mostraErrore();
      },
    });
  }

  /** Messaggio con le etichette leggibili dei campi mancanti, al posto dei nomi tecnici. */
  private elencoMancanti(nomi: string[]): string {
    const etichette = nomi.map((n) =>
      n === 'classificazioneCodice' ? 'Classificazione TC-ACN' : (CAMPI.find((c) => c.nome === n)?.etichetta ?? n),
    );
    return ['Compila i campi obbligatori prima dell’invio:', ...etichette.map((e) => '• ' + e)].join('\n');
  }

  /** Riporta in vista il messaggio di errore, che sta in cima al modulo. */
  private mostraErrore(): void {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
