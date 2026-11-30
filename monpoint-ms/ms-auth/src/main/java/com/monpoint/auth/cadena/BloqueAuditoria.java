package com.monpoint.auth.cadena;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Un bloque de la cadena de auditoría (colección {@code cadena_auditoria}).
 * Es un {@code record}: una vez creado no cambia. Si alguien lo modifica en la base de datos,
 * la verificación lo detecta.
 */
@Document(collection = "cadena_auditoria")
public record BloqueAuditoria(
        @Id Long id,
        Instant timestamp,
        String datos,
        @Field("prev_hash") String prevHash,
        @Field("hash_actual") String hashActual) {

    /** prev_hash del primer bloque: 64 ceros, el largo de un SHA-256 en hexadecimal. */
    public static final String HASH_GENESIS = "0".repeat(64);

    /** Crea un bloque y calcula su hash. */
    public static BloqueAuditoria crear(long id, String datos, String prevHash) {
        // MongoDB solo guarda milisegundos; se trunca para que el hash recalculado al leer sea el mismo.
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        String hash = CalculadorHash.calcular(id, ahora, datos, prevHash);
        return new BloqueAuditoria(id, ahora, datos, prevHash, hash);
    }
}
