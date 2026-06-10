package pe.edu.reparaya.user.domain.model;

import pe.edu.reparaya.shared.exception.ReparaYaException;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de dominio Usuario.
 * Complementa la identidad gestionada por Keycloak
 * con datos adicionales del sistema ReparaYa.
 */
public class User {

 private final UUID id;
 private String fullName;
 private String email;
 private String keycloakId;
 private RolEnum rol;
 private UserStatus status;
 private final LocalDateTime creationDate;
 private LocalDateTime lastLogin;

 private User(UUID id, String fullName, String email, String keycloakId,
              RolEnum rol, UserStatus status,
              LocalDateTime creationDate, LocalDateTime lastLogin) {
  this.id = id;
  this.fullName = fullName;
  this.email = email;
  this.keycloakId = keycloakId;
  this.rol = rol;
  this.status = status;
  this.creationDate = creationDate;
  this.lastLogin = lastLogin;
 }

 public static User create(String fullName, String email,
                           String keycloakId, RolEnum rol) {
  return new User(
    UUID.randomUUID(), fullName, email, keycloakId,
    rol, UserStatus.ACTIVE,
    LocalDateTime.now(), null
  );
 }

 public static User rebuild(UUID id, String nombre, String email,
                            String keycloakId, RolEnum rol,
                            UserStatus estado,
                            LocalDateTime fechaCreacion,
                            LocalDateTime ultimoAcceso) {
  return new User(id, nombre, email, keycloakId, rol,
    estado, fechaCreacion, ultimoAcceso);
 }

 public void activate() {
  this.status = UserStatus.ACTIVE;
 }

 public void deactivate() {
  if (this.rol == RolEnum.ROLE_ADMIN) {
   throw new ReparaYaException.EstadoInvalidoException(
     "No se puede desactivar un usuario ADMIN");
  }
  this.status = UserStatus.INACTIVE;
 }

 public void suspend() {
  this.status = UserStatus.SUSPENDED;
 }

 public void changeRol(RolEnum nuevoRol) {
  this.rol = nuevoRol;
 }

 public void registerAccess() {
  this.lastLogin = LocalDateTime.now();
 }

 public void updateFullName(String nombre) {
  if (nombre == null || nombre.isBlank())
   throw new IllegalArgumentException("El nombre no puede estar vacío");
  this.fullName = nombre;
 }

 public boolean isActive() {
  return this.status == UserStatus.ACTIVE;
 }

 public boolean hasRol(RolEnum rol) {
  return this.rol == rol;
 }

 // ── Getters ──────────────────────────────────────────────

 public UUID getId() {
  return id;
 }

 public String getFullName() {
  return fullName;
 }

 public String getEmail() {
  return email;
 }

 public String getKeycloakId() {
  return keycloakId;
 }

 public RolEnum getRol() {
  return rol;
 }

 public UserStatus getStatus() {
  return status;
 }

 public LocalDateTime getCreationDate() {
  return creationDate;
 }

 public LocalDateTime getLastLogin() {
  return lastLogin;
 }
}
