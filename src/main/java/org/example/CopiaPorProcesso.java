package org.example;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public class CopiaPorProcesso implements EstrategiaDeCopia {

    private static final int TAMANHO_DO_BUFFER = 1024;

    @Override
    public String nome() {
        return "Processo";
    }

    @Override
    public void copiar(Path origem, Path destino) throws IOException {
        Process processo = iniciarProcesso(origem, destino);
        String saida = lerSaida(processo);
        int codigoDeSaida = esperarTermino(processo);
        if (codigoDeSaida != 0) {
            throw new IOException("O processo que copiava " + origem.getFileName()
                    + " terminou com código " + codigoDeSaida + ": " + saida.trim());
        }
    }

    private Process iniciarProcesso(Path origem, Path destino) throws IOException {
        ProcessBuilder construtor = new ProcessBuilder(SistemaOperacional.comandoDeCopia(origem, destino));
        construtor.redirectErrorStream(true);
        return construtor.start();
    }

    private String lerSaida(Process processo) throws IOException {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        try (InputStream entrada = processo.getInputStream()) {
            byte[] buffer = new byte[TAMANHO_DO_BUFFER];
            int lidos;
            while ((lidos = entrada.read(buffer)) != -1) {
                saida.write(buffer, 0, lidos);
            }
        }
        return saida.toString();
    }

    private int esperarTermino(Process processo) throws IOException {
        try {
            return processo.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("A espera pelo processo de cópia foi interrompida.", e);
        }
    }
}
