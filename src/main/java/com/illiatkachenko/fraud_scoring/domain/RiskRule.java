package com.illiatkachenko.fraud_scoring.domain;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;

/**
 * Strategy contract for an individual fraud detection rule.
 * Spring discovers all {@code @Component} implementations and injects them into {@code RiskScoringService}.
 */
public interface RiskRule {
    /**
     * Evaluates a single transaction against this rule.
     *
     * @param transaction validated incoming transaction payload
     * @return risk points and an optional reason code, or {@link RuleResult#ok()} if passed
     */
    RuleResult evaluate(TransactionEvaluateRequest transaction);
}
