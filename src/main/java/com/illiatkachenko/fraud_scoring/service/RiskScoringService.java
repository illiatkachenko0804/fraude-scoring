package com.illiatkachenko.fraud_scoring.service;

import java.util.*;

import org.springframework.stereotype.Service;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateResponse;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;
import com.illiatkachenko.fraud_scoring.domain.Verdict;

@Service 
public class RiskScoringService{

    private final List<RiskRule> rules;

    public RiskScoringService(List<RiskRule> rules) {
        this.rules = rules;
    }

    public TransactionEvaluateResponse evaluate(TransactionEvaluateRequest transaction) {
        int totalScore = 0;
        List<String> reasons = new ArrayList<>();

        for (RiskRule rule : rules) {
            RuleResult result = rule.evaluate(transaction);
            totalScore += result.points();
            if (result.reason() != null && !result.reason().isBlank()) {
                reasons.add(result.reason());
            }
        }

        int riskScore = Math.min(Math.max(totalScore, 0), 100);
        Verdict verdict = riskScore >= 70 ? Verdict.BLOCK : riskScore >= 40 ? Verdict.CHALLENGE : Verdict.APPROVE;
        return new TransactionEvaluateResponse(verdict, riskScore, reasons);
    }

    
}
