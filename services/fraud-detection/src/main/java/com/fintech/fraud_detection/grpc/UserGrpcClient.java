package com.fintech.fraud_detection.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class UserGrpcClient {

    @GrpcClient("user-service")
    private UserClientServiceGrpc.UserClientServiceBlockingStub stub;

    public UserResponse getUser(String userId) {
        return stub.getUser(
                GetUserRequest.newBuilder()
                        .setUserId(userId)
                        .build()
        );
    }

    public UserHistoryResponse getUserHistory(String userId) {
        return stub.getUserHistory(
                GetUserHistoryRequest.newBuilder()
                        .setUserId(userId)
                        .build()
        );
    }

    public AccountResponse getAccount(String accountId) {
        return stub.getAccount(
                GetAccountRequest.newBuilder()
                        .setAccountId(accountId)
                        .build()
        );
    }

    public GetUserAccountsResponse getUserAccounts(String userId) {
        return stub.getUserAccounts(
                GetUserAccountsRequest.newBuilder()
                        .setUserId(userId)
                        .build()
        );
    }

    public CheckDailyLimitResponse checkDailyLimit(String accountId, long amountCents) {
        return stub.checkDailyLimit(
                CheckDailyLimitRequest.newBuilder()
                        .setAccountId(accountId)
                        .setAmountCents(amountCents)
                        .build()
        );
    }

    public CheckMonthlyLimitResponse checkMonthlyLimit(String accountId, long amountCents) {
        return stub.checkMonthlyLimit(
                CheckMonthlyLimitRequest.newBuilder()
                        .setAccountId(accountId)
                        .setAmountCents(amountCents)
                        .build()
        );
    }
}