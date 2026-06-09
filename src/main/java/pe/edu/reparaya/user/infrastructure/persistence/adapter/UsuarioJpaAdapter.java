package pe.edu.reparaya.user.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.Usuario;
import pe.edu.reparaya.user.domain.port.UsuarioRepository;
import pe.edu.reparaya.user.infrastructure.persistence.entity.UsuarioEntity;
import pe.edu.reparaya.user.infrastructure.persistence.repository.UsuarioJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UsuarioJpaAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository jpaRepository;

    @Override
    public Usuario guardar(Usuario usuario) {
        return toDomain(jpaRepository.save(toEntity(usuario)));
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorKeycloakId(String keycloakId) {
        return jpaRepository.findByKeycloakId(keycloakId).map(this::toDomain);
    }

    @Override
    public List<Usuario> buscarTodos() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Usuario> buscarPorRol(RolEnum rol) {
        return jpaRepository.findByRol(rol).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existePorEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existePorKeycloakId(String keycloakId) {
        return jpaRepository.existsByKeycloakId(keycloakId);
    }

    // ── Conversión ────────────────────────────────────────────

    private Usuario toDomain(UsuarioEntity e) {
        return Usuario.reconstituir(
                e.getId(), e.getNombre(), e.getEmail(),
                e.getKeycloakId(), e.getRol(), e.getEstado(),
                e.getFechaCreacion(), e.getUltimoAcceso()
        );
    }

    private UsuarioEntity toEntity(Usuario u) {
        return UsuarioEntity.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .email(u.getEmail())
                .keycloakId(u.getKeycloakId())
                .rol(u.getRol())
                .estado(u.getEstado())
                .fechaCreacion(u.getFechaCreacion())
                .ultimoAcceso(u.getUltimoAcceso())
                .build();
    }
}
