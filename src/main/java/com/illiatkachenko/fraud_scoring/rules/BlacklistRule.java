package com.illiatkachenko.fraud_scoring.rules;

import org.springframework.stereotype.Component;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;
import com.illiatkachenko.fraud_scoring.repository.BlacklistRepository;

@Component 
public class BlacklistRule implements RiskRule {

    private final BlacklistRepository repo;

    public BlacklistRule(BlacklistRepository repo) {
        this.repo = repo;
    }

    @Override
    public RuleResult evaluate(TransactionEvaluateRequest transaction) {
        return repo.findReasonByMerchantId(transaction.merchantId()).isEmpty() ? RuleResult.ok() : RuleResult.flagged(80, "BLACKLISTED_MERCHANT");
    }
    
}
