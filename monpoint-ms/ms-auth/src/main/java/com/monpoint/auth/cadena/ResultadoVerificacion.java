package com.monpoint.auth.cadena;

import java.util.List;

/**
 * Resultado de verificar la cadena.
 *
 * @param valida       {@code true} si no se encontró ningún problema
 * @param totalBloques bloques revisados
 * @param problemas    bloques dañados y el motivo; vacía si la cadena es válida
 * @param mensaje      resumen legible
 */
public record ResultadoVerificacion(
        boolean valida,
        int totalBloques,
        List<Problema> problemas,
        String mensaje) {

    public enum TipoProblema {
        /** El hash guardado no coincide con el recalculado: el contenido fue modificado. */
        HASH_ALTERADO,
        /** El prev_hash no coincide con el hash_actual del bloque anterior. */
        ENLACE_ROTO,
        /** Falta un número de bloque: se eliminó uno. */
        BLOQUE_FALTANTE
    }

    /** Un bloque con problema y el motivo. */
    public record Problema(Long bloqueId, TipoProblema tipo, String detalle) {
    }
}
