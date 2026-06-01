package com.fintech_system.payment_service.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentRequest {

    @NotNull(message = "User ID required")
    @JsonProperty("user_id")
    private UUID userId;

    @NotNull(message = "Account ID required")
    @JsonProperty("account_id")
    private UUID accountId;

    @NotNull(message = "Amount required")
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank(message = "Currency required")
    @Size(min = 3, max = 3)
    private String currency;

    @NotBlank(message = "Merchant name required")
    private String merchantName;

    @JsonProperty("merchant_category")
    private String merchantCategory;

    @JsonProperty("ip_address")
    private String ipAddress;

    @JsonProperty("device_id")
    private String deviceId;

    private String location;
}