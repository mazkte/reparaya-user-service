package pe.edu.reparaya.user.domain.port;

import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.Usuario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository {

    Usuario guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(UUID id);

    Optional<Usuario> buscarPorEmail(String email);

    Optional<Usuario> buscarPorKeycloakId(String keycloakId);

    List<Usuario> buscarTodos();

    List<Usuario> buscarPorRol(RolEnum rol);

    boolean existePorEmail(String email);

    boolean existePorKeycloakId(String keycloakId);
}
