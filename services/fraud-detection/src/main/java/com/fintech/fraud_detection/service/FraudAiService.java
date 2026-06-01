package com.fintech.fraud_detection.service;

import com.fintech.fraud_detection.grpc.*;
import com.fintech.fraud_detection.model.Fraud;
import com.fintech.fraud_detection.repository.FraudRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudAiService {

    private final RestTemplate restTemplate;
    private final FraudRepository fraudRepository;

    @Value("${fraud-detection.ai-service.url:http://localhost:8000}")
    private String aiServiceUrl;

    public AnalyzeTransactionResponse analyze(AnalyzeTransactionRequest request,
                                              UserHistoryResponse userHistory,
                                              AccountResponse account,
                                              CheckDailyLimitResponse dailyCheck) {

        log.info("🤖 Analyzing with AI Service: {}", request.getTransactionId());

        // AI Service'e çağrı yap
        Map<String, Object> aiResult = callAiService(request);

        Boolean isApproved = (Boolean) aiResult.getOrDefault("is_approved", false);
        Double riskScore = aiResult.get("risk_score") != null ?
                ((Number) aiResult.get("risk_score")).doubleValue() : 0.0;
        String riskLevel = (String) aiResult.getOrDefault("risk_level", "UNKNOWN");
        String reason = (String) aiResult.getOrDefault("reason", "No reason provided");
        List<String> triggeredRules = (List<String>) aiResult.getOrDefault("triggered_rules", List.of());

        // DB'ye kaydet
        saveFraudResult(request, isApproved, riskScore, riskLevel, reason);

        // Response oluştur
        return AnalyzeTransactionResponse.newBuilder()
                .setIsApproved(isApproved)
                .setReason(reason)
                .setRiskScore(riskScore)
                .setRiskLevel(riskLevel)
                .addAllTriggeredRules(triggeredRules)
                .build();
    }

    private Map<String, Object> callAiService(AnalyzeTransactionRequest request) {
        log.info("📤 Calling AI Service REST API...");

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("transaction_id", request.getTransactionId());
        requestBody.put("user_id", request.getUserId());
        requestBody.put("account_id", request.getAccountId());
        requestBody.put("amount_cents", request.getAmountCents());
        requestBody.put("merchant_name", request.getMerchantName());
        requestBody.put("merchant_category", request.getMerchantCategory() != null ? request.getMerchantCategory() : "");
        requestBody.put("ip_address", request.getIpAddress());
        requestBody.put("device_id", request.getDeviceId() != null ? request.getDeviceId() : "");
        requestBody.put("location", request.getLocation());
        requestBody.put("currency", request.getCurrency());
        requestBody.put("timestamp_unix", request.getTimestampUnix());

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/api/v1/analyze",
                    requestBody,
                    Map.class
            );

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                log.error("❌ AI Service error: {}", response.getStatusCode());
                throw new RuntimeException("AI Service error: " + response.getStatusCode());
            }

            log.info("✅ AI Service response received");
            return response.getBody();
        } catch (Exception e) {
            log.error("❌ AI Service call failed: {}", e.getMessage(), e);
            throw new RuntimeException("AI Service call failed: " + e.getMessage(), e);
        }
    }

    private void saveFraudResult(AnalyzeTransactionRequest request, Boolean isApproved,
                                 Double riskScore, String riskLevel, String reason) {
        log.info("💾 Saving fraud result to DB...");

        try {
            Fraud fraud = Fraud.builder()
                    .transactionId(UUID.fromString(request.getTransactionId()))
                    .userId(UUID.fromString(request.getUserId()))
                    .isApproved(isApproved)
                    .riskScore(riskScore)
                    .riskLevel(riskLevel)
                    .reason(reason)
                    .build();

            fraudRepository.save(fraud);
            log.info("✅ Fraud result saved");
        } catch (Exception e) {
            log.error("❌ Failed to save fraud result: {}", e.getMessage(), e);
        }
    }
}