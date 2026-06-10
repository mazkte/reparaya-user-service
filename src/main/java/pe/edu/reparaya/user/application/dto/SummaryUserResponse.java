package pe.edu.reparaya.user.application.dto;

import pe.edu.reparaya.user.domain.model.RolEnum;

import java.util.UUID;

public record SummaryUserResponse(
  UUID id,
  String fullName,
  String email,
  RolEnum rol,
  boolean isActive
) {
}