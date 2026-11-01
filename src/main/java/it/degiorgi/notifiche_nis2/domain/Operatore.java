package it.degiorgi.notifiche_nis2.domain;

import java.math.BigDecimal;

/** Operatore di confronto di una regola di significatività. */
public enum Operatore {
    GT, GTE, EQ;

    public boolean applica(BigDecimal valore, BigDecimal soglia) {
        int c = valore.compareTo(soglia);
        return switch (this) {
            case GT -> c > 0;
            case GTE -> c >= 0;
            case EQ -> c == 0;
        };
    }

    public String simbolo() {
        return switch (this) {
            case GT -> ">";
            case GTE -> ">=";
            case EQ -> "=";
        };
    }
}
