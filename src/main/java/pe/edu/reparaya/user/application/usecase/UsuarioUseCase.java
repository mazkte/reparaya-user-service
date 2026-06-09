package pe.edu.reparaya.user.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.edu.reparaya.shared.exception.ReparaYaException;
import pe.edu.reparaya.user.application.dto.UserDtos.*;
import pe.edu.reparaya.user.application.mapper.UsuarioMapper;
import pe.edu.reparaya.user.domain.model.RolEnum;
import pe.edu.reparaya.user.domain.model.Usuario;
import pe.edu.reparaya.user.domain.port.UsuarioRepository;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper     usuarioMapper;

    // ── Crear ─────────────────────────────────────────────────

    public UsuarioResponse crearUsuario(CrearUsuarioRequest request) {
        if (usuarioRepository.existePorEmail(request.email())) {
            throw new ReparaYaException.DuplicadoException(
                    "Ya existe un usuario con el email " + request.email());
        }
        if (usuarioRepository.existePorKeycloakId(request.keycloakId())) {
            throw new ReparaYaException.DuplicadoException(
                    "Ya existe un usuario con ese keycloakId");
        }

        Usuario usuario = Usuario.crear(
                request.nombre(), request.email(),
                request.keycloakId(), request.rol()
        );

        Usuario guardado = usuarioRepository.guardar(usuario);
        log.info("Usuario creado: {} ({})", guardado.getNombre(), guardado.getId());
        return usuarioMapper.toResponse(guardado);
    }

    // ── Consultas ─────────────────────────────────────────────

    public UsuarioResponse obtenerPorId(UUID id) {
        return usuarioRepository.buscarPorId(id)
                .map(usuarioMapper::toResponse)
                .orElseThrow(() -> new ReparaYaException
                        .RecursoNoEncontradoException("Usuario", id));
    }

    public UsuarioResponse obtenerPorKeycloakId(String keycloakId) {
        return usuarioRepository.buscarPorKeycloakId(keycloakId)
                .map(usuarioMapper::toResponse)
                .orElseThrow(() -> new ReparaYaException
                        .RecursoNoEncontradoException("Usuario", keycloakId));
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioMapper.toResponseList(usuarioRepository.buscarTodos());
    }

    public List<UsuarioResumenResponse> listarPorRol(RolEnum rol) {
        return usuarioMapper.toResumenList(usuarioRepository.buscarPorRol(rol));
    }

    // ── Actualizar ────────────────────────────────────────────

    public UsuarioResponse actualizarNombre(UUID id, ActualizarUsuarioRequest request) {
        Usuario usuario = buscarOFallar(id);
        usuario.actualizarNombre(request.nombre());
        return usuarioMapper.toResponse(usuarioRepository.guardar(usuario));
    }

    public UsuarioResponse cambiarRol(UUID id, CambiarRolRequest request) {
        Usuario usuario = buscarOFallar(id);
        usuario.cambiarRol(request.rol());
        log.info("Rol de {} cambiado a {}", usuario.getNombre(), request.rol());
        return usuarioMapper.toResponse(usuarioRepository.guardar(usuario));
    }

    public UsuarioResponse cambiarEstado(UUID id, CambiarEstadoRequest request) {
        Usuario usuario = buscarOFallar(id);
        switch (request.estado()) {
            case ACTIVO     -> usuario.activar();
            case INACTIVO   -> usuario.desactivar();
            case SUSPENDIDO -> usuario.suspender();
        }
        log.info("Estado de {} cambiado a {}", usuario.getNombre(), request.estado());
        return usuarioMapper.toResponse(usuarioRepository.guardar(usuario));
    }

    // ── Registro de acceso (llamado al login) ─────────────────

    public void registrarAcceso(String keycloakId) {
        usuarioRepository.buscarPorKeycloakId(keycloakId).ifPresent(u -> {
            u.registrarAcceso();
            usuarioRepository.guardar(u);
        });
    }

    // ── Privado ───────────────────────────────────────────────

    private Usuario buscarOFallar(UUID id) {
        return usuarioRepository.buscarPorId(id)
                .orElseThrow(() -> new ReparaYaException
                        .RecursoNoEncontradoException("Usuario", id));
    }
}
