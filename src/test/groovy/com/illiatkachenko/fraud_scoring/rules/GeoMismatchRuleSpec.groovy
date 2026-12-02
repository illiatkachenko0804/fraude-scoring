package com.illiatkachenko.fraud_scoring.rules

import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest

import java.time.Instant

import spock.lang.Specification

class GeoMismatchRuleSpec extends Specification {

    def "checks if the country of the transaction matches the country of the IP address"() {
        given:
        def rule = new GeoMismatchRule()

        when:
        def result = rule.evaluate(sampleRequest(cardCountry, ipCountry))

        then:
        result.points() == expectedPoints
        result.reason() == expectedReason

        where:
        cardCountry | ipCountry | expectedPoints   | expectedReason
        'PL'        | 'PL'      | 0                | null
        'PL'        | 'pl'      | 0                | null
        'DE'        | 'PL'      | 30               | 'GEO_MISMATCH'
    }

    private static TransactionEvaluateRequest sampleRequest(cardCountry, ipCountry) {
        return new TransactionEvaluateRequest(
                'user-123',
                new BigDecimal('100.0'),
                'PLN',
                'PL',
                ipCountry,
                cardCountry,
                'merchant-123',
                Instant.now()
        )
    }

}
