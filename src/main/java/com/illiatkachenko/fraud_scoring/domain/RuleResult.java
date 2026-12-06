package com.illiatkachenko.fraud_scoring.domain;

/**
 * Result produced by a single {@link RiskRule} evaluation.
 */
public record RuleResult(
        int points,
        String reason) {

            /** Returns a passing result contributing zero risk points. */
            public static RuleResult ok() {
                return new RuleResult(0, null);
            }

            /** Returns a flagged result with the given risk points and reason code. */
            public static RuleResult flagged(int points, String reason) {
                return new RuleResult(points, reason);
            }
}
