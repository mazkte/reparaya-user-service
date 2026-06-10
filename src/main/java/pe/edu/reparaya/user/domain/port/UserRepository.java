package pe.edu.reparaya.user.domain.port;

import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

 User save(User user);

 Optional<User> findById(UUID id);

 Optional<User> findByEmail(String email);

 Optional<User> findByKeycloakId(String keycloakId);

 List<User> findAll();

 List<User> findByRol(RolEnum rol);

 boolean existEmail(String email);

 boolean existKeycloakId(String keycloakId);
}
