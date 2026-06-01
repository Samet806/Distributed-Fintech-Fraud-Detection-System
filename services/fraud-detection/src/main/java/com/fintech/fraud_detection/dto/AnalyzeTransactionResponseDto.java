package com.fintech.fraud_detection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


// ===== RESPONSE =====

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeTransactionResponseDto {
    @JsonProperty("is_approved")
    private Boolean isApproved;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("risk_score")
    private Double riskScore;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("triggered_rules")
    private List<String> triggeredRules;
}