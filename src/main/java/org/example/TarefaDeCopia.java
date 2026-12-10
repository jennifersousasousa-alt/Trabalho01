package org.example;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;

public class TarefaDeCopia implements Runnable {

    private static final int TAMANHO_DO_BUFFER = 64 * 1024;

    private final Path origem;
    private final Path destino;
    private Exception erro;

    public TarefaDeCopia(Path origem, Path destino) {
        this.origem = origem;
        this.destino = destino;
    }

    @Override
    public void run() {
        try {
            copiarConteudo();
        } catch (IOException | RuntimeException e) {
            erro = e;
        }
    }

    public void lancarErroSeHouver() throws IOException {
        if (erro != null) {
            throw new IOException("A thread que copiava " + origem.getFileName()
                    + " falhou: " + erro.getMessage(), erro);
        }
    }

    private void copiarConteudo() throws IOException {
        try (InputStream entrada = new FileInputStream(origem.toFile());
             OutputStream saida = new FileOutputStream(destino.toFile())) {
            byte[] buffer = new byte[TAMANHO_DO_BUFFER];
            int lidos;
            while ((lidos = entrada.read(buffer)) != -1) {
                saida.write(buffer, 0, lidos);
            }
        }
    }
}
