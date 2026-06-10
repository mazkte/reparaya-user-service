package pe.edu.reparaya.user.application.dto;

import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
  UUID id,
  String fullName,
  String email,
  String keycloakId,
  RolEnum rol,
  UserStatus status,
  LocalDateTime creationDate,
  LocalDateTime lastAccess
) {
}