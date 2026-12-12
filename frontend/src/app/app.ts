import { Component, OnInit, computed, inject } from '@angular/core';
import { LowerCasePipe } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ContestoService } from './core/contesto.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, LowerCasePipe],
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly contestoService = inject(ContestoService);
  protected readonly organizzazione = computed(
    () => this.contestoService.contesto()?.organizzazioni[0] ?? null,
  );

  ngOnInit(): void {
    this.contestoService.carica();
  }
}
