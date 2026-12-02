package com.illiatkachenko.fraud_scoring.domain;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;

public interface RiskRule {
    RuleResult evaluate(TransactionEvaluateRequest transaction);
}
