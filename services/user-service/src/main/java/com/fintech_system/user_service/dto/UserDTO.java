package com.fintech_system.user_service.dto;

import com.fintech_system.user_service.model.UserStatus;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO implements Serializable {

    private UUID userId;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    private List<AccountDTO> accounts;
}