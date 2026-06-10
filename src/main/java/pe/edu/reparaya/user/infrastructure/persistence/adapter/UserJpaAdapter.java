package pe.edu.reparaya.user.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.User;
import pe.edu.reparaya.user.domain.port.UserRepository;
import pe.edu.reparaya.user.infrastructure.persistence.entity.UserEntity;
import pe.edu.reparaya.user.infrastructure.persistence.repository.UserJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserJpaAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    @Override
    public User save(User user) {
        return toDomain(jpaRepository.save(toEntity(user)));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findByKeycloakId(String keycloakId) {
        return jpaRepository.findByKeycloakId(keycloakId).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<User> findByRol(RolEnum rol) {
        return jpaRepository.findByRol(rol).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existKeycloakId(String keycloakId) {
        return jpaRepository.existsByKeycloakId(keycloakId);
    }

    private User toDomain(UserEntity e) {
        return User.rebuild(
                e.getId(), e.getFullName(), e.getEmail(),
                e.getKeycloakId(), e.getRol(), e.getStatus(),
                e.getCreationDate(), e.getLastLogin()
        );
    }

    private UserEntity toEntity(User u) {
        return UserEntity.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .keycloakId(u.getKeycloakId())
                .rol(u.getRol())
                .status(u.getStatus())
                .creationDate(u.getCreationDate())
                .lastLogin(u.getLastLogin())
                .build();
    }
}
