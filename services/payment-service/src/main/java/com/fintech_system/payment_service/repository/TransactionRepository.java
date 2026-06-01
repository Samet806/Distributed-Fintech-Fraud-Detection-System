package com.fintech_system.payment_service.repository;

import com.fintech_system.payment_service.model.Transaction;
import com.fintech_system.payment_service.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByUserId(UUID userId);

    List<Transaction> findByStatus(TransactionStatus status);

    List<Transaction> findByUserIdOrderByCreatedAtDesc(UUID userId);

}
