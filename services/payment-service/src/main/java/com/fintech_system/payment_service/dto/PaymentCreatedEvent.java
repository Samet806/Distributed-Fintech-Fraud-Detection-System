package com.fintech_system.payment_service.dto;

import com.fintech_system.payment_service.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentCreatedEvent {
    private Transaction transaction;
}
