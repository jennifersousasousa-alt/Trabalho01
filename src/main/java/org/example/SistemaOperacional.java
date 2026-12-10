package org.example;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class SistemaOperacional {

    private static final String NOME = System.getProperty("os.name");

    private SistemaOperacional() {
    }

    public static boolean ehWindows() {
        return NOME.toLowerCase(Locale.ROOT).startsWith("windows");
    }

    public static List<String> comandoDeCopia(Path origem, Path destino) {
        if (ehWindows()) {
            return Arrays.asList("cmd", "/c", "copy", "/Y", origem.toString(), destino.toString());
        }
        return Arrays.asList("cp", origem.toString(), destino.toString());
    }

    public static String descricao() {
        return NOME + " " + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")";
    }

    public static String descricaoDoJava() {
        return "Java " + System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")";
    }

    public static int quantidadeDeProcessadores() {
        return Runtime.getRuntime().availableProcessors();
    }
}
