package pe.edu.reparaya.user.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.edu.reparaya.shared.exception.ReparaYaException;
import pe.edu.reparaya.user.application.dto.*;
import pe.edu.reparaya.user.application.mapper.UserMapper;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.User;
import pe.edu.reparaya.user.domain.port.UserRepository;
import pe.edu.reparaya.user.infrastructure.keycloack.KeycloakAdminClient;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserUseCase {

 private final UserRepository userRepository;
 private final UserMapper userMapper;
 private final KeycloakAdminClient keycloakAdminClient;

 public UserResponse create(CreateUserRequest request) {
  if (userRepository.existEmail(request.email())) {
   throw new ReparaYaException.DuplicadoException(
     "Ya existe un usuario con el email " + request.email());
  }

  // 1. Crear en Keycloak → obtener keycloakId
  String keycloakId = keycloakAdminClient.createUser(
    request.fullName(),
    request.email(),
    request.passwordTemporal(),
    request.rol().name()
  );

  // 2. Persistir en PostgreSQL con el keycloakId obtenido
  User user = User.create(
    request.fullName(),
    request.email(),
    keycloakId,
    request.rol()
  );

  User newUser = userRepository.save(user);
  log.info("Usuario creado y sincronizado: {} (keycloakId: {})",
    newUser.getFullName(), keycloakId);

  return userMapper.toResponse(newUser);
 }

 public UserResponse findById(UUID id) {
  return userRepository.findById(id)
    .map(userMapper::toResponse)
    .orElseThrow(() -> new ReparaYaException
      .RecursoNoEncontradoException("User", id));
 }

 public UserResponse findByKeycloakId(String keycloakId) {
  return userRepository.findByKeycloakId(keycloakId)
    .map(userMapper::toResponse)
    .orElseThrow(() -> new ReparaYaException
      .RecursoNoEncontradoException("User", keycloakId));
 }

 public List<UserResponse> listAll() {
  return userMapper.toResponseList(userRepository.findAll());
 }

 public List<SummaryUserResponse> listByRol(RolEnum rol) {
  return userMapper.toSummaryList(userRepository.findByRol(rol));
 }

 public UserResponse updateFullName(UUID id, UpdateUserRequest request) {
  User user = buscarOFallar(id);
  user.updateFullName(request.fullName());
  return userMapper.toResponse(userRepository.save(user));
 }

 public UserResponse changeRol(UUID id, ChangeRolRequest request) {
  User user = buscarOFallar(id);
  user.changeRol(request.rol());
  log.info("Rol de {} cambiado a {}", user.getFullName(), request.rol());
  return userMapper.toResponse(userRepository.save(user));
 }

 public UserResponse changStatus(UUID id, ChangeStatusRequest request) {
  User user = buscarOFallar(id);
  switch (request.status()) {
   case ACTIVE -> user.activate();
   case INACTIVE -> user.deactivate();
   case SUSPENDED -> user.suspend();
  }
  log.info("Estado de {} cambiado a {}", user.getFullName(), request.status());
  return userMapper.toResponse(userRepository.save(user));
 }

 public void registrarAcceso(String keycloakId) {
  userRepository.findByKeycloakId(keycloakId).ifPresent(u -> {
   u.registerAccess();
   userRepository.save(u);
  });
 }

 private User buscarOFallar(UUID id) {
  return userRepository.findById(id)
    .orElseThrow(() -> new ReparaYaException
      .RecursoNoEncontradoException("Usuario", id));
 }
}
