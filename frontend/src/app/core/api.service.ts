import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import {
  CampiObbligatori,
  Contesto,
  DatiDocumento,
  DettaglioIncidente,
  EsitoClassificazione,
  EsitoValutazione,
  EventoAudit,
  Incidente,
  NuovoIncidente,
  RigaTraccia,
  TipoDocumento,
  VistaDocumento,
  VoceTassonomia,
} from './models';

/** Unico punto di accesso alle API REST del backend Spring Boot. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // ---- contesto e audit
  contesto(): Observable<Contesto> {
    return this.http.get<Contesto>('/api/contesto');
  }

  audit(): Observable<EventoAudit[]> {
    return this.http.get<EventoAudit[]>('/api/audit');
  }

  // ---- incidenti
  incidenti(): Observable<Incidente[]> {
    return this.http.get<Incidente[]>('/api/incidenti');
  }

  dettaglio(id: number): Observable<DettaglioIncidente> {
    return this.http.get<DettaglioIncidente>(`/api/incidenti/${id}`);
  }

  creaIncidente(dati: NuovoIncidente): Observable<Incidente> {
    return this.http.post<Incidente>('/api/incidenti', dati);
  }

  aggiornaIncidente(id: number, dati: NuovoIncidente): Observable<Incidente> {
    return this.http.put<Incidente>(`/api/incidenti/${id}`, dati);
  }

  rivaluta(id: number): Observable<EsitoValutazione> {
    return this.http.post<EsitoValutazione>(`/api/incidenti/${id}/valutazione`, {});
  }

  // ---- classificazione e traccia
  classifica(id: number, codiceVoce: string, motivazione?: string): Observable<EsitoClassificazione> {
    return this.http.post<EsitoClassificazione>(`/api/incidenti/${id}/classificazioni`, {
      codiceVoce,
      motivazione: motivazione || null,
    });
  }

  traccia(id: number): Observable<RigaTraccia[]> {
    return this.http.get<RigaTraccia[]>(`/api/incidenti/${id}/traccia`);
  }

  // ---- documenti
  precompilato(id: number, tipo: TipoDocumento): Observable<DatiDocumento> {
    return this.http.get<DatiDocumento>(`/api/incidenti/${id}/documenti/${tipo}/precompilato`);
  }

  salvaBozza(id: number, tipo: TipoDocumento, dati: DatiDocumento): Observable<VistaDocumento> {
    return this.http.put<VistaDocumento>(`/api/incidenti/${id}/documenti/${tipo}`, dati);
  }

  invia(id: number, tipo: TipoDocumento): Observable<VistaDocumento> {
    return this.http.post<VistaDocumento>(`/api/incidenti/${id}/documenti/${tipo}/invio`, {});
  }

  urlPdf(docId: number): string {
    return `/api/documenti/${docId}/pdf`;
  }

  urlJson(docId: number): string {
    return `/api/documenti/${docId}/json`;
  }

  urlTracciaMarkdown(id: number): string {
    return `/api/incidenti/${id}/traccia.md`;
  }

  // ---- tassonomia e matrice
  tassonomia(): Observable<VoceTassonomia[]> {
    return this.http.get<VoceTassonomia[]>('/api/tassonomia/vigente');
  }

  /** Legge la matrice Markdown generata dal backend e ricava i campi obbligatori per adempimento. */
  campiObbligatori(): Observable<CampiObbligatori> {
    return this.http.get('/api/matrice', { responseType: 'text' }).pipe(map(leggiMatrice));
  }
}

function leggiMatrice(md: string): CampiObbligatori {
  const righe = md.split('\n').filter((r) => r.startsWith('|'));
  const intestazione = righe[0].split('|').map((c) => c.trim());
  const ris = {} as CampiObbligatori;
  intestazione.slice(2).forEach((tipo) => tipo && (ris[tipo as TipoDocumento] = new Set()));
  for (const riga of righe.slice(2)) {
    const celle = riga.split('|').map((c) => c.trim());
    intestazione.forEach((tipo, k) => {
      if (k > 1 && tipo && celle[k] === 'X') ris[tipo as TipoDocumento].add(celle[1]);
    });
  }
  return ris;
}
