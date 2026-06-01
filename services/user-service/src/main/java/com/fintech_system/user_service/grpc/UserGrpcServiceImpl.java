package com.fintech_system.user_service.grpc;

import com.fintech.user_service.grpc.*;
import com.fintech_system.user_service.model.User;
import com.fintech_system.user_service.model.Account;
import com.fintech_system.user_service.repository.UserRepository;
import com.fintech_system.user_service.repository.AccountRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class UserGrpcServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    // ===== GET USER =====
    @Override
    public void getUser(GetUserRequest request, StreamObserver<UserResponse> responseObserver) {
        log.info("🔍 gRPC: Getting user: {}", request.getUserId());

        try {
            UUID userId = UUID.fromString(request.getUserId());

            userRepository.findById(userId)
                    .map(this::convertUserToResponse)
                    .ifPresentOrElse(
                            response -> {
                                responseObserver.onNext(response);
                                responseObserver.onCompleted();
                                log.info("✅ User found: {}", userId);
                            },
                            () -> {
                                log.warn("❌ User not found: {}", userId);
                                responseObserver.onError(Status.NOT_FOUND
                                        .withDescription("User not found: " + userId)
                                        .asRuntimeException());
                            }
                    );
        } catch (IllegalArgumentException e) {
            log.error("❌ Invalid UUID format: {}", request.getUserId());
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid UUID format")
                    .asRuntimeException());
        }
    }

    // ===== GET USER HISTORY =====
    @Override
    public void getUserHistory(GetUserHistoryRequest request,
                               StreamObserver<UserHistoryResponse> responseObserver) {
        log.info("📊 gRPC: Getting user history: {}", request.getUserId());

        try {
            UUID userId = UUID.fromString(request.getUserId());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Kullanıcının hesaplarını al
            var accounts = accountRepository.findByUserUserId(userId);

            // Hesap bakiyelerinden istatistik hesapla
            var balances = accounts.stream()
                    .map(Account::getBalance)
                    .collect(Collectors.toList());

            long totalTransactions = accounts.stream()
                    .map(Account::getBalance)
                    .count();

            long daysActive = java.time.temporal.ChronoUnit.DAYS
                    .between(user.getCreatedAt(), Instant.now());

            UserHistoryResponse response = UserHistoryResponse.newBuilder()
                    .setTotalTransactions((int) totalTransactions)
                    .setAverageAmountCents(calculateAverage(accounts).scaleByPowerOfTen(2).longValue())
                    .setMaxAmountCents(findMax(accounts).scaleByPowerOfTen(2).longValue())
                    .setMinAmountCents(findMin(accounts).scaleByPowerOfTen(2).longValue())
                    .setSuccessfulTransactions((int) totalTransactions)
                    .setFailedTransactions(0)
                    .setFraudTransactions(0)
                    .setDaysActive((int) daysActive)
                    .setEmailVerified(user.getEmailVerified())
                    .setPhoneVerified(user.getPhoneVerified())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ User history retrieved");

        } catch (Exception e) {
            log.error("❌ Error getting user history: {}", e.getMessage(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== GET ACCOUNT =====
    @Override
    public void getAccount(GetAccountRequest request,
                           StreamObserver<AccountResponse> responseObserver) {
        log.info("💳 gRPC: Getting account: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());

            accountRepository.findById(accountId)
                    .map(this::convertAccountToResponse)
                    .ifPresentOrElse(
                            response -> {
                                responseObserver.onNext(response);
                                responseObserver.onCompleted();
                                log.info("✅ Account found: {}", accountId);
                            },
                            () -> {
                                log.warn("❌ Account not found: {}", accountId);
                                responseObserver.onError(Status.NOT_FOUND
                                        .withDescription("Account not found")
                                        .asRuntimeException());
                            }
                    );
        } catch (Exception e) {
            log.error("❌ Error getting account: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== GET USER ACCOUNTS =====
    @Override
    public void getUserAccounts(GetUserAccountsRequest request,
                                StreamObserver<GetUserAccountsResponse> responseObserver) {
        log.info("💰 gRPC: Getting user accounts: {}", request.getUserId());

        try {
            UUID userId = UUID.fromString(request.getUserId());
            var accounts = accountRepository.findByUserUserId(userId);

            var response = GetUserAccountsResponse.newBuilder()
                    .addAllAccounts(accounts.stream()
                            .map(this::convertAccountToResponse)
                            .collect(Collectors.toList()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ User accounts retrieved: {}", accounts.size());

        } catch (Exception e) {
            log.error("❌ Error getting user accounts: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== CHECK DAILY LIMIT =====
    @Override
    public void checkDailyLimit(CheckDailyLimitRequest request,
                                StreamObserver<CheckDailyLimitResponse> responseObserver) {
        log.info("📅 gRPC: Checking daily limit: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            // amountCents → BigDecimal TL'ye dönüştür
            BigDecimal newAmount = BigDecimal.valueOf(request.getAmountCents()).scaleByPowerOfTen(-2);
            BigDecimal spent = account.getDailySpent().add(newAmount);
            boolean allowed = spent.compareTo(account.getDailyLimit()) <= 0;
            BigDecimal remaining = account.getDailyLimit().subtract(account.getDailySpent());

            CheckDailyLimitResponse response = CheckDailyLimitResponse.newBuilder()
                    .setAllowed(allowed)
                    .setRemainingLimitCents(remaining.scaleByPowerOfTen(2).longValue())
                    .setMessage(allowed ? "Daily limit OK" : "Daily limit exceeded")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ Daily limit checked: {}", allowed);

        } catch (Exception e) {
            log.error("❌ Error checking daily limit: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== CHECK MONTHLY LIMIT =====
    @Override
    public void checkMonthlyLimit(CheckMonthlyLimitRequest request,
                                  StreamObserver<CheckMonthlyLimitResponse> responseObserver) {
        log.info("📆 gRPC: Checking monthly limit: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            BigDecimal newAmount = BigDecimal.valueOf(request.getAmountCents()).scaleByPowerOfTen(-2);
            BigDecimal spent = account.getMonthlySpent().add(newAmount);
            boolean allowed = spent.compareTo(account.getMonthlyLimit()) <= 0;
            BigDecimal remaining = account.getMonthlyLimit().subtract(account.getMonthlySpent());

            CheckMonthlyLimitResponse response = CheckMonthlyLimitResponse.newBuilder()
                    .setAllowed(allowed)
                    .setRemainingLimitCents(remaining.scaleByPowerOfTen(2).longValue())
                    .setMessage(allowed ? "Monthly limit OK" : "Monthly limit exceeded")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ Monthly limit checked: {}", allowed);

        } catch (Exception e) {
            log.error("❌ Error checking monthly limit: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== DEDUCT AMOUNT =====
    @Override
    public void deductAmount(DeductAmountRequest request,
                             StreamObserver<DeductAmountResponse> responseObserver) {
        log.info("💸 gRPC: Deducting amount from account: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            // amountCents → BigDecimal TL'ye dönüştür
            BigDecimal amount = BigDecimal.valueOf(request.getAmountCents()).scaleByPowerOfTen(-2);

            if (account.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient balance");
            }

            account.setBalance(account.getBalance().subtract(amount));
            account.setDailySpent(account.getDailySpent().add(amount));
            account.setMonthlySpent(account.getMonthlySpent().add(amount));

            Account updated = accountRepository.save(account);

            DeductAmountResponse response = DeductAmountResponse.newBuilder()
                    .setSuccess(true)
                    .setNewBalanceCents(updated.getBalance().scaleByPowerOfTen(2).longValue())
                    .setMessage("Amount deducted successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ Amount deducted: {}", amount);

        } catch (Exception e) {
            log.error("❌ Error deducting amount: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== FREEZE ACCOUNT =====
    @Override
    public void freezeAccount(FreezeAccountRequest request,
                              StreamObserver<FreezeAccountResponse> responseObserver) {
        log.warn("❄️ gRPC: Freezing account: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            account.setStatus(com.fintech_system.user_service.model.AccountStatus.FROZEN);
            Account updated = accountRepository.save(account);

            FreezeAccountResponse response = FreezeAccountResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Account frozen: " + request.getReason())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.warn("❄️ Account frozen successfully");

        } catch (Exception e) {
            log.error("❌ Error freezing account: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    // ===== CLOSE ACCOUNT =====
    @Override
    public void closeAccount(CloseAccountRequest request,
                             StreamObserver<CloseAccountResponse> responseObserver) {
        log.info("🔐 gRPC: Closing account: {}", request.getAccountId());

        try {
            UUID accountId = UUID.fromString(request.getAccountId());
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() -> new RuntimeException("Account not found"));

            account.setStatus(com.fintech_system.user_service.model.AccountStatus.CLOSED);
            Account updated = accountRepository.save(account);

            CloseAccountResponse response = CloseAccountResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Account closed successfully")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("✅ Account closed successfully");

        } catch (Exception e) {
            log.error("❌ Error closing account: {}", e.getMessage());
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }



    private UserResponse convertUserToResponse(User user) {
        return UserResponse.newBuilder()
                .setUserId(user.getUserId().toString())
                .setEmail(user.getEmail())
                .setFullName(user.getFullName())
                .setPhoneNumber(user.getPhoneNumber())
                .setEmailVerified(user.getEmailVerified())
                .setPhoneVerified(user.getPhoneVerified())
                .setStatus(user.getStatus().toString())
                .setCreatedAtUnix(user.getCreatedAt().toEpochSecond(java.time.ZoneOffset.UTC))
                .setUpdatedAtUnix(user.getUpdatedAt() != null ?
                        user.getUpdatedAt().toEpochSecond(java.time.ZoneOffset.UTC) : 0)
                .build();
    }

    private AccountResponse convertAccountToResponse(Account account) {
        return AccountResponse.newBuilder()
                .setAccountId(account.getAccountId().toString())
                .setUserId(account.getUser().getUserId().toString())
                .setAccountNumber(account.getAccountNumber())
                .setAccountType(account.getAccountType().toString())
                .setBalanceCents(account.getBalance().scaleByPowerOfTen(2).longValue())
                .setDailyLimitCents(account.getDailyLimit().scaleByPowerOfTen(2).longValue())
                .setMonthlyLimitCents(account.getMonthlyLimit().scaleByPowerOfTen(2).longValue())
                .setDailySpentCents(account.getDailySpent().scaleByPowerOfTen(2).longValue())
                .setMonthlySpentCents(account.getMonthlySpent().scaleByPowerOfTen(2).longValue())
                .setStatus(account.getStatus().toString())
                .setCurrency(account.getCurrency())
                .setCreatedAtUnix(account.getCreatedAt().toEpochSecond(java.time.ZoneOffset.UTC))
                .setUpdatedAtUnix(account.getUpdatedAt() != null ?
                        account.getUpdatedAt().toEpochSecond(java.time.ZoneOffset.UTC) : 0)
                .build();
    }

    private BigDecimal calculateAverage(java.util.List<Account> accounts) {
        if (accounts.isEmpty()) return BigDecimal.ZERO;
        return accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(accounts.size()), 2, java.math.RoundingMode.HALF_UP);
    }

    private BigDecimal findMax(java.util.List<Account> accounts) {
        return accounts.stream()
                .map(Account::getBalance)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal findMin(java.util.List<Account> accounts) {
        return accounts.stream()
                .map(Account::getBalance)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }
}