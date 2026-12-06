package com.illiatkachenko.fraud_scoring.rules;

import org.springframework.stereotype.Component;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;

/**
 * Flags transactions when the card issuing country does not match the request IP country (+30 points).
 */
@Component
public class GeoMismatchRule implements RiskRule {

    @Override
    public RuleResult evaluate(TransactionEvaluateRequest transaction) {
        if (!transaction.cardCountry().equalsIgnoreCase(transaction.ipCountry())) {
            return RuleResult.flagged(30, "GEO_MISMATCH");
        }
        return RuleResult.ok();
    }

}
