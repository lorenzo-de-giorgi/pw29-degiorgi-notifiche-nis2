import { NgIcon } from '@ng-icons/core';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { ContestoService } from '../../core/contesto.service';
import { messaggioErrore } from '../../core/errori';
import { Incidente } from '../../core/models';

/** Data e ora correnti nel formato del campo datetime-local (yyyy-MM-ddTHH:mm). */
function adesso(): string {
  const d = new Date();
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
}

@Component({
  selector: 'app-nuovo-incidente',
  imports: [ReactiveFormsModule, RouterLink, NgIcon],
  templateUrl: './nuovo-incidente.html',
})
export class NuovoIncidente implements OnInit {
  private readonly api = inject(ApiService);
  private readonly contestoService = inject(ContestoService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly servizi = computed(() => this.contestoService.contesto()?.servizi ?? []);
  protected readonly regole = computed(() => this.contestoService.contesto()?.regole ?? []);
  protected readonly creato = signal<Incidente | null>(null);
  protected readonly errore = signal<string | null>(null);
  protected readonly invio = signal(false);

  protected readonly form = this.fb.group({
    titolo: ['', Validators.required],
    descrizione: [''],
    servizioCodice: ['', Validators.required],
    momentoConoscenza: [adesso(), Validators.required],
    utentiImpattati: [0, [Validators.required, Validators.min(0)]],
    durataInterruzioneMinuti: [0, [Validators.required, Validators.min(0)]],
    datiPersonaliCoinvolti: [false],
    datiPagamentoCoinvolti: [false],
  });

  ngOnInit(): void {
    this.contestoService.carica();
  }

  protected crea(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.invio.set(true);
    this.errore.set(null);
    this.api.creaIncidente(this.form.getRawValue()).subscribe({
      next: (i) => {
        this.creato.set(i);
        this.invio.set(false);
      },
      error: (e) => {
        this.errore.set(messaggioErrore(e));
        this.invio.set(false);
      },
    });
  }

  protected nuovo(): void {
    this.creato.set(null);
    this.form.reset({ momentoConoscenza: adesso() });
  }

  protected nonValido(campo: string): boolean {
    const c = this.form.get(campo);
    return !!c && c.invalid && c.touched;
  }
}
