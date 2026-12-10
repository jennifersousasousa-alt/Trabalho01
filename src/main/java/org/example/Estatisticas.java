package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Estatisticas {

    private final List<Double> tempos;
    private final int quantidadeDeArquivos;

    public Estatisticas(List<Double> tempos, int quantidadeDeArquivos) {
        if (tempos.isEmpty()) {
            throw new IllegalArgumentException("Não há tempos para calcular as estatísticas.");
        }
        this.tempos = new ArrayList<>(tempos);
        this.quantidadeDeArquivos = quantidadeDeArquivos;
    }

    public double media() {
        double soma = 0;
        for (double tempo : tempos) {
            soma += tempo;
        }
        return soma / tempos.size();
    }

    public double desvioPadrao() {
        if (tempos.size() < 2) {
            return 0;
        }
        double media = media();
        double somaDosQuadrados = 0;
        for (double tempo : tempos) {
            somaDosQuadrados += (tempo - media) * (tempo - media);
        }
        return Math.sqrt(somaDosQuadrados / (tempos.size() - 1));
    }

    public double menor() {
        return Collections.min(tempos);
    }

    public double maior() {
        return Collections.max(tempos);
    }

    public double mediaPorArquivo() {
        return media() / quantidadeDeArquivos;
    }
}
