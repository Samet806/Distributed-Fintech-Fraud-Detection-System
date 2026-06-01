package com.fintech_system.user_service.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest implements Serializable {

    private String email;
    private String fullName;
    private String phoneNumber;
    private String passwordHash;
}