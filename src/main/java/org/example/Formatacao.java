package org.example;

import java.util.Locale;

public final class Formatacao {

    private static final Locale PORTUGUES_DO_BRASIL = Locale.forLanguageTag("pt-BR");
    private static final double BYTES_POR_MEGABYTE = 1024.0 * 1024.0;

    private Formatacao() {
    }

    public static String decimal(double valor) {
        return String.format(PORTUGUES_DO_BRASIL, "%.3f", valor);
    }

    public static String razao(double valor) {
        return String.format(PORTUGUES_DO_BRASIL, "%.2f", valor);
    }

    public static String megabytes(long bytes) {
        return String.format(PORTUGUES_DO_BRASIL, "%.2f MB", bytes / BYTES_POR_MEGABYTE);
    }
}
