package com.illiatkachenko.fraud_scoring.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.illiatkachenko.fraud_scoring.repository.RiskAuditRepository;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


/**
 * REST endpoint for querying a user's historical risk evaluations.
 */
@RestController 
@RequestMapping("/api/v1/users")
public class UserRiskHistoryController {
    private final RiskAuditRepository riskAuditRepository;

    public UserRiskHistoryController(RiskAuditRepository riskAuditRepository) {
        this.riskAuditRepository = riskAuditRepository;
    }

    @GetMapping("/{userId}/risk-history")
    public List<RiskHistoryItem> getMethodName(@PathVariable("userId") String userId) {
        return riskAuditRepository.findByUserId(userId);
    }
    
}
