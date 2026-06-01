package com.fintech.fraud_detection.service;


import com.fintech.fraud_detection.model.Fraud;
import com.fintech.fraud_detection.repository.FraudRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudService {

    private final FraudRepository fraudRepository;

    @Transactional
    public Fraud saveFraudResult(UUID transactionId, UUID userId, Boolean isApproved,
                                 Double riskScore, String riskLevel, String reason) {
        log.info("💾 Saving fraud result for transaction: {}", transactionId);

        Fraud fraud = Fraud.builder()
                .transactionId(transactionId)
                .userId(userId)
                .isApproved(isApproved)
                .riskScore(riskScore)
                .riskLevel(riskLevel)
                .reason(reason)
                .build();

        Fraud saved = fraudRepository.save(fraud);
        log.info("✅ Fraud result saved: {}", saved.getId());
        return saved;
    }
}