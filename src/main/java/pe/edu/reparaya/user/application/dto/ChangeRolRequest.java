package pe.edu.reparaya.user.application.dto;

import jakarta.validation.constraints.NotNull;
import pe.edu.reparaya.user.domain.model.RolEnum;

public record ChangeRolRequest(
  @NotNull(message = "Rol is required")
  RolEnum rol
) {
}