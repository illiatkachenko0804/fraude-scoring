package com.illiatkachenko.fraud_scoring.rules

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest
import com.illiatkachenko.fraud_scoring.repository.VelocityRepository
import com.illiatkachenko.fraud_scoring.domain.VelocityCounts


import java.time.Instant

import spock.lang.Specification

class VelocityRuleSpec extends Specification {

    def "flags high transaction velocity (1m: #minuteCount, 1h: #hourCount)"() {
        given:
        def repo = Mock(VelocityRepository) {
            recordAndCount('user-123', _) >> new VelocityCounts(minuteCount, hourCount)
        }
        def rule = new VelocityRule(repo)

        when:
        def result = rule.evaluate(sampleRequest())

        then:
        result.points() == expectedPoints
        result.reason() == expectedReason

        where:
        minuteCount | hourCount || expectedPoints | expectedReason
        1L          | 1L        || 0              | null
        5L          | 5L        || 0              | null
        6L          | 6L        || 45             | 'HIGH_VELOCITY_1M'
        2L          | 20L       || 0              | null
        2L          | 21L       || 30             | 'HIGH_VELOCITY_1H'
        6L          | 25L       || 45             | 'HIGH_VELOCITY_1M'
    }

    def private static TransactionEvaluateRequest sampleRequest() {
        return new TransactionEvaluateRequest(
                'user-123',
                new BigDecimal('100.0'),
                'PLN',
                'PL',
                'PL',
                'PL',
                'merch-123',
                Instant.now()
        )
    }

}
