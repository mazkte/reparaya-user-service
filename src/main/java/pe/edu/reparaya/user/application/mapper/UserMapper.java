package pe.edu.reparaya.user.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pe.edu.reparaya.user.application.dto.SummaryUserResponse;
import pe.edu.reparaya.user.application.dto.UserResponse;
import pe.edu.reparaya.user.domain.model.User;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "isActive", expression = "java(user.isActive())")
    SummaryUserResponse toSummary(User user);

    List<SummaryUserResponse> toSummaryList(List<User> users);
}
