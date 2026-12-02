package com.illiatkachenko.fraud_scoring.api;

import java.math.BigDecimal;
import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransactionEvaluateRequest(
        @NotBlank String userId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotBlank String merchantCountry,
        @NotBlank String ipCountry,
        @NotBlank String cardCountry,
        @NotBlank String merchantId,
        @NotNull Instant timestamp) {
}
