package com.illiatkachenko.fraud_scoring.rules;

import org.springframework.stereotype.Component;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;
import com.illiatkachenko.fraud_scoring.domain.VelocityCounts;
import com.illiatkachenko.fraud_scoring.repository.VelocityRepository;

/**
 * Flags high-frequency transaction bursts using Redis sliding-window counts
 * ({@code > 5} in 1 minute or {@code > 20} in 1 hour).
 */
@Component
public class VelocityRule implements RiskRule {

    private final VelocityRepository velocityRepository;

    public VelocityRule(VelocityRepository velocityRepository) {
        this.velocityRepository = velocityRepository;
    }

    @Override
    public RuleResult evaluate(TransactionEvaluateRequest transaction) {
        String userId = transaction.userId();
        VelocityCounts counts = velocityRepository.recordAndCount(userId, transaction.timestamp());
        if (counts.lastMinuteCount() > 5) {
            return RuleResult.flagged(45, "HIGH_VELOCITY_1M");
        } else if (counts.lastHourCount() > 20) {
            return RuleResult.flagged(30, "HIGH_VELOCITY_1H");
        }
        return RuleResult.ok();
    }
    
}
