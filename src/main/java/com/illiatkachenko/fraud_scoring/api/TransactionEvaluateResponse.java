package com.illiatkachenko.fraud_scoring.api;

import java.util.List;
import com.illiatkachenko.fraud_scoring.domain.Verdict;

public record TransactionEvaluateResponse(
        Verdict verdict,
        int riskScore,
        List<String> reasons) {
}
