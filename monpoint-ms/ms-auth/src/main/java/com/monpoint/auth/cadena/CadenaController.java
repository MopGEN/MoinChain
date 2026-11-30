package com.monpoint.auth.cadena;

import com.monpoint.auth.cadena.dto.AgregarBloqueRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API de la cadena de auditoría. Las tres rutas son solo para ADMIN (ver {@code SecurityConfig}). */
@RestController
@RequestMapping("/auth/cadena")
@RequiredArgsConstructor
public class CadenaController {

    private final CadenaService cadenaService;

    /** Muestra todos los registros en orden, con sus hashes. */
    @GetMapping
    public ResponseEntity<List<BloqueAuditoria>> listar() {
        return ResponseEntity.ok(cadenaService.listar());
    }

    /** Verifica la cadena. Responde 200 aunque esté corrupta: el campo {@code valida} lo indica. */
    @GetMapping("/verificar")
    public ResponseEntity<ResultadoVerificacion> verificar() {
        return ResponseEntity.ok(cadenaService.verificar());
    }

    /** Agrega un registro manual al final de la cadena. */
    @PostMapping
    public ResponseEntity<BloqueAuditoria> agregar(@Valid @RequestBody AgregarBloqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cadenaService.agregar(request.datos()));
    }
}
