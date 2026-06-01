package com.fintech_system.payment_service.kafka;


import com.fintech_system.payment_service.dto.PaymentCreatedEvent;
import com.fintech_system.payment_service.dto.PaymentEvent;
import com.fintech_system.payment_service.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentProducer {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void sendFraudCheckRequest(PaymentCreatedEvent event) {
        Transaction transaction = event.getTransaction();

        log.info("Sending fraud check request for transaction: {}", transaction.getTransactionId());

        PaymentEvent paymentEvent = PaymentEvent.builder()
                .transactionId(transaction.getTransactionId())
                .userId(transaction.getUserId())
                .accountId(transaction.getAccountId())
                .amountCents(transaction.getAmount().multiply(BigDecimal.valueOf(100)).longValue())
                .merchantName(transaction.getMerchantName())
                .merchantCategory(transaction.getMerchantCategory())
                .ipAddress(transaction.getIpAddress())
                .deviceId(transaction.getDeviceId())
                .location(transaction.getLocation())
                .currency(transaction.getCurrency())
                .timestampUnix(System.currentTimeMillis() / 1000)
                .build();

        CompletableFuture<SendResult<String, PaymentEvent>> future =
                kafkaTemplate.send("payment-events", transaction.getUserId().toString(), paymentEvent);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Mesaj Kafka'ya başarıyla yazıldı, offset: {}", result.getRecordMetadata().offset());
            } else {
                log.error("Kafka'ya yazılamadı! Telafi mekanizması tetiklenebilir.", ex);
            }
        });
    }
}