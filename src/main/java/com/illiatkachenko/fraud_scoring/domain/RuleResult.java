package com.illiatkachenko.fraud_scoring.domain;

public record RuleResult(
        int points,
        String reason) {

            public static RuleResult ok() {
                return new RuleResult(0, null);
            }

            public static RuleResult flagged(int points, String reason) {
                return new RuleResult(points, reason);
            }
}
