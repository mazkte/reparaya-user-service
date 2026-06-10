package pe.edu.reparaya.user.application.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
  @Size(max = 200)
  String fullName

) {
}