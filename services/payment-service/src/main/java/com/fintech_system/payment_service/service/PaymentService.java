package com.fintech_system.payment_service.service;

import com.fintech_system.payment_service.dto.CreatePaymentRequest;
import com.fintech_system.payment_service.dto.PaymentCreatedEvent;
import com.fintech_system.payment_service.dto.PaymentResponse;
import com.fintech_system.payment_service.kafka.PaymentProducer;
import com.fintech_system.payment_service.model.Transaction;
import com.fintech_system.payment_service.model.TransactionStatus;
import com.fintech_system.payment_service.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final PaymentProducer paymentProducer;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Transaction createTransaction(CreatePaymentRequest request) {
        log.info("Creating transaction for user: {}", request.getUserId());

        Transaction transaction = Transaction.builder()
                .userId(request.getUserId())
                .accountId(request.getAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .merchantName(request.getMerchantName())
                .merchantCategory(request.getMerchantCategory())
                .ipAddress(request.getIpAddress())
                .deviceId(request.getDeviceId())
                .location(request.getLocation())
                .status(TransactionStatus.PENDING)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created and saved to context: {}", saved.getTransactionId());

        eventPublisher.publishEvent(new PaymentCreatedEvent(saved));

        return saved;
    }
    @Transactional(readOnly = true)
    public Transaction getTransaction(UUID transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));
    }

    @Transactional
    public void updateWithFraudResult(UUID transactionId, Boolean isApproved,
                                      Double riskScore, String riskLevel) {
        Transaction transaction = getTransaction(transactionId);
        transaction.setIsApproved(isApproved);
        transaction.setRiskScore(riskScore);
        transaction.setRiskLevel(riskLevel);
        transaction.setStatus(isApproved ? TransactionStatus.APPROVED : TransactionStatus.REJECTED);

        transactionRepository.save(transaction);
        log.info("Transaction updated: {}, approved: {}", transactionId, isApproved);
    }

    public PaymentResponse mapToResponse(Transaction transaction) {
        return PaymentResponse.builder()
                .transactionId(transaction.getTransactionId())
                .status(transaction.getStatus().toString())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .merchantName(transaction.getMerchantName())
                .createdAt(transaction.getCreatedAt())
                .isApproved(transaction.getIsApproved())
                .riskScore(transaction.getRiskScore())
                .riskLevel(transaction.getRiskLevel())
                .build();
    }
}