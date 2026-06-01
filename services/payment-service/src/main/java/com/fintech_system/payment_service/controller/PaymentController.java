package com.fintech_system.payment_service.controller;



import com.fintech_system.payment_service.dto.CreatePaymentRequest;
import com.fintech_system.payment_service.dto.PaymentResponse;
import com.fintech_system.payment_service.model.Transaction;
import com.fintech_system.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        log.info("POST /api/v1/payment - Creating payment for user: {}", request.getUserId());

        Transaction transaction = paymentService.createTransaction(request);
        PaymentResponse response = paymentService.mapToResponse(transaction);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID transactionId) {
        log.info("GET /api/v1/payment/{} - Getting payment", transactionId);

        Transaction transaction = paymentService.getTransaction(transactionId);
        PaymentResponse response = paymentService.mapToResponse(transaction);

        return ResponseEntity.ok(response);
    }
}