package org.example;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Experimento {

    private static final int RODADA_DE_AQUECIMENTO = 0;

    private final Configuracao configuracao;
    private final List<Path> arquivosDeOrigem;
    private final EstrategiaDeCopia copiaPorProcesso = new CopiaPorProcesso();
    private final EstrategiaDeCopia copiaPorThread = new CopiaPorThread();
    private final Map<EstrategiaDeCopia, Path> pastasDeDestino = new HashMap<>();
    private VerificadorDeCopia verificador;

    public Experimento(Configuracao configuracao, List<Path> arquivosDeOrigem) {
        this.configuracao = configuracao;
        this.arquivosDeOrigem = arquivosDeOrigem;
        pastasDeDestino.put(copiaPorProcesso, configuracao.getPastaDestinoDoProcesso());
        pastasDeDestino.put(copiaPorThread, configuracao.getPastaDestinoDaThread());
    }

    public List<String> nomesDasVersoes() {
        return Arrays.asList(copiaPorProcesso.nome(), copiaPorThread.nome());
    }

    public List<ResultadoDaRodada> executar() throws IOException {
        System.out.println("Calculando o SHA-256 dos arquivos originais...");
        verificador = new VerificadorDeCopia(arquivosDeOrigem);
        executarAquecimento();
        return executarRodadasMedidas();
    }

    private void executarAquecimento() throws IOException {
        System.out.println("Executando a rodada de aquecimento (não entra na média)...");
        executarRodada(RODADA_DE_AQUECIMENTO);
    }

    private List<ResultadoDaRodada> executarRodadasMedidas() throws IOException {
        List<ResultadoDaRodada> resultados = new ArrayList<>();
        for (int rodada = 1; rodada <= configuracao.getNumeroDeRodadas(); rodada++) {
            List<ResultadoDaRodada> resultadosDaRodada = executarRodada(rodada);
            imprimirProgresso(resultadosDaRodada);
            resultados.addAll(resultadosDaRodada);
        }
        return resultados;
    }

    private List<ResultadoDaRodada> executarRodada(int numeroDaRodada) throws IOException {
        List<ResultadoDaRodada> resultados = new ArrayList<>();
        List<EstrategiaDeCopia> ordem = ordemDaRodada(numeroDaRodada);
        for (int posicao = 0; posicao < ordem.size(); posicao++) {
            resultados.add(executarVersao(numeroDaRodada, ordem.get(posicao), posicao + 1));
        }
        return resultados;
    }

    private List<EstrategiaDeCopia> ordemDaRodada(int numeroDaRodada) {
        if (numeroDaRodada % 2 == 1) {
            return Arrays.asList(copiaPorProcesso, copiaPorThread);
        }
        return Arrays.asList(copiaPorThread, copiaPorProcesso);
    }

    private ResultadoDaRodada executarVersao(int numeroDaRodada, EstrategiaDeCopia versao, int ordemDeExecucao)
            throws IOException {
        Path pastaDeDestino = pastasDeDestino.get(versao);
        Pastas.recriar(pastaDeDestino);
        long tempo = medirCopiaDosArquivos(versao, pastaDeDestino);
        verificarCopias(numeroDaRodada, versao, pastaDeDestino);
        return new ResultadoDaRodada(numeroDaRodada, versao.nome(), ordemDeExecucao, tempo);
    }

    private long medirCopiaDosArquivos(EstrategiaDeCopia versao, Path pastaDeDestino) throws IOException {
        long inicio = System.nanoTime();
        for (Path origem : arquivosDeOrigem) {
            versao.copiar(origem, pastaDeDestino.resolve(origem.getFileName()));
        }
        return System.nanoTime() - inicio;
    }

    private void verificarCopias(int numeroDaRodada, EstrategiaDeCopia versao, Path pastaDeDestino)
            throws IOException {
        try {
            verificador.verificar(pastaDeDestino);
        } catch (CopiaInvalidaException e) {
            throw new CopiaInvalidaException("Rodada " + numeroDaRodada + " falhou na versão "
                    + versao.nome() + ": " + e.getMessage());
        }
    }

    private void imprimirProgresso(List<ResultadoDaRodada> resultadosDaRodada) {
        StringBuilder linha = new StringBuilder();
        linha.append(String.format("Rodada %2d concluída e verificada:", resultadosDaRodada.get(0).getNumeroDaRodada()));
        for (ResultadoDaRodada resultado : resultadosDaRodada) {
            linha.append(String.format("  %s = %s ms", resultado.getNomeDaVersao(),
                    Formatacao.decimal(resultado.getTempoEmMilissegundos())));
        }
        System.out.println(linha);
    }
}
