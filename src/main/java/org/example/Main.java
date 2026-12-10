package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final String ARGUMENTO_EXPERIMENTO = "--experimento";
    private static final int OPCAO_SAIR = 0;
    private static final int OPCAO_GERAR_ARQUIVOS = 1;
    private static final int OPCAO_RODAR_EXPERIMENTO = 2;
    private static final int OPCAO_ALTERAR_CONFIGURACOES = 3;

    private final Configuracao configuracao = new Configuracao();
    private final GeradorDeArquivos gerador = new GeradorDeArquivos(configuracao);

    public static void main(String[] args) {
        Main aplicacao = new Main();
        if (args.length > 0 && args[0].equals(ARGUMENTO_EXPERIMENTO)) {
            aplicacao.executarSemMenu();
        } else {
            aplicacao.exibirMenu(new Teclado());
        }
    }

    private void executarSemMenu() {
        try {
            rodarExperimento();
        } catch (IOException | RuntimeException e) {
            System.err.println("Erro: " + e.getMessage());
            System.exit(1);
        }
    }

    private void exibirMenu(Teclado teclado) {
        int opcao;
        do {
            imprimirOpcoes();
            opcao = lerOpcao(teclado);
            executarOpcao(opcao, teclado);
        } while (opcao != OPCAO_SAIR);
    }

    private void imprimirOpcoes() {
        System.out.println();
        System.out.println("===== CÓPIA DE ARQUIVOS: PROCESSO x THREAD =====");
        System.out.println("1) Gerar os arquivos aleatórios");
        System.out.println("2) Rodar o experimento completo");
        System.out.println("3) Alterar configurações");
        System.out.println("0) Sair");
    }

    private int lerOpcao(Teclado teclado) {
        try {
            return teclado.lerInteiro("Escolha uma opção: ");
        } catch (IllegalStateException e) {
            return OPCAO_SAIR;
        }
    }

    private void executarOpcao(int opcao, Teclado teclado) {
        try {
            switch (opcao) {
                case OPCAO_GERAR_ARQUIVOS:
                    gerarArquivos();
                    break;
                case OPCAO_RODAR_EXPERIMENTO:
                    rodarExperimento();
                    break;
                case OPCAO_ALTERAR_CONFIGURACOES:
                    alterarConfiguracoes(teclado);
                    break;
                case OPCAO_SAIR:
                    System.out.println("Até mais!");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private List<Path> gerarArquivos() throws IOException {
        System.out.println("Gerando " + configuracao.getQuantidadeDeArquivos() + " arquivos aleatórios entre "
                + configuracao.getTamanhoMinimoEmMegabytes() + " MB e "
                + configuracao.getTamanhoMaximoEmMegabytes() + " MB (semente " + configuracao.getSemente() + ")...");
        List<Path> arquivos = gerador.gerar();
        imprimirArquivos(arquivos);
        return arquivos;
    }

    private void imprimirArquivos(List<Path> arquivos) throws IOException {
        for (Path arquivo : arquivos) {
            System.out.println("  " + arquivo + "  " + Formatacao.megabytes(Files.size(arquivo)));
        }
        System.out.println("Total: " + Formatacao.megabytes(tamanhoTotal(arquivos)));
    }

    private void rodarExperimento() throws IOException {
        List<Path> arquivos = obterArquivosDeOrigem();
        Experimento experimento = new Experimento(configuracao, arquivos);
        List<ResultadoDaRodada> resultados = experimento.executar();
        Relatorio relatorio = new Relatorio(configuracao, experimento.nomesDasVersoes(), resultados,
                tamanhoTotal(arquivos));
        relatorio.imprimir();
        relatorio.salvarCsv(configuracao.getArquivoDeResultados());
        System.out.println();
        System.out.println("Resultados salvos em " + configuracao.getArquivoDeResultados());
    }

    private List<Path> obterArquivosDeOrigem() throws IOException {
        if (gerador.arquivosJaExistem()) {
            System.out.println("Usando os arquivos já gerados em " + configuracao.getPastaDeOrigem());
            List<Path> arquivos = gerador.listarArquivosGerados();
            imprimirArquivos(arquivos);
            return arquivos;
        }
        return gerarArquivos();
    }

    private long tamanhoTotal(List<Path> arquivos) throws IOException {
        long total = 0;
        for (Path arquivo : arquivos) {
            total += Files.size(arquivo);
        }
        return total;
    }

    private void alterarConfiguracoes(Teclado teclado) {
        imprimirConfiguracoes();
        configuracao.setQuantidadeDeArquivos(teclado.lerInteiro("Quantidade de arquivos: "));
        int minimo = teclado.lerInteiro("Tamanho mínimo (MB): ");
        int maximo = teclado.lerInteiro("Tamanho máximo (MB): ");
        configuracao.setTamanhosEmMegabytes(minimo, maximo);
        configuracao.setNumeroDeRodadas(teclado.lerInteiro("Número de rodadas: "));
        configuracao.setSemente(teclado.lerNumeroLongo("Semente: "));
        System.out.println("Configurações atualizadas. Gere os arquivos de novo (opção 1) para aplicá-las.");
    }

    private void imprimirConfiguracoes() {
        System.out.println("Configurações atuais:");
        System.out.println("  Quantidade de arquivos: " + configuracao.getQuantidadeDeArquivos());
        System.out.println("  Tamanho mínimo: " + configuracao.getTamanhoMinimoEmMegabytes() + " MB");
        System.out.println("  Tamanho máximo: " + configuracao.getTamanhoMaximoEmMegabytes() + " MB");
        System.out.println("  Número de rodadas: " + configuracao.getNumeroDeRodadas());
        System.out.println("  Semente: " + configuracao.getSemente());
    }
}
