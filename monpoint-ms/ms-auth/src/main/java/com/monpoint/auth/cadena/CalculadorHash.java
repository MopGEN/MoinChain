package com.monpoint.auth.cadena;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Calcula el hash de un bloque: {@code SHA-256(id | timestamp | datos | prev_hash)}.
 */
public final class CalculadorHash {

    private static final String ALGORITMO = "SHA-256";

    private CalculadorHash() {
    }

    public static String calcular(long id, Instant timestamp, String datos, String prevHash) {
        // El timestamp va en milisegundos (un número) y los campos se separan con "|".
        String entrada = id + "|" + timestamp.toEpochMilli() + "|" + datos + "|" + prevHash;
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            // UTF-8 explícito para que el resultado no dependa del sistema operativo.
            byte[] resumen = digest.digest(entrada.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            // Toda JVM trae SHA-256; si faltara, no hay forma de continuar.
            throw new IllegalStateException("La JVM no ofrece " + ALGORITMO, e);
        }
    }
}
