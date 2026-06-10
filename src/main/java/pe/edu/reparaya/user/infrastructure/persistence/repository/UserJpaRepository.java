package pe.edu.reparaya.user.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.infrastructure.persistence.entity.UserEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByKeycloakId(String keycloakId);

    List<UserEntity> findByRol(RolEnum rol);

    boolean existsByEmail(String email);

    boolean existsByKeycloakId(String keycloakId);
}
