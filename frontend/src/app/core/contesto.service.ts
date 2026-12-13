import { Injectable, inject, signal } from '@angular/core';
import { ApiService } from './api.service';
import { Contesto } from './models';

/** Contesto organizzativo caricato una sola volta e condiviso tra le pagine. */
@Injectable({ providedIn: 'root' })
export class ContestoService {
  private readonly api = inject(ApiService);
  readonly contesto = signal<Contesto | null>(null);

  carica(): void {
    if (!this.contesto()) {
      this.api.contesto().subscribe((c) => this.contesto.set(c));
    }
  }
}
