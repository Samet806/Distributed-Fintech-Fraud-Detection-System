package com.fintech.fraud_detection.repository;

import com.fintech.fraud_detection.model.Fraud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FraudRepository extends JpaRepository<Fraud, UUID> {
    List<Fraud> findByTransactionId(UUID transactionId);

    List<Fraud> findByUserId(UUID userId);

    List<Fraud> findByRiskLevel(String riskLevel);
}
