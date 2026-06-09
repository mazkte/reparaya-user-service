package pe.edu.reparaya.user.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.reparaya.user.application.dto.UserDtos.*;
import pe.edu.reparaya.user.application.usecase.UsuarioUseCase;
import pe.edu.reparaya.user.domain.model.RolEnum;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios del sistema")
public class UsuarioController {

    private final UsuarioUseCase usuarioUseCase;

    // ── GET /api/users ────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(usuarioUseCase.listarTodos());
    }

    // ── GET /api/users/{id} ───────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<UsuarioResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(usuarioUseCase.obtenerPorId(id));
    }

    // ── GET /api/users/keycloak/{keycloakId} ──────────────────

    @GetMapping("/keycloak/{keycloakId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Obtener usuario por Keycloak ID")
    public ResponseEntity<UsuarioResponse> obtenerPorKeycloakId(
            @PathVariable String keycloakId) {
        return ResponseEntity.ok(usuarioUseCase.obtenerPorKeycloakId(keycloakId));
    }

    // ── GET /api/users/by-role/{rol} ──────────────────────────

    @GetMapping("/by-role/{rol}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Listar usuarios por rol")
    public ResponseEntity<List<UsuarioResumenResponse>> listarPorRol(
            @PathVariable RolEnum rol) {
        return ResponseEntity.ok(usuarioUseCase.listarPorRol(rol));
    }

    // ── POST /api/users ───────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Crear nuevo usuario")
    public ResponseEntity<UsuarioResponse> crear(
            @Valid @RequestBody CrearUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioUseCase.crearUsuario(request));
    }

    // ── PATCH /api/users/{id} ─────────────────────────────────

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Actualizar nombre del usuario")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ActualizarUsuarioRequest request) {
        return ResponseEntity.ok(usuarioUseCase.actualizarNombre(id, request));
    }

    // ── PATCH /api/users/{id}/role ────────────────────────────

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Cambiar rol del usuario")
    public ResponseEntity<UsuarioResponse> cambiarRol(
            @PathVariable UUID id,
            @Valid @RequestBody CambiarRolRequest request) {
        return ResponseEntity.ok(usuarioUseCase.cambiarRol(id, request));
    }

    // ── PATCH /api/users/{id}/status ─────────────────────────

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Cambiar estado del usuario")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(usuarioUseCase.cambiarEstado(id, request));
    }

    // ── POST /api/users/access/{keycloakId} ──────────────────
    // Llamado por bot-service o API Gateway al detectar login

    @PostMapping("/access/{keycloakId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Registrar último acceso del usuario")
    public ResponseEntity<Void> registrarAcceso(@PathVariable String keycloakId) {
        usuarioUseCase.registrarAcceso(keycloakId);
        return ResponseEntity.noContent().build();
    }
}
