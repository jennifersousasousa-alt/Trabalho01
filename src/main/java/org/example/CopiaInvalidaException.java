package org.example;

public class CopiaInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CopiaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
