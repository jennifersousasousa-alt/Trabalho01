package org.example;

import java.io.IOException;
import java.nio.file.Path;

public interface EstrategiaDeCopia {

    String nome();

    void copiar(Path origem, Path destino) throws IOException;
}
