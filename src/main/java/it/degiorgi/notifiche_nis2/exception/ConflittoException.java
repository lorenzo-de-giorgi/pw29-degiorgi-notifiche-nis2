package it.degiorgi.notifiche_nis2.exception;

/** 409: operazione non ammessa nello stato attuale (es. modifica di un documento già inviato). */
public class ConflittoException extends RuntimeException {
    public ConflittoException(String messaggio) { super(messaggio); }
}
