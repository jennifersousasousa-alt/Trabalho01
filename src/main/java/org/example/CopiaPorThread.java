package org.example;

import java.io.IOException;
import java.nio.file.Path;

public class CopiaPorThread implements EstrategiaDeCopia {

    @Override
    public String nome() {
        return "Thread";
    }

    @Override
    public void copiar(Path origem, Path destino) throws IOException {
        TarefaDeCopia tarefa = new TarefaDeCopia(origem, destino);
        Thread thread = new Thread(tarefa, "copia-" + origem.getFileName());
        thread.start();
        esperarTermino(thread);
        tarefa.lancarErroSeHouver();
    }

    private void esperarTermino(Thread thread) throws IOException {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("A espera pela thread de cópia foi interrompida.", e);
        }
    }
}
