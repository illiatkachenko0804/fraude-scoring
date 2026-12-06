package com.illiatkachenko.fraud_scoring.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.illiatkachenko.fraud_scoring.service.RiskScoringService;

import jakarta.validation.Valid;

/**
 * REST endpoint for real-time transaction fraud and risk evaluation.
 */
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final RiskScoringService riskScoringService;

    public TransactionController(RiskScoringService riskScoringService) {
        this.riskScoringService = riskScoringService;
    }

    @PostMapping("/evaluate")
    public TransactionEvaluateResponse evaluateTransaction(@Valid @RequestBody TransactionEvaluateRequest request) {
        return riskScoringService.evaluate(request);
    }
}
