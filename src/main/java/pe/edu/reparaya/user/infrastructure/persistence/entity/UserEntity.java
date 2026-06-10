package pe.edu.reparaya.user.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
  name = "usuario",
  schema = "users",
  uniqueConstraints = {
    @UniqueConstraint(name = "uk_usuario_email", columnNames = "email"),
    @UniqueConstraint(name = "uk_usuario_keycloak_id", columnNames = "keycloak_id")
  }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

 @Id
 @Column(name = "id", updatable = false, nullable = false)
 private UUID id;

 @Column(name = "nombre", nullable = false, length = 200)
 private String fullName;

 @Column(name = "email", nullable = false, unique = true)
 private String email;

 @Column(name = "keycloak_id", nullable = false, unique = true)
 private String keycloakId;

 @Enumerated(EnumType.STRING)
 @JdbcTypeCode(SqlTypes.NAMED_ENUM)
 @Column(name = "rol", nullable = false)
 private RolEnum rol;

 @Enumerated(EnumType.STRING)
 @JdbcTypeCode(SqlTypes.NAMED_ENUM)
 @Column(name = "estado", nullable = false)
 private UserStatus status;

 @Column(name = "fecha_creacion", nullable = false, updatable = false)
 private LocalDateTime creationDate;

 @Column(name = "ultimo_acceso")
 private LocalDateTime lastLogin;

 @PrePersist
 void prePersist() {
  if (id == null) id = UUID.randomUUID();
  if (creationDate == null) creationDate = LocalDateTime.now();
  if (status == null) status = UserStatus.ACTIVE;
 }
}
