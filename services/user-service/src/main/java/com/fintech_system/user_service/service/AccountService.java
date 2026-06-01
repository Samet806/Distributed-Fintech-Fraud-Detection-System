package com.fintech_system.user_service.service;

import com.fintech_system.user_service.model.Account;
import com.fintech_system.user_service.model.AccountStatus;
import com.fintech_system.user_service.model.User;
import com.fintech_system.user_service.repository.AccountRepository;
import com.fintech_system.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class AccountService {


    private final AccountRepository accountRepository;

    private final UserRepository userRepository;


    public Account createAccount(UUID userId, Account account) {
        log.info(" Creating account for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));


        if (accountRepository.findByAccountNumber(account.getAccountNumber()).isPresent()) {
            throw new IllegalArgumentException("Account number already exists");
        }

        account.setAccountId(UUID.randomUUID());
        account.setUser(user);
        account.setStatus(AccountStatus.ACTIVE);
        account.setDailySpent(BigDecimal.ZERO);
        account.setMonthlySpent(BigDecimal.ZERO);

        return accountRepository.save(account);
    }


    public Optional<Account> getAccount(UUID accountId) {
        log.debug(" Fetching account: {}", accountId);
        return accountRepository.findById(accountId);
    }


    public List<Account> getUserAccounts(UUID userId) {
        log.debug(" Fetching all accounts for user: {}", userId);
        return accountRepository.findByUserUserId(userId);
    }


    public List<Account> getUserActiveAccounts(UUID userId) {
        log.debug(" Fetching active accounts for user: {}", userId);
        return accountRepository.findActiveAccountsByUserId(userId);
    }


    public Optional<Account> getAccountByNumber(String accountNumber) {
        log.debug(" Fetching account by number: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber);
    }


    public boolean userOwnsAccount(UUID userId, UUID accountId) {
        return accountRepository.userOwnsAccount(userId, accountId);
    }


    public boolean checkDailyLimit(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal newTotal = account.getDailySpent().add(amount);
        boolean allowed = newTotal.compareTo(account.getDailyLimit()) <= 0;

        log.debug(" Daily limit check - Current: {}, New: {}, Limit: {}, Allowed: {}",
                account.getDailySpent(), newTotal, account.getDailyLimit(), allowed);

        return allowed;
    }


    public boolean checkMonthlyLimit(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal newTotal = account.getMonthlySpent().add(amount);
        boolean allowed = newTotal.compareTo(account.getMonthlyLimit()) <= 0;

        log.debug(" Monthly limit check - Current: {}, New: {}, Limit: {}, Allowed: {}",
                account.getMonthlySpent(), newTotal, account.getMonthlyLimit(), allowed);

        return allowed;
    }


    public Account deductAmount(UUID accountId, BigDecimal amount) {
        log.info(" Deducting {} from account: {}", amount, accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Bakiye yeterli mi kontrol et
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        account.setDailySpent(account.getDailySpent().add(amount));
        account.setMonthlySpent(account.getMonthlySpent().add(amount));

        return accountRepository.save(account);
    }


    public Account addAmount(UUID accountId, BigDecimal amount) {
        log.info(" Adding {} to account: {}", amount, accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));

        return accountRepository.save(account);
    }


    public Account freezeAccount(UUID accountId) {
        log.warn(" Freezing account: {}", accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setStatus(AccountStatus.FROZEN);
        return accountRepository.save(account);
    }


    public Account closeAccount(UUID accountId) {
        log.info(" Closing account: {}", accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setStatus(AccountStatus.CLOSED);
        return accountRepository.save(account);
    }


    public void resetDailyLimits() {
        log.info(" Resetting daily limits");
        accountRepository.findAll().forEach(account -> {
            account.setDailySpent(BigDecimal.ZERO);
            accountRepository.save(account);
        });
    }


    public void resetMonthlyLimits() {
        log.info(" Resetting monthly limits");
        accountRepository.findAll().forEach(account -> {
            account.setMonthlySpent(BigDecimal.ZERO);
            accountRepository.save(account);
        });
    }


    public List<Account> getFrozenAccounts() {
        log.debug(" Fetching frozen accounts");
        return accountRepository.findFrozenAccounts();
    }
}