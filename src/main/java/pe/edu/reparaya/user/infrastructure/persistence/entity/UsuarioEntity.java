package pe.edu.reparaya.user.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.UsuarioEstadoEnum;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "usuario",
    schema = "users",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuario_email",       columnNames = "email"),
        @UniqueConstraint(name = "uk_usuario_keycloak_id", columnNames = "keycloak_id")
    }
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "keycloak_id", nullable = false, unique = true)
    private String keycloakId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private RolEnum rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private UsuarioEstadoEnum estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @PrePersist
    void prePersist() {
        if (id == null)       id            = UUID.randomUUID();
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
        if (estado == null)   estado        = UsuarioEstadoEnum.ACTIVO;
    }
}
