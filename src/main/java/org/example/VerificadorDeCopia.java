package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VerificadorDeCopia {

    private static final String ALGORITMO = "SHA-256";
    private static final int TAMANHO_DO_BUFFER = 64 * 1024;

    private final Map<Path, byte[]> assinaturasDosOriginais = new LinkedHashMap<>();

    public VerificadorDeCopia(List<Path> originais) throws IOException {
        for (Path original : originais) {
            assinaturasDosOriginais.put(original, calcularAssinatura(original));
        }
    }

    public void verificar(Path pastaDeDestino) throws IOException {
        for (Map.Entry<Path, byte[]> entrada : assinaturasDosOriginais.entrySet()) {
            Path original = entrada.getKey();
            Path copia = pastaDeDestino.resolve(original.getFileName());
            verificarCopia(original, copia, entrada.getValue());
        }
    }

    private void verificarCopia(Path original, Path copia, byte[] assinaturaEsperada) throws IOException {
        if (!Files.isRegularFile(copia)) {
            throw new CopiaInvalidaException("a cópia " + copia + " não foi criada.");
        }
        if (Files.size(copia) != Files.size(original)) {
            throw new CopiaInvalidaException("a cópia " + copia + " tem tamanho diferente do original.");
        }
        if (!MessageDigest.isEqual(assinaturaEsperada, calcularAssinatura(copia))) {
            throw new CopiaInvalidaException("o SHA-256 da cópia " + copia + " é diferente do original.");
        }
    }

    private byte[] calcularAssinatura(Path arquivo) throws IOException {
        MessageDigest resumo = criarResumo();
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            byte[] buffer = new byte[TAMANHO_DO_BUFFER];
            int lidos;
            while ((lidos = entrada.read(buffer)) != -1) {
                resumo.update(buffer, 0, lidos);
            }
        }
        return resumo.digest();
    }

    private MessageDigest criarResumo() {
        try {
            return MessageDigest.getInstance(ALGORITMO);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("O algoritmo " + ALGORITMO + " não está disponível.", e);
        }
    }
}
