package com.fintech_system.user_service.dto;

import com.fintech_system.user_service.model.AccountType;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAccountRequest implements Serializable {

    private String accountNumber;
    private AccountType accountType;
    private BigDecimal balance;
    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private String currency;
}