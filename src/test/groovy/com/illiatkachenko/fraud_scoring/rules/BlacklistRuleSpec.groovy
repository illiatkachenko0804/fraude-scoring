package com.illiatkachenko.fraud_scoring.rules

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest
import com.illiatkachenko.fraud_scoring.repository.BlacklistRepository

import java.time.Instant

import spock.lang.Specification

class BlacklistRuleSpec extends Specification {

    def "checks if the #merchantId is blacklisted"() {
        given:
        def repo = Mock(BlacklistRepository) {
            findReasonByMerchantId(merchantId) >> dbReturn
        }
        def rule = new BlacklistRule(repo)

        when:
        def result = rule.evaluate(sampleRequest(merchantId))

        then:
        result.points() == expectedPoints
        result.reason() == expectedReason

        where:
        merchantId     | dbReturn                                        | expectedPoints | expectedReason
        'merchant-123' | Optional.of('Suspicious activity detected')     | 80             | 'BLACKLISTED_MERCHANT'
        'merchant-456' | Optional.of('Fraudulent transactions reported') | 80             | 'BLACKLISTED_MERCHANT'
        'merchant-789' | Optional.empty()                                | 0              | null
    }

    private static TransactionEvaluateRequest sampleRequest(merchantId) {
        return new TransactionEvaluateRequest(
                'user-123',
                new BigDecimal('100.0'),
                'PLN',
                'PL',
                'PL',
                'PL',
                merchantId,
                Instant.now()
        )
    }

}
