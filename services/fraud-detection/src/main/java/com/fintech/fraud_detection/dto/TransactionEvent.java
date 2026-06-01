package com.fintech.fraud_detection.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TransactionEvent {

    private UUID transactionId;
    private UUID userId;
    private BigDecimal amount;
    private String merchantName;
    private String location;
    private LocalDateTime timestamp;
}
