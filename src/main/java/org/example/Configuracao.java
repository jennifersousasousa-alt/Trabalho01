package org.example;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Configuracao {

    private static final long BYTES_POR_MEGABYTE = 1024L * 1024L;

    private final Path pastaDeOrigem = Paths.get("arquivos", "origem");
    private final Path pastaDestinoDoProcesso = Paths.get("arquivos", "destino-processo");
    private final Path pastaDestinoDaThread = Paths.get("arquivos", "destino-thread");
    private final Path arquivoDeResultados = Paths.get("resultados.csv");

    private int quantidadeDeArquivos = 10;
    private int tamanhoMinimoEmMegabytes = 1;
    private int tamanhoMaximoEmMegabytes = 10;
    private int numeroDeRodadas = 10;
    private long semente = 2026L;

    public int getQuantidadeDeArquivos() {
        return quantidadeDeArquivos;
    }

    public void setQuantidadeDeArquivos(int quantidadeDeArquivos) {
        exigirPositivo(quantidadeDeArquivos, "A quantidade de arquivos");
        this.quantidadeDeArquivos = quantidadeDeArquivos;
    }

    public int getTamanhoMinimoEmMegabytes() {
        return tamanhoMinimoEmMegabytes;
    }

    public int getTamanhoMaximoEmMegabytes() {
        return tamanhoMaximoEmMegabytes;
    }

    public void setTamanhosEmMegabytes(int minimo, int maximo) {
        exigirPositivo(minimo, "O tamanho mínimo");
        if (maximo < minimo) {
            throw new IllegalArgumentException("O tamanho máximo não pode ser menor que o mínimo.");
        }
        this.tamanhoMinimoEmMegabytes = minimo;
        this.tamanhoMaximoEmMegabytes = maximo;
    }

    public long getTamanhoMinimoEmBytes() {
        return tamanhoMinimoEmMegabytes * BYTES_POR_MEGABYTE;
    }

    public long getTamanhoMaximoEmBytes() {
        return tamanhoMaximoEmMegabytes * BYTES_POR_MEGABYTE;
    }

    public int getNumeroDeRodadas() {
        return numeroDeRodadas;
    }

    public void setNumeroDeRodadas(int numeroDeRodadas) {
        exigirPositivo(numeroDeRodadas, "O número de rodadas");
        this.numeroDeRodadas = numeroDeRodadas;
    }

    public long getSemente() {
        return semente;
    }

    public void setSemente(long semente) {
        this.semente = semente;
    }

    public Path getPastaDeOrigem() {
        return pastaDeOrigem;
    }

    public Path getPastaDestinoDoProcesso() {
        return pastaDestinoDoProcesso;
    }

    public Path getPastaDestinoDaThread() {
        return pastaDestinoDaThread;
    }

    public Path getArquivoDeResultados() {
        return arquivoDeResultados;
    }

    private void exigirPositivo(long valor, String descricao) {
        if (valor < 1) {
            throw new IllegalArgumentException(descricao + " deve ser maior que zero.");
        }
    }
}
