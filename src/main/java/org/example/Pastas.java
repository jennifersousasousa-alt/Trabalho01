package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Pastas {

    private Pastas() {
    }

    public static void recriar(Path pasta) throws IOException {
        apagar(pasta);
        Files.createDirectories(pasta);
    }

    public static void apagar(Path pasta) throws IOException {
        if (!Files.exists(pasta)) {
            return;
        }
        for (Path caminho : listarDoMaisProfundoParaORaiz(pasta)) {
            Files.delete(caminho);
        }
    }

    private static List<Path> listarDoMaisProfundoParaORaiz(Path pasta) throws IOException {
        try (Stream<Path> caminhos = Files.walk(pasta)) {
            return caminhos.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        }
    }
}
