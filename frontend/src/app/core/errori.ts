import { HttpErrorResponse } from '@angular/common/http';

/** Errore restituito dal backend nel formato Problem Details (RFC 9457). */
export interface ProblemDetail {
  status: number;
  title?: string;
  detail?: string;
  campiMancanti?: string[];
  errori?: string[];
}

/** Trasforma un errore HTTP in un ProblemDetail leggibile dall'interfaccia. */
export function problema(e: unknown): ProblemDetail {
  if (e instanceof HttpErrorResponse) {
    if (e.error && typeof e.error === 'object') {
      return { status: e.status, ...(e.error as Partial<ProblemDetail>) } as ProblemDetail;
    }
    if (e.status === 0) {
      return { status: 0, detail: 'Il server non risponde: il backend è avviato?' };
    }
    return { status: e.status, detail: e.message };
  }
  return { status: 0, detail: String(e) };
}

/** Messaggio unico da mostrare all'utente, con l'elenco dei campi mancanti o non validi. */
export function messaggioErrore(e: unknown): string {
  const p = problema(e);
  const dettagli = p.campiMancanti ?? p.errori ?? [];
  return [p.detail ?? p.title ?? 'Errore', ...dettagli.map((d) => '• ' + d)].join('\n');
}
