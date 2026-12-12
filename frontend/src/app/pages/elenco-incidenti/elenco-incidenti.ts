import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { messaggioErrore } from '../../core/errori';
import { Incidente } from '../../core/models';

@Component({
  selector: 'app-elenco-incidenti',
  imports: [DatePipe, RouterLink],
  templateUrl: './elenco-incidenti.html',
})
export class ElencoIncidenti implements OnInit {
  private readonly api = inject(ApiService);
  protected readonly incidenti = signal<Incidente[]>([]);
  protected readonly caricamento = signal(true);
  protected readonly errore = signal<string | null>(null);

  ngOnInit(): void {
    this.api.incidenti().subscribe({
      next: (lista) => {
        this.incidenti.set(lista);
        this.caricamento.set(false);
      },
      error: (e) => {
        this.errore.set(messaggioErrore(e));
        this.caricamento.set(false);
      },
    });
  }
}
