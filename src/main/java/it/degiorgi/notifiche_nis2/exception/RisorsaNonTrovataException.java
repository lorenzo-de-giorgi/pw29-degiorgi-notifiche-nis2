package it.degiorgi.notifiche_nis2.exception;

/** 404: la risorsa richiesta non esiste. */
public class RisorsaNonTrovataException extends RuntimeException {
    public RisorsaNonTrovataException(String messaggio) { super(messaggio); }
}
