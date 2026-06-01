package com.fintech_system.payment_service.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    @JsonProperty("transaction_id")
    private UUID transactionId;

    private String status;

    private BigDecimal amount;

    private String currency;

    @JsonProperty("merchant_name")
    private String merchantName;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("is_approved")
    private Boolean isApproved;

    @JsonProperty("risk_score")
    private Double riskScore;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("fraud_reason")
    private String fraudReason;

    @JsonProperty("triggered_rules")
    private List<String> triggeredRules;
}