package com.fintech_system.user_service.controller;


import com.fintech_system.user_service.dto.AccountDTO;
import com.fintech_system.user_service.dto.CreateAccountRequest;
import com.fintech_system.user_service.mapper.AccountMapper;
import com.fintech_system.user_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {


    private final AccountService accountService;


    private final AccountMapper accountMapper;

    /**
     * Hesap oluştur
     */
    @PostMapping("/users/{userId}")
    public ResponseEntity<AccountDTO> createAccount(
            @PathVariable UUID userId,
            @RequestBody CreateAccountRequest request) {
        log.info("Creating account for user: {}", userId);
        var account = accountService.createAccount(userId, accountMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountMapper.toDTO(account));
    }

    /**
     * Hesap getir
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable UUID accountId) {
        log.info("💳 Fetching account: {}", accountId);
        var account = accountService.getAccount(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return ResponseEntity.ok(accountMapper.toDTO(account));
    }

    /**
     * Kullanıcının tüm hesaplarını getir
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<AccountDTO>> getUserAccounts(@PathVariable UUID userId) {
        log.info("💳 Fetching accounts for user: {}", userId);
        var accounts = accountService.getUserAccounts(userId);
        var dtos = accounts.stream()
                .map(accountMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Kullanıcının aktif hesaplarını getir
     */
    @GetMapping("/users/{userId}/active")
    public ResponseEntity<List<AccountDTO>> getUserActiveAccounts(@PathVariable UUID userId) {
        log.info("💳 Fetching active accounts for user: {}", userId);
        var accounts = accountService.getUserActiveAccounts(userId);
        var dtos = accounts.stream()
                .map(accountMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Hesabı dondur
     */
    @PostMapping("/{accountId}/freeze")
    public ResponseEntity<AccountDTO> freezeAccount(@PathVariable UUID accountId) {
        log.warn("❄️ Freezing account: {}", accountId);
        var account = accountService.freezeAccount(accountId);
        return ResponseEntity.ok(accountMapper.toDTO(account));
    }

    /**
     * Hesabı kapat
     */
    @PostMapping("/{accountId}/close")
    public ResponseEntity<AccountDTO> closeAccount(@PathVariable UUID accountId) {
        log.info("🔒 Closing account: {}", accountId);
        var account = accountService.closeAccount(accountId);
        return ResponseEntity.ok(accountMapper.toDTO(account));
    }

    /**
     * Dondurulmuş hesapları getir
     */
    @GetMapping("/frozen")
    public ResponseEntity<List<AccountDTO>> getFrozenAccounts() {
        log.debug("❄️ Fetching frozen accounts");
        var accounts = accountService.getFrozenAccounts();
        var dtos = accounts.stream()
                .map(accountMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Exception handling
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleException(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(e.getMessage());
    }
}