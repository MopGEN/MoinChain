package com.monpoint.auth.cadena;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Agrega, lista y verifica los bloques de la cadena. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CadenaService {

    private static final int MAX_INTENTOS = 5;

    private final CadenaRepository repositorio;

    /**
     * Agrega un bloque al final de la cadena.
     * <p>
     * Si dos peticiones leen el mismo último bloque, ambas intentan crear el mismo número. Como el
     * número es la clave primaria, el segundo {@code insert} falla y se reintenta con el siguiente.
     */
    public BloqueAuditoria agregar(String datos) {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            BloqueAuditoria ultimo = repositorio.findTopByOrderByIdDesc().orElse(null);
            long id = ultimo == null ? 1 : ultimo.id() + 1;
            String prevHash = ultimo == null ? BloqueAuditoria.HASH_GENESIS : ultimo.hashActual();
            try {
                return repositorio.insert(BloqueAuditoria.crear(id, datos, prevHash));
            } catch (DuplicateKeyException e) {
                log.debug("Bloque {} ya existía, reintento {}/{}", id, intento, MAX_INTENTOS);
            }
        }
        throw new IllegalStateException("No se pudo agregar el bloque tras " + MAX_INTENTOS + " intentos");
    }

    /** Igual que {@link #agregar}, pero sin propagar errores: la bitácora no debe impedir un login. */
    public void agregarSinFallar(String datos) {
        try {
            agregar(datos);
        } catch (RuntimeException e) {
            log.error("No se pudo registrar el evento en la cadena de auditoría: {}", e.getMessage());
        }
    }

    /** Todos los bloques, del primero al último. */
    public List<BloqueAuditoria> listar() {
        return repositorio.findAllByOrderByIdAsc();
    }

    /** Recorre la cadena completa y reporta si es válida o qué bloques están alterados. */
    public ResultadoVerificacion verificar() {
        return VerificadorCadena.verificar(listar());
    }
}
