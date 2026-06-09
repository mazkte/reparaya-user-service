package pe.edu.reparaya.user.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.infrastructure.persistence.entity.UsuarioEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, UUID> {

    Optional<UsuarioEntity> findByEmail(String email);

    Optional<UsuarioEntity> findByKeycloakId(String keycloakId);

    List<UsuarioEntity> findByRol(RolEnum rol);

    boolean existsByEmail(String email);

    boolean existsByKeycloakId(String keycloakId);
}
