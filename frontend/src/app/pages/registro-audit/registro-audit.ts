import { NgIcon } from '@ng-icons/core';
import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { messaggioErrore } from '../../core/errori';
import { EventoAudit } from '../../core/models';

/** Registro di audit: tutte le azioni registrate dal backend, dalla più recente. */
@Component({
  selector: 'app-registro-audit',
  imports: [DatePipe, NgIcon],
  templateUrl: './registro-audit.html',
})
export class RegistroAudit implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly eventi = signal<EventoAudit[]>([]);
  protected readonly errore = signal<string | null>(null);
  protected readonly filtro = signal('');

  protected readonly filtrati = computed(() => {
    const f = this.filtro().trim().toLowerCase();
    const ordinati = [...this.eventi()].sort((a, b) => b.istante.localeCompare(a.istante));
    if (!f) return ordinati;
    return ordinati.filter((e) =>
      [e.azione, e.entita, e.utente, e.dettaglio ?? ''].some((v) => v.toLowerCase().includes(f)),
    );
  });

  ngOnInit(): void {
    this.api.audit().subscribe({
      next: (eventi) => this.eventi.set(eventi),
      error: (e) => this.errore.set(messaggioErrore(e)),
    });
  }
}
