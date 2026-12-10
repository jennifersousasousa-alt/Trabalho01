package org.example;

import java.util.Scanner;

public class Teclado {

    private final Scanner leitor = new Scanner(System.in);

    public int lerInteiro(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    public long lerNumeroLongo(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return Long.parseLong(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private String lerLinha(String mensagem) {
        System.out.print(mensagem);
        if (!leitor.hasNextLine()) {
            throw new IllegalStateException("A entrada do teclado foi encerrada.");
        }
        return leitor.nextLine().trim();
    }
}
