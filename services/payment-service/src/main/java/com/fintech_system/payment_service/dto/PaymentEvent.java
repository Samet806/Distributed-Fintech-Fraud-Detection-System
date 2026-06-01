package com.fintech_system.payment_service.dto;



import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent {

    @JsonProperty("transaction_id")
    private UUID transactionId;

    @JsonProperty("user_id")
    private UUID userId;

    @JsonProperty("account_id")
    private UUID accountId;

    @JsonProperty("amount_cents")
    private Long amountCents;

    @JsonProperty("merchant_name")
    private String merchantName;

    @JsonProperty("merchant_category")
    private String merchantCategory;

    @JsonProperty("ip_address")
    private String ipAddress;

    @JsonProperty("device_id")
    private String deviceId;

    private String location;

    private String currency;

    @JsonProperty("timestamp_unix")
    private Long timestampUnix;
}