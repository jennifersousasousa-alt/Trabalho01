package org.example;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GeradorDeArquivos {

    private static final int TAMANHO_DO_BLOCO = 64 * 1024;
    private static final String EXTENSAO = ".bin";

    private final Configuracao configuracao;

    public GeradorDeArquivos(Configuracao configuracao) {
        this.configuracao = configuracao;
    }

    public List<Path> gerar() throws IOException {
        Pastas.recriar(configuracao.getPastaDeOrigem());
        Random aleatorio = new Random(configuracao.getSemente());
        List<Path> arquivos = new ArrayList<>();
        for (int numero = 1; numero <= configuracao.getQuantidadeDeArquivos(); numero++) {
            Path arquivo = configuracao.getPastaDeOrigem().resolve(nomeDoArquivo(numero));
            escreverConteudoAleatorio(arquivo, sortearTamanho(aleatorio), aleatorio);
            arquivos.add(arquivo);
        }
        return arquivos;
    }

    public List<Path> listarArquivosGerados() throws IOException {
        Path pasta = configuracao.getPastaDeOrigem();
        if (!Files.isDirectory(pasta)) {
            return new ArrayList<>();
        }
        try (Stream<Path> caminhos = Files.list(pasta)) {
            return caminhos.filter(this::ehArquivoGerado).sorted().collect(Collectors.toList());
        }
    }

    public boolean arquivosJaExistem() throws IOException {
        return listarArquivosGerados().size() == configuracao.getQuantidadeDeArquivos();
    }

    private boolean ehArquivoGerado(Path caminho) {
        return Files.isRegularFile(caminho) && caminho.getFileName().toString().endsWith(EXTENSAO);
    }

    private String nomeDoArquivo(int numero) {
        return String.format("arquivo%02d%s", numero, EXTENSAO);
    }

    private long sortearTamanho(Random aleatorio) {
        long minimo = configuracao.getTamanhoMinimoEmBytes();
        long intervalo = configuracao.getTamanhoMaximoEmBytes() - minimo + 1;
        return minimo + (long) (aleatorio.nextDouble() * intervalo);
    }

    private void escreverConteudoAleatorio(Path arquivo, long tamanho, Random aleatorio) throws IOException {
        byte[] bloco = new byte[TAMANHO_DO_BLOCO];
        try (OutputStream saida = Files.newOutputStream(arquivo)) {
            long restante = tamanho;
            while (restante > 0) {
                int tamanhoDoTrecho = (int) Math.min(bloco.length, restante);
                aleatorio.nextBytes(bloco);
                saida.write(bloco, 0, tamanhoDoTrecho);
                restante -= tamanhoDoTrecho;
            }
        }
    }
}
