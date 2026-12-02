package com.illiatkachenko.fraud_scoring.service

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest
import com.illiatkachenko.fraud_scoring.domain.RiskRule
import com.illiatkachenko.fraud_scoring.domain.RuleResult
import com.illiatkachenko.fraud_scoring.domain.Verdict

import java.time.Instant

import spock.lang.Specification

class RiskScoringServiceSpec extends Specification {

    def "maps rule score #points to verdict #expectedVerdict and caps score at 100"() {
        given:
        def rule1 = Mock(RiskRule) {
            evaluate(_) >> new RuleResult(points, points > 0 ? 'TEST_FLAG' : null)
        }
        def service = new RiskScoringService([rule1])

        when:
        def result = service.evaluate(sampleRequest())

        then:
        result.verdict() == expectedVerdict
        result.riskScore() == expectedRiskScore

        where:
        points | expectedVerdict   | expectedRiskScore
        0      | Verdict.APPROVE   | 0
        39     | Verdict.APPROVE   | 39
        40     | Verdict.CHALLENGE | 40
        69     | Verdict.CHALLENGE | 69
        70     | Verdict.BLOCK     | 70
        100    | Verdict.BLOCK     | 100
        120    | Verdict.BLOCK     | 100
    }

    def "aggregates points from multiple rules and ignores null reasons"() {
        given:
        def rule1 = RuleResult.flagged(25, 'RULE_1')
        def rule2 = RuleResult.ok()
        def rule3 = RuleResult.flagged(45, 'RULE_3')

        def service = new RiskScoringService([
                Mock(RiskRule) { evaluate(_) >> rule1 },
                Mock(RiskRule) { evaluate(_) >> rule2 },
                Mock(RiskRule) { evaluate(_) >> rule3 }
        ])

        when:
        def result = service.evaluate(sampleRequest())
        
        then:
        result.riskScore() == 70
        result.verdict() == Verdict.BLOCK
        result.reasons() == ['RULE_1', 'RULE_3']

    }

    private static TransactionEvaluateRequest sampleRequest() {
        return new TransactionEvaluateRequest(
                'user-123',
                new BigDecimal('100.0'),
                'PLN',
                'PL',
                'PL',
                'PL',
                'merchant-123',
                Instant.now()
        )
    }

}
