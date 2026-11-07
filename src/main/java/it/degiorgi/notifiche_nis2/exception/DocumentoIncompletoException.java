package it.degiorgi.notifiche_nis2.exception;

import java.util.List;

/** 400: il documento non può essere inviato perché mancano campi obbligatori per l'adempimento. */
public class DocumentoIncompletoException extends RuntimeException {

    private final List<String> campiMancanti;

    public DocumentoIncompletoException(String tipo, List<String> campiMancanti) {
        super("Documento " + tipo + " incompleto: mancano " + campiMancanti);
        this.campiMancanti = List.copyOf(campiMancanti);
    }

    public List<String> getCampiMancanti() { return campiMancanti; }
}
