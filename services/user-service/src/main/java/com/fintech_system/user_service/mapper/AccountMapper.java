package com.fintech_system.user_service.mapper;

import com.fintech_system.user_service.dto.AccountDTO;
import com.fintech_system.user_service.dto.CreateAccountRequest;
import com.fintech_system.user_service.model.Account;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Account entity and DTOs
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AccountMapper {

    // Entity to DTO
    AccountDTO toDTO(Account account);

    // DTO to Entity
    Account toEntity(AccountDTO accountDTO);

    // CreateAccountRequest to Entity
    Account toEntity(CreateAccountRequest request);
}