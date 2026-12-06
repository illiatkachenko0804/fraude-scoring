package com.illiatkachenko.fraud_scoring.rules

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest
import com.illiatkachenko.fraud_scoring.repository.RiskAuditRepository

import java.time.Instant

import spock.lang.Specification

class AmountAnomalyRuleSpec extends Specification {

    def "flags anomalous transaction amount #amount against average #avgAmount"() {
        given:
        def repo = Mock(RiskAuditRepository) {
            findAverageAmount('user-123', 'PLN') >> avgAmount
        }
        def rule = new AmountAnomalyRule(repo)

        when:
        def result = rule.evaluate(sampleRequest(amount))

        then:
        result.points() == expectedPoints
        result.reason() == expectedReason

        where:
        avgAmount              | amount    || expectedPoints | expectedReason
        Optional.empty()       | 5000.00G  || 0              | null
        Optional.empty()       | 5000.01G  || 50             | 'EXTREME_AMOUNT_ANOMALY'
        Optional.of(100.00G)   | 299.99G   || 0              | null
        Optional.of(100.00G)   | 300.00G   || 25             | 'HIGH_AMOUNT_ANOMALY'
        Optional.of(100.00G)   | 999.99G   || 25             | 'HIGH_AMOUNT_ANOMALY'
        Optional.of(100.00G)   | 1000.00G  || 50             | 'EXTREME_AMOUNT_ANOMALY'
    }

    private static TransactionEvaluateRequest sampleRequest(BigDecimal amount) {
        return new TransactionEvaluateRequest(
                'user-123',
                amount,
                'PLN',
                'PL',
                'PL',
                'PL',
                'merchant-999',
                Instant.now()
        )
    }
}