package com.fintech.fraud_detection.kafka;


import com.fintech.fraud_detection.dto.PaymentEvent;
import com.fintech.fraud_detection.grpc.AnalyzeTransactionRequest;
import com.fintech.fraud_detection.grpc.AnalyzeTransactionResponse;
import com.fintech.fraud_detection.grpc.FraudDetectionServiceGrpc;
import com.fintech.fraud_detection.service.FraudService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final FraudService fraudService;

    @GrpcClient("fraud-detection-service")
    private FraudDetectionServiceGrpc.FraudDetectionServiceBlockingStub fraudStub;

    @KafkaListener(topics = "payment-events", groupId = "payment-events-group")
    public void listenPaymentEvents(PaymentEvent event) {
        log.info("📨 Received payment event: {}", event.getTransactionId());

        try {

            AnalyzeTransactionRequest request = AnalyzeTransactionRequest.newBuilder()
                    .setTransactionId(event.getTransactionId().toString())
                    .setUserId(event.getUserId().toString())
                    .setAccountId(event.getAccountId().toString())
                    .setAmountCents(event.getAmountCents())
                    .setMerchantName(event.getMerchantName())
                    .setMerchantCategory(event.getMerchantCategory() != null ? event.getMerchantCategory() : "")
                    .setIpAddress(event.getIpAddress())
                    .setDeviceId(event.getDeviceId() != null ? event.getDeviceId() : "")
                    .setLocation(event.getLocation())
                    .setCurrency(event.getCurrency())
                    .setTimestampUnix(event.getTimestampUnix())
                    .build();

            // Fraud analysis yap
            AnalyzeTransactionResponse response = fraudStub.analyzeTransaction(request);

            log.info("✅ Fraud analysis complete - Approved: {}, Risk: {}",
                    response.getIsApproved(), response.getRiskLevel());

        } catch (Exception e) {
            log.error("❌ Error processing payment event: {}", e.getMessage(), e);
        }
    }
}