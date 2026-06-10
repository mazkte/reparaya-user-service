package pe.edu.reparaya.user.application.dto;

import jakarta.validation.constraints.NotNull;
import pe.edu.reparaya.user.domain.model.UserStatus;

public record ChangeStatusRequest(
  @NotNull(message = "Status is required")
  UserStatus status

) {
}