package pe.edu.reparaya.user.infrastructure.keycloack;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import pe.edu.reparaya.shared.exception.ReparaYaException;

import java.util.List;
import java.util.Map;

/**
 * Cliente para Keycloak Admin REST API.
 * Permite crear usuarios, asignar roles y resetear contraseñas
 * directamente desde el user-service.
 */
@Slf4j
@Component
public class KeycloakAdminClient {

 @Value("${keycloak.admin.url}")
 private String keycloakUrl;

 @Value("${keycloak.admin.realm}")
 private String realm;

 @Value("${keycloak.admin.client-id}")
 private String clientId;

 @Value("${keycloak.admin.client-secret}")
 private String clientSecret;

 private final RestTemplate restTemplate = new RestTemplate();

 private String getAdminToken() {
  String url = "%s/realms/%s/protocol/openid-connect/token"
    .formatted(keycloakUrl, realm);

  HttpHeaders headers = new HttpHeaders();
  headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

  MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
  body.add("grant_type", "client_credentials");
  body.add("client_id", clientId);
  body.add("client_secret", clientSecret);

  try {
   ResponseEntity<Map> response = restTemplate.postForEntity(
     url, new HttpEntity<>(body, headers), Map.class);

   if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
    return (String) response.getBody().get("access_token");
   }
  } catch (Exception e) {
   log.error("Error obteniendo token de Keycloak Admin: {}", e.getMessage());
  }
  throw new ReparaYaException.EstadoInvalidoException(
    "No se pudo autenticar con Keycloak Admin");
 }

 /**
  * Crea un usuario en Keycloak y retorna su ID (keycloakId).
  */
 public String createUser(String fullName, String email,
                            String password, String rol) {
  String token = getAdminToken();
  String url = "%s/admin/realms/%s/users".formatted(keycloakUrl, realm);

  String[] parts = fullName.trim().split(" ", 2);
  String firstName = parts[0];
  String lastName = parts.length > 1 ? parts[1] : "";

  HttpHeaders headers = new HttpHeaders();
  headers.setContentType(MediaType.APPLICATION_JSON);
  headers.setBearerAuth(token);

  Map<String, Object> userRepresentation = Map.of(
    "username", email,
    "email", email,
    "firstName", firstName,
    "lastName", lastName,
    "enabled", true,
    "emailVerified", true,
    "credentials", List.of(Map.of(
      "type", "password",
      "value", password,
      "temporary", true
    ))
  );

  try {
   ResponseEntity<Void> response = restTemplate.exchange(
     url, HttpMethod.POST,
     new HttpEntity<>(userRepresentation, headers),
     Void.class
   );

   if (response.getStatusCode() == HttpStatus.CREATED) {
    String location = response.getHeaders().getFirst("Location");
    if (location != null) {
     String keycloakId = location.substring(location.lastIndexOf('/') + 1);
     log.info("Usuario creado en Keycloak: {} ({})", email, keycloakId);
     assignRol(keycloakId, rol, token);
     return keycloakId;
    }
   }
  } catch (Exception e) {
   if (e.getMessage() != null && e.getMessage().contains("409")) {
    throw new ReparaYaException.DuplicadoException(
      "Ya existe un usuario con el email " + email + " en Keycloak");
   }
   log.error("Error creando usuario en Keycloak: {}", e.getMessage());
   throw new ReparaYaException.EstadoInvalidoException(
     "Error al crear usuario en Keycloak: " + e.getMessage());
  }

  throw new ReparaYaException.EstadoInvalidoException(
    "No se pudo obtener el ID del usuario creado en Keycloak");
 }

 private void assignRol(String keycloakId, String rolNombre, String token) {
  try {
   String rolesUrl = "%s/admin/realms/%s/roles/%s"
     .formatted(keycloakUrl, realm, rolNombre);

   HttpHeaders headers = new HttpHeaders();
   headers.setBearerAuth(token);

   ResponseEntity<Map> rolResponse = restTemplate.exchange(
     rolesUrl, HttpMethod.GET,
     new HttpEntity<>(headers), Map.class);

   if (!rolResponse.getStatusCode().is2xxSuccessful()
     || rolResponse.getBody() == null) {
    log.warn("Rol {} no encontrado en Keycloak", rolNombre);
    return;
   }

   Map<String, Object> rolData = rolResponse.getBody();

   String assignUrl = "%s/admin/realms/%s/users/%s/role-mappings/realm"
     .formatted(keycloakUrl, realm, keycloakId);

   headers.setContentType(MediaType.APPLICATION_JSON);

   restTemplate.exchange(
     assignUrl, HttpMethod.POST,
     new HttpEntity<>(List.of(rolData), headers),
     Void.class
   );

   log.info("Rol {} asignado al usuario {}", rolNombre, keycloakId);

  } catch (Exception e) {
   log.error("Error asignando rol {} al usuario {}: {}",
     rolNombre, keycloakId, e.getMessage());
  }
 }

 public void deactivateUser(String keycloakId) {
  updateUserStatus(keycloakId, false);
 }

 public void activateUser(String keycloakId) {
  updateUserStatus(keycloakId, true);
 }

 private void updateUserStatus(String keycloakId, boolean enabled) {
  try {
   String token = getAdminToken();
   String url = "%s/admin/realms/%s/users/%s"
     .formatted(keycloakUrl, realm, keycloakId);

   HttpHeaders headers = new HttpHeaders();
   headers.setContentType(MediaType.APPLICATION_JSON);
   headers.setBearerAuth(token);

   restTemplate.exchange(
     url, HttpMethod.PUT,
     new HttpEntity<>(Map.of("enabled", enabled), headers),
     Void.class
   );
   log.info("Usuario {} {} en Keycloak", keycloakId,
     enabled ? "activado" : "desactivado");
  } catch (Exception e) {
   log.error("Error actualizando estado en Keycloak: {}", e.getMessage());
  }
 }
}
