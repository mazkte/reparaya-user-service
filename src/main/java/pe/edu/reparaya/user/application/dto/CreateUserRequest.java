package pe.edu.reparaya.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.reparaya.user.domain.model.RolEnum;

public record CreateUserRequest(
  @NotBlank(message = "Fullname is required")
  @Size(max = 200)
  String fullName,

  @NotBlank(message = "Email is required")
  @Email(message = "Email is inválid")
  String email,

  @NotNull(message = "Rol is required")
  RolEnum rol,

  @NotBlank(message = "Password temporal is required")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  String passwordTemporal

) {
}