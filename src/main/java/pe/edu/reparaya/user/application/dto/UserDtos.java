package pe.edu.reparaya.user.application.dto;

import jakarta.validation.constraints.*;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.UsuarioEstadoEnum;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserDtos {

    // ─── REQUEST ──────────────────────────────────────────────

    public record CrearUsuarioRequest(

            @NotBlank(message = "El nombre es requerido")
            @Size(max = 200)
            String nombre,

            @NotBlank(message = "El email es requerido")
            @Email(message = "Email inválido")
            String email,

            @NotBlank(message = "El keycloakId es requerido")
            String keycloakId,

            @NotNull(message = "El rol es requerido")
            RolEnum rol

    ) {}

    public record ActualizarUsuarioRequest(

            @Size(max = 200)
            String nombre

    ) {}

    public record CambiarRolRequest(

            @NotNull(message = "El rol es requerido")
            RolEnum rol

    ) {}

    public record CambiarEstadoRequest(

            @NotNull(message = "El estado es requerido")
            UsuarioEstadoEnum estado

    ) {}

    // ─── RESPONSE ─────────────────────────────────────────────

    public record UsuarioResponse(
            UUID              id,
            String            nombre,
            String            email,
            String            keycloakId,
            RolEnum           rol,
            UsuarioEstadoEnum estado,
            LocalDateTime     fechaCreacion,
            LocalDateTime     ultimoAcceso
    ) {}

    public record UsuarioResumenResponse(
            UUID    id,
            String  nombre,
            String  email,
            RolEnum rol,
            boolean activo
    ) {}
}
