package com.illiatkachenko.fraud_scoring.service;

import java.util.*;

import org.springframework.stereotype.Service;

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateResponse;
import com.illiatkachenko.fraud_scoring.domain.RiskRule;
import com.illiatkachenko.fraud_scoring.domain.RuleResult;
import com.illiatkachenko.fraud_scoring.domain.Verdict;
import com.illiatkachenko.fraud_scoring.repository.RiskAuditRepository;


/**
 * Aggregates risk points across all registered {@link RiskRule} beans, determines the final
 * {@link Verdict}, and persists an audit record for every evaluation.
 */
@Service 
public class RiskScoringService{

    private final List<RiskRule> rules;
    private final RiskAuditRepository riskAuditRepository;

    public RiskScoringService(List<RiskRule> rules, RiskAuditRepository riskAuditRepository) {
        this.rules = rules;
        this.riskAuditRepository = riskAuditRepository;
    }

    /**
     * Evaluates all rules, clamps the score to {@code 0..100}, maps the score to a verdict
     * ({@code >= 70} BLOCK, {@code >= 40} CHALLENGE, otherwise APPROVE), and logs the result.
     */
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
        TransactionEvaluateResponse response =  new TransactionEvaluateResponse(verdict, riskScore, reasons);
        riskAuditRepository.save(transaction, response);
        return response;
    }

    
}
