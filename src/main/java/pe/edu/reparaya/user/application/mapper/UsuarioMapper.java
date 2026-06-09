package pe.edu.reparaya.user.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.reparaya.user.application.dto.UserDtos.*;
import pe.edu.reparaya.user.domain.model.Usuario;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);

    List<UsuarioResponse> toResponseList(List<Usuario> usuarios);

    @Mapping(target = "activo", expression = "java(usuario.estaActivo())")
    UsuarioResumenResponse toResumen(Usuario usuario);

    List<UsuarioResumenResponse> toResumenList(List<Usuario> usuarios);
}
