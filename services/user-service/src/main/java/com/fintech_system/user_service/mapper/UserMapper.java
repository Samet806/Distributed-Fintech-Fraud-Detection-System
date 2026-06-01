package com.fintech_system.user_service.mapper;

import com.fintech_system.user_service.dto.CreateUserRequest;
import com.fintech_system.user_service.dto.UpdateUserRequest;
import com.fintech_system.user_service.dto.UserDTO;
import com.fintech_system.user_service.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = AccountMapper.class
)
public interface UserMapper {


    UserDTO toDTO(User user);

    User toEntity(UserDTO userDTO);

    User toEntity(CreateUserRequest request);

    void updateEntityFromRequest(UpdateUserRequest request, @MappingTarget User user);
}