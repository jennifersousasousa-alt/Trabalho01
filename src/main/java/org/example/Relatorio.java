package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Relatorio {

    private static final String MARCA_DE_ORDEM_DE_BYTES = "﻿";
    private static final String SEPARADOR_CSV = ";";
    private static final int LARGURA_DA_PRIMEIRA_COLUNA = 22;
    private static final int LARGURA_DAS_DEMAIS_COLUNAS = 16;

    private final Configuracao configuracao;
    private final List<String> versoes;
    private final List<ResultadoDaRodada> resultados;
    private final long tamanhoTotalEmBytes;

    public Relatorio(Configuracao configuracao, List<String> versoes, List<ResultadoDaRodada> resultados,
                     long tamanhoTotalEmBytes) {
        this.configuracao = configuracao;
        this.versoes = versoes;
        this.resultados = resultados;
        this.tamanhoTotalEmBytes = tamanhoTotalEmBytes;
    }

    public void imprimir() {
        imprimirTitulo("RESULTADOS DO EXPERIMENTO");
        imprimirAmbiente();
        imprimirTitulo("TEMPO DE CADA RODADA (ms)");
        imprimirTabela(linhasDasRodadas());
        imprimirTitulo("ESTATÍSTICAS (ms)");
        imprimirTabela(linhasDasEstatisticas());
        imprimirTitulo("COMPARAÇÃO");
        System.out.println(textoDaComparacao());
    }

    public void salvarCsv(Path arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        adicionarEmCsv(linhas, linhasDasRodadas());
        linhas.add("");
        adicionarEmCsv(linhas, linhasDasEstatisticas());
        linhas.add("");
        linhas.add(juntarEmCsv(Arrays.asList("Versão mais rápida", versaoMaisRapida())));
        linhas.add(juntarEmCsv(Arrays.asList("Razão entre as médias (mais lenta / mais rápida)",
                Formatacao.decimal(razaoEntreAsMedias()))));
        linhas.set(0, MARCA_DE_ORDEM_DE_BYTES + linhas.get(0));
        Files.write(arquivo, linhas, StandardCharsets.UTF_8);
    }

    private void imprimirAmbiente() {
        System.out.println("Sistema operacional : " + SistemaOperacional.descricao());
        System.out.println("Java                : " + SistemaOperacional.descricaoDoJava());
        System.out.println("Processadores       : " + SistemaOperacional.quantidadeDeProcessadores());
        System.out.println("Arquivos copiados   : " + configuracao.getQuantidadeDeArquivos()
                + " (total de " + Formatacao.megabytes(tamanhoTotalEmBytes) + ")");
        System.out.println("Rodadas medidas     : " + configuracao.getNumeroDeRodadas()
                + " (mais 1 rodada de aquecimento)");
    }

    private List<List<String>> linhasDasRodadas() {
        List<List<String>> linhas = new ArrayList<>();
        linhas.add(cabecalho("Rodada", "Executou primeiro"));
        for (int rodada = 1; rodada <= configuracao.getNumeroDeRodadas(); rodada++) {
            linhas.add(linhaDaRodada(rodada));
        }
        return linhas;
    }

    private List<String> linhaDaRodada(int rodada) {
        List<String> linha = new ArrayList<>();
        linha.add(String.valueOf(rodada));
        linha.add(versaoExecutadaPrimeiro(rodada));
        for (String versao : versoes) {
            linha.add(Formatacao.decimal(resultadoDe(rodada, versao).getTempoEmMilissegundos()));
        }
        return linha;
    }

    private List<List<String>> linhasDasEstatisticas() {
        List<List<String>> linhas = new ArrayList<>();
        linhas.add(cabecalho("Estatística"));
        linhas.add(linhaDeEstatistica("Média", Estatisticas::media));
        linhas.add(linhaDeEstatistica("Desvio padrão", Estatisticas::desvioPadrao));
        linhas.add(linhaDeEstatistica("Menor tempo", Estatisticas::menor));
        linhas.add(linhaDeEstatistica("Maior tempo", Estatisticas::maior));
        linhas.add(linhaDeEstatistica("Média por arquivo", Estatisticas::mediaPorArquivo));
        return linhas;
    }

    private List<String> linhaDeEstatistica(String nome, MedidaEstatistica medida) {
        List<String> linha = new ArrayList<>();
        linha.add(nome);
        for (String versao : versoes) {
            linha.add(Formatacao.decimal(medida.calcular(estatisticasDa(versao))));
        }
        return linha;
    }

    private List<String> cabecalho(String... colunasIniciais) {
        List<String> linha = new ArrayList<>(Arrays.asList(colunasIniciais));
        for (String versao : versoes) {
            linha.add(versao + " (ms)");
        }
        return linha;
    }

    private String textoDaComparacao() {
        String rapida = versaoMaisRapida();
        String lenta = versaoMaisLenta();
        return String.format("A versão %s foi %s vezes mais rápida que a versão %s (média de %s ms contra %s ms).",
                rapida, Formatacao.razao(razaoEntreAsMedias()), lenta,
                Formatacao.decimal(estatisticasDa(rapida).media()),
                Formatacao.decimal(estatisticasDa(lenta).media()));
    }

    private double razaoEntreAsMedias() {
        return estatisticasDa(versaoMaisLenta()).media() / estatisticasDa(versaoMaisRapida()).media();
    }

    private String versaoMaisRapida() {
        String maisRapida = versoes.get(0);
        for (String versao : versoes) {
            if (estatisticasDa(versao).media() < estatisticasDa(maisRapida).media()) {
                maisRapida = versao;
            }
        }
        return maisRapida;
    }

    private String versaoMaisLenta() {
        String maisLenta = versoes.get(0);
        for (String versao : versoes) {
            if (estatisticasDa(versao).media() >= estatisticasDa(maisLenta).media()) {
                maisLenta = versao;
            }
        }
        return maisLenta;
    }

    private Estatisticas estatisticasDa(String versao) {
        return new Estatisticas(temposDa(versao), configuracao.getQuantidadeDeArquivos());
    }

    private List<Double> temposDa(String versao) {
        List<Double> tempos = new ArrayList<>();
        for (ResultadoDaRodada resultado : resultados) {
            if (resultado.getNomeDaVersao().equals(versao)) {
                tempos.add(resultado.getTempoEmMilissegundos());
            }
        }
        return tempos;
    }

    private String versaoExecutadaPrimeiro(int rodada) {
        for (ResultadoDaRodada resultado : resultados) {
            if (resultado.getNumeroDaRodada() == rodada && resultado.foiExecutadoPrimeiro()) {
                return resultado.getNomeDaVersao();
            }
        }
        throw new IllegalStateException("A rodada " + rodada + " não tem resultados.");
    }

    private ResultadoDaRodada resultadoDe(int rodada, String versao) {
        for (ResultadoDaRodada resultado : resultados) {
            if (resultado.getNumeroDaRodada() == rodada && resultado.getNomeDaVersao().equals(versao)) {
                return resultado;
            }
        }
        throw new IllegalStateException("Não há resultado da versão " + versao + " na rodada " + rodada + ".");
    }

    private void imprimirTitulo(String titulo) {
        System.out.println();
        System.out.println(titulo);
        System.out.println(repetir('=', titulo.length()));
    }

    private void imprimirTabela(List<List<String>> linhas) {
        System.out.println(formatarLinhaDaTabela(linhas.get(0)));
        System.out.println(repetir('-', larguraDaTabela(linhas.get(0).size())));
        for (List<String> linha : linhas.subList(1, linhas.size())) {
            System.out.println(formatarLinhaDaTabela(linha));
        }
    }

    private String formatarLinhaDaTabela(List<String> colunas) {
        StringBuilder linha = new StringBuilder(String.format("%-" + LARGURA_DA_PRIMEIRA_COLUNA + "s", colunas.get(0)));
        for (String coluna : colunas.subList(1, colunas.size())) {
            linha.append(String.format("%" + LARGURA_DAS_DEMAIS_COLUNAS + "s", coluna));
        }
        return linha.toString();
    }

    private int larguraDaTabela(int quantidadeDeColunas) {
        return LARGURA_DA_PRIMEIRA_COLUNA + (quantidadeDeColunas - 1) * LARGURA_DAS_DEMAIS_COLUNAS;
    }

    private String repetir(char caractere, int vezes) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < vezes; i++) {
            texto.append(caractere);
        }
        return texto.toString();
    }

    private void adicionarEmCsv(List<String> linhasDoCsv, List<List<String>> linhasDaTabela) {
        for (List<String> linha : linhasDaTabela) {
            linhasDoCsv.add(juntarEmCsv(linha));
        }
    }

    private String juntarEmCsv(List<String> colunas) {
        return String.join(SEPARADOR_CSV, colunas);
    }

    private interface MedidaEstatistica {
        double calcular(Estatisticas estatisticas);
    }
}
