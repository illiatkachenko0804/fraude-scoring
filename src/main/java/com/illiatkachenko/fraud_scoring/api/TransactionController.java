package com.illiatkachenko.fraud_scoring.api;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.illiatkachenko.fraud_scoring.domain.Verdict;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    @PostMapping("/evaluate")
    public TransactionEvaluateResponse evaluateTransaction(@Valid @RequestBody TransactionEvaluateRequest request) {
        return new TransactionEvaluateResponse(Verdict.APPROVE, 0, List.of());
    }
}
