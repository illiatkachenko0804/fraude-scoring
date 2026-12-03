package com.illiatkachenko.fraud_scoring.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.illiatkachenko.fraud_scoring.domain.Verdict;

public record RiskHistoryItem(
    Long id,
    String userId,
    BigDecimal amount,
    String currency,
    int riskScore,
    Verdict verdict,
    List<String> reasons,
    Instant createdAt
    
) {

}
