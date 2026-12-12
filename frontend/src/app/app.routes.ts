import { Routes } from '@angular/router';
import { ElencoIncidenti } from './pages/elenco-incidenti/elenco-incidenti';
import { NuovoIncidente } from './pages/nuovo-incidente/nuovo-incidente';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'incidenti' },
  { path: 'incidenti', component: ElencoIncidenti, title: 'Incidenti' },
  { path: 'incidenti/nuovo', component: NuovoIncidente, title: 'Nuovo incidente' },
  { path: '**', redirectTo: 'incidenti' },
];
