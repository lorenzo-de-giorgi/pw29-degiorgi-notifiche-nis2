package it.degiorgi.notifiche_nis2.dto;

import it.degiorgi.notifiche_nis2.domain.Documento;
import it.degiorgi.notifiche_nis2.domain.Incidente;

import java.util.List;

/** Vista completa di un incidente per l'interfaccia web. */
public record DettaglioIncidente(
        Incidente incidente,
        List<Scadenza> scadenze,
        List<RiclassificazioneInfo> classificazioni,
        List<VistaDocumento> documenti) {

    /** Documento senza i campi testuali lunghi. */
    public record VistaDocumento(Long id, String tipo, String codiceVersione, String stato,
                                 java.time.LocalDateTime scadenza, java.time.LocalDateTime inviatoIl,
                                 String hashSha256) {
        public static VistaDocumento da(Documento d) {
            return new VistaDocumento(d.getId(), d.getTipo().name(), d.getCodiceVersione(), d.getStato().name(),
                    d.getScadenza(), d.getInviatoIl(), d.getHashSha256());
        }
    }
}
