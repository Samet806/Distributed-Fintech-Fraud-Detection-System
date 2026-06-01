package com.fintech.fraud_detection.grpc;

import com.fintech.fraud_detection.service.FraudAiService;
import com.fintech.user_service.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;

@GrpcService
@RequiredArgsConstructor
public class FraudDetectionServiceImpl extends FraudDetectionServiceGrpc.FraudDetectionServiceImplBase {

    private final UserGrpcClient userGrpcClient;
    private final FraudAiService fraudAiService;

    @Override
    public void analyzeTransaction(AnalyzeTransactionRequest request,
                                   StreamObserver<AnalyzeTransactionResponse> responseObserver) {
        try {
            // 3 gRPC çağrısı paralel yap
            CompletableFuture<UserHistoryResponse> userHistoryFuture =
                    CompletableFuture.supplyAsync(() -> userGrpcClient.getUserHistory(request.getUserId()));

            CompletableFuture<AccountResponse> accountFuture =
                    CompletableFuture.supplyAsync(() -> userGrpcClient.getAccount(request.getAccountId()));

            CompletableFuture<CheckDailyLimitResponse> dailyCheckFuture =
                    CompletableFuture.supplyAsync(() -> userGrpcClient.checkDailyLimit(
                            request.getAccountId(),
                            request.getAmountCents()
                    ));

            // Hepsini bekle
            CompletableFuture.allOf(userHistoryFuture, accountFuture, dailyCheckFuture).join();

            UserHistoryResponse userHistory = userHistoryFuture.join();
            AccountResponse account = accountFuture.join();
            CheckDailyLimitResponse dailyCheck = dailyCheckFuture.join();

            // Fraud analizi yap
            AnalyzeTransactionResponse response = fraudAiService.analyze(
                    request, userHistory, account, dailyCheck
            );

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Fraud analysis failed: " + e.getMessage())
                            .asException()
            );
        }
    }
}