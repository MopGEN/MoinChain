package com.monpoint.auth.cadena;

import com.monpoint.auth.cadena.ResultadoVerificacion.Problema;
import com.monpoint.auth.cadena.ResultadoVerificacion.TipoProblema;

import java.util.ArrayList;
import java.util.List;

/**
 * Verifica la integridad de la cadena. No usa la base de datos: recibe los bloques ya ordenados
 * por id, así que se puede probar con listas en memoria.
 * <p>
 * A cada bloque le hace tres preguntas y sigue de largo aunque falle alguna, para reportar
 * todos los bloques dañados:
 * <ol>
 *   <li>¿Su número es el esperado? Si no, se borró un bloque.</li>
 *   <li>¿Su hash recalculado coincide con el guardado? Si no, se modificó su contenido.</li>
 *   <li>¿Su prev_hash es el hash_actual del bloque anterior? Si no, el enlace se rompió.</li>
 * </ol>
 */
public final class VerificadorCadena {

    private VerificadorCadena() {
    }

    public static ResultadoVerificacion verificar(List<BloqueAuditoria> bloques) {
        List<Problema> problemas = new ArrayList<>();
        long idEsperado = 1;
        String hashAnterior = BloqueAuditoria.HASH_GENESIS;

        for (BloqueAuditoria bloque : bloques) {
            if (bloque.id() != idEsperado) {
                problemas.add(new Problema(bloque.id(), TipoProblema.BLOQUE_FALTANTE,
                        "Se esperaba el bloque " + idEsperado + " y el siguiente es el " + bloque.id()
                                + ": se eliminó al menos un bloque"));
            }

            String recalculado = CalculadorHash.calcular(
                    bloque.id(), bloque.timestamp(), bloque.datos(), bloque.prevHash());
            if (!recalculado.equals(bloque.hashActual())) {
                problemas.add(new Problema(bloque.id(), TipoProblema.HASH_ALTERADO,
                        "El hash guardado no coincide con el recalculado: el contenido del bloque fue modificado"));
            }

            if (!hashAnterior.equals(bloque.prevHash())) {
                problemas.add(new Problema(bloque.id(), TipoProblema.ENLACE_ROTO,
                        "prev_hash no coincide con el hash_actual del bloque anterior"));
            }

            // Se avanza con el hash guardado (no el recalculado) para comparar contra lo que dice la base.
            hashAnterior = bloque.hashActual();
            idEsperado = bloque.id() + 1;
        }

        boolean valida = problemas.isEmpty();
        String mensaje = valida
                ? "Cadena válida: " + bloques.size() + " bloque(s) verificados, sin alteraciones"
                : "CADENA CORRUPTA: " + problemas.size() + " problema(s) detectado(s) en " + bloques.size() + " bloque(s)";
        return new ResultadoVerificacion(valida, bloques.size(), List.copyOf(problemas), mensaje);
    }
}
