package pe.edu.reparaya.user.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.reparaya.user.application.dto.*;
import pe.edu.reparaya.user.application.usecase.UserUseCase;
import pe.edu.reparaya.user.domain.model.RolEnum;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios del sistema")
public class UserController {

    private final UserUseCase userUseCase;

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Listar todos los usuarios")
    public ResponseEntity<List<UserResponse>> listarTodos() {
        return ResponseEntity.ok(userUseCase.listAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<UserResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(userUseCase.findById(id));
    }

    @GetMapping("/keycloak/{keycloakId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Obtener usuario por Keycloak ID")
    public ResponseEntity<UserResponse> obtenerPorKeycloakId(
            @PathVariable String keycloakId) {
        return ResponseEntity.ok(userUseCase.findByKeycloakId(keycloakId));
    }

    @GetMapping("/by-role/{rol}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Listar usuarios por rol")
    public ResponseEntity<List<SummaryUserResponse>> listarPorRol(
            @PathVariable RolEnum rol) {
        return ResponseEntity.ok(userUseCase.listByRol(rol));
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Crear nuevo usuario")
    public ResponseEntity<UserResponse> crear(
            @Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userUseCase.create(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Actualizar nombre del usuario")
    public ResponseEntity<UserResponse> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userUseCase.updateFullName(id, request));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Cambiar rol del usuario")
    public ResponseEntity<UserResponse> cambiarRol(
      @PathVariable UUID id,
      @Valid @RequestBody ChangeRolRequest request) {
        return ResponseEntity.ok(userUseCase.changeRol(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Cambiar estado del usuario")
    public ResponseEntity<UserResponse> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(userUseCase.changStatus(id, request));
    }

    @PostMapping("/access/{keycloakId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_AUTORIDAD')")
    @Operation(summary = "Registrar último acceso del usuario")
    public ResponseEntity<Void> registrarAcceso(@PathVariable String keycloakId) {
        userUseCase.registrarAcceso(keycloakId);
        return ResponseEntity.noContent().build();
    }
}
