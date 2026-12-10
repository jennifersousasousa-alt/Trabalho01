package org.example;

public class ResultadoDaRodada {

    private static final double NANOSSEGUNDOS_POR_MILISSEGUNDO = 1_000_000.0;

    private final int numeroDaRodada;
    private final String nomeDaVersao;
    private final int ordemDeExecucao;
    private final long tempoEmNanossegundos;

    public ResultadoDaRodada(int numeroDaRodada, String nomeDaVersao, int ordemDeExecucao, long tempoEmNanossegundos) {
        this.numeroDaRodada = numeroDaRodada;
        this.nomeDaVersao = nomeDaVersao;
        this.ordemDeExecucao = ordemDeExecucao;
        this.tempoEmNanossegundos = tempoEmNanossegundos;
    }

    public int getNumeroDaRodada() {
        return numeroDaRodada;
    }

    public String getNomeDaVersao() {
        return nomeDaVersao;
    }

    public int getOrdemDeExecucao() {
        return ordemDeExecucao;
    }

    public double getTempoEmMilissegundos() {
        return tempoEmNanossegundos / NANOSSEGUNDOS_POR_MILISSEGUNDO;
    }

    public boolean foiExecutadoPrimeiro() {
        return ordemDeExecucao == 1;
    }
}
