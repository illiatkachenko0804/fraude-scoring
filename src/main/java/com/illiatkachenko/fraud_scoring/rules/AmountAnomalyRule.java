package com.illiatkachenko.fraud_scoring.rules;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;
import com.illiatkachenko.fraud_scoring.repository.RiskAuditRepository;

/**
 * Flags transactions that deviate sharply from the user's historical average in the same currency
 * ({@code >= 3x} for high anomaly, {@code >= 10x} for extreme anomaly), or {@code > 5000} for new users.
 */
@Component
public class AmountAnomalyRule implements RiskRule {

    private final RiskAuditRepository riskAuditRepository;

    public AmountAnomalyRule(RiskAuditRepository riskAuditRepository) {
        this.riskAuditRepository = riskAuditRepository;
    }

    @Override
    public RuleResult evaluate(TransactionEvaluateRequest transaction) {

        String userId = transaction.userId();
        String currency = transaction.currency();

        Optional<BigDecimal> avg = riskAuditRepository.findAverageAmount(userId, currency);

        if (avg.isEmpty()) {
            if (transaction.amount().compareTo(new BigDecimal("5000")) > 0) {
                return RuleResult.flagged(50, "EXTREME_AMOUNT_ANOMALY");
            }
            return RuleResult.ok();
        }

        BigDecimal average = avg.get();
        BigDecimal highThreshold = average.multiply(new BigDecimal("3"));
        BigDecimal extremeThreshold = average.multiply(new BigDecimal("10"));

        if (transaction.amount().compareTo(extremeThreshold) >= 0) {
            return RuleResult.flagged(50, "EXTREME_AMOUNT_ANOMALY");
        } else if (transaction.amount().compareTo(highThreshold) >= 0) {
            return RuleResult.flagged(25, "HIGH_AMOUNT_ANOMALY");
        }

        return RuleResult.ok();

    }

}
