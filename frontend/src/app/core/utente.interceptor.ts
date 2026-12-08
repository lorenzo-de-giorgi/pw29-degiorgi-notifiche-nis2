import { HttpInterceptorFn } from '@angular/common/http';

/** Utente con cui il prototipo firma le operazioni (non c'è login). */
export const UTENTE_CORRENTE = 'referente.csirt';

/** Aggiunge l'header X-Utente a ogni chiamata verso le API, per il registro delle operazioni. */
export const utenteInterceptor: HttpInterceptorFn = (req, next) =>
  next(req.url.startsWith('/api') ? req.clone({ setHeaders: { 'X-Utente': UTENTE_CORRENTE } }) : req);
