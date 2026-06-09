package pe.edu.reparaya.user.domain.model;

import pe.edu.reparaya.shared.exception.ReparaYaException;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad de dominio Usuario.
 * Complementa la identidad gestionada por Keycloak
 * con datos adicionales del sistema ReparaYa.
 */
public class Usuario {

    private final UUID            id;
    private String                nombre;
    private String                email;
    private String                keycloakId;
    private RolEnum               rol;
    private UsuarioEstadoEnum     estado;
    private final LocalDateTime   fechaCreacion;
    private LocalDateTime         ultimoAcceso;

    private Usuario(UUID id, String nombre, String email, String keycloakId,
                    RolEnum rol, UsuarioEstadoEnum estado,
                    LocalDateTime fechaCreacion, LocalDateTime ultimoAcceso) {
        this.id            = id;
        this.nombre        = nombre;
        this.email         = email;
        this.keycloakId    = keycloakId;
        this.rol           = rol;
        this.estado        = estado;
        this.fechaCreacion = fechaCreacion;
        this.ultimoAcceso  = ultimoAcceso;
    }

    // ── Factory methods ──────────────────────────────────────

    public static Usuario crear(String nombre, String email,
                                 String keycloakId, RolEnum rol) {
        return new Usuario(
                UUID.randomUUID(), nombre, email, keycloakId,
                rol, UsuarioEstadoEnum.ACTIVO,
                LocalDateTime.now(), null
        );
    }

    public static Usuario reconstituir(UUID id, String nombre, String email,
                                        String keycloakId, RolEnum rol,
                                        UsuarioEstadoEnum estado,
                                        LocalDateTime fechaCreacion,
                                        LocalDateTime ultimoAcceso) {
        return new Usuario(id, nombre, email, keycloakId, rol,
                           estado, fechaCreacion, ultimoAcceso);
    }

    // ── Lógica de negocio ────────────────────────────────────

    public void activar() {
        this.estado = UsuarioEstadoEnum.ACTIVO;
    }

    public void desactivar() {
        if (this.rol == RolEnum.ROLE_ADMIN) {
            throw new ReparaYaException.EstadoInvalidoException(
                    "No se puede desactivar un usuario ADMIN");
        }
        this.estado = UsuarioEstadoEnum.INACTIVO;
    }

    public void suspender() {
        this.estado = UsuarioEstadoEnum.SUSPENDIDO;
    }

    public void cambiarRol(RolEnum nuevoRol) {
        this.rol = nuevoRol;
    }

    public void registrarAcceso() {
        this.ultimoAcceso = LocalDateTime.now();
    }

    public void actualizarNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        this.nombre = nombre;
    }

    public boolean estaActivo() {
        return this.estado == UsuarioEstadoEnum.ACTIVO;
    }

    public boolean hasRol(RolEnum rol) {
        return this.rol == rol;
    }

    // ── Getters ──────────────────────────────────────────────

    public UUID              getId()           { return id; }
    public String            getNombre()       { return nombre; }
    public String            getEmail()        { return email; }
    public String            getKeycloakId()   { return keycloakId; }
    public RolEnum           getRol()          { return rol; }
    public UsuarioEstadoEnum getEstado()       { return estado; }
    public LocalDateTime     getFechaCreacion(){ return fechaCreacion; }
    public LocalDateTime     getUltimoAcceso() { return ultimoAcceso; }
}
