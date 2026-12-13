import { NgIcon } from '@ng-icons/core';
import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { messaggioErrore } from '../../core/errori';
import { DettaglioIncidente, RigaTraccia, TIPI_DOCUMENTO, TipoDocumento } from '../../core/models';

/** Traccia degli invii: per ogni documento la classificazione vigente al momento dell'invio. */
@Component({
  selector: 'app-traccia-incidente',
  imports: [DatePipe, RouterLink, NgIcon],
  templateUrl: './traccia-incidente.html',
})
export class TracciaIncidente implements OnInit {
  private readonly api = inject(ApiService);

  readonly id = input.required<string>();

  protected readonly incidente = signal<DettaglioIncidente | null>(null);
  protected readonly righe = signal<RigaTraccia[]>([]);
  protected readonly errore = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.id());
    forkJoin({ dettaglio: this.api.dettaglio(id), traccia: this.api.traccia(id) }).subscribe({
      next: ({ dettaglio, traccia }) => {
        this.incidente.set(dettaglio);
        this.righe.set(traccia);
      },
      error: (e) => this.errore.set(messaggioErrore(e)),
    });
  }

  protected etichetta(tipo: TipoDocumento): string {
    return TIPI_DOCUMENTO.find((t) => t.tipo === tipo)?.etichetta ?? tipo;
  }

  protected urlMarkdown(): string {
    return this.api.urlTracciaMarkdown(Number(this.id()));
  }

  protected urlPdf(docId: number): string {
    return this.api.urlPdf(docId);
  }

  protected urlJson(docId: number): string {
    return this.api.urlJson(docId);
  }
}
