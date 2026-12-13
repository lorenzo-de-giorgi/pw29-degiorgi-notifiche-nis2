import { Routes } from '@angular/router';
import { ElencoIncidenti } from './pages/elenco-incidenti/elenco-incidenti';
import { NuovoIncidente } from './pages/nuovo-incidente/nuovo-incidente';
import { DettaglioIncidente } from './pages/dettaglio-incidente/dettaglio-incidente';
import { CompilazioneAdempimento } from './pages/compilazione-adempimento/compilazione-adempimento';
import { TracciaIncidente } from './pages/traccia-incidente/traccia-incidente';
import { RegistroAudit } from './pages/registro-audit/registro-audit';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'incidenti' },
  { path: 'incidenti', component: ElencoIncidenti, title: 'Incidenti' },
  { path: 'incidenti/nuovo', component: NuovoIncidente, title: 'Nuovo incidente' },
  { path: 'incidenti/:id', component: DettaglioIncidente, title: 'Dettaglio incidente' },
  {
    path: 'incidenti/:id/documenti/:tipo',
    component: CompilazioneAdempimento,
    title: 'Compilazione adempimento',
  },
  { path: 'incidenti/:id/traccia', component: TracciaIncidente, title: 'Traccia degli invii' },
  { path: 'audit', component: RegistroAudit, title: 'Registro di audit' },
  { path: '**', redirectTo: 'incidenti' },
];
