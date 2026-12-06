package com.illiatkachenko.fraud_scoring

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.testcontainers.containers.GenericContainer
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import spock.lang.Specification

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class FraudScoringIntegrationSpec extends Specification {

    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer('postgres:16-alpine')

    @ServiceConnection(name = 'redis')
    static GenericContainer redis = new GenericContainer(DockerImageName.parse('redis:7-alpine'))
            .withExposedPorts(6379)

    static {
        postgres.start()
        redis.start()
    }

    @Autowired
    MockMvc mockMvc

    def "approves clean transaction and saves it to risk history"() {
        when:
        def evaluateResult = mockMvc.perform(post('/api/v1/transactions/evaluate')
                .contentType(MediaType.APPLICATION_JSON)
                .content('''
                    {
                      "userId": "user-it-1",
                      "amount": 100.00,
                      "currency": "PLN",
                      "merchantCountry": "PL",
                      "ipCountry": "PL",
                      "cardCountry": "PL",
                      "merchantId": "merchant-999",
                      "timestamp": "2026-12-06T12:00:00Z"
                    }
                '''))

        then:
        evaluateResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$.verdict').value('APPROVE'))
                .andExpect(jsonPath('$.riskScore').value(0))

        when:
        def historyResult = mockMvc.perform(get('/api/v1/users/user-it-1/risk-history'))

        then:
        historyResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$[0].userId').value('user-it-1'))
                .andExpect(jsonPath('$[0].verdict').value('APPROVE'))
    }

    def "blocks blacklisted merchant from Flyway seed data"() {
        when:
        def evaluateResult = mockMvc.perform(post('/api/v1/transactions/evaluate')
                .contentType(MediaType.APPLICATION_JSON)
                .content('''
                    {
                      "userId": "user-it-2",
                      "amount": 100.00,
                      "currency": "PLN",
                      "merchantCountry": "PL",
                      "ipCountry": "PL",
                      "cardCountry": "PL",
                      "merchantId": "merchant-123",
                      "timestamp": "2026-12-06T12:00:00Z"
                    }
                '''))

        then:
        evaluateResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$.verdict').value('BLOCK'))
                .andExpect(jsonPath('$.riskScore').value(80))

        when:
        def historyResult = mockMvc.perform(get('/api/v1/users/user-it-2/risk-history'))

        then:
        historyResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$[0].userId').value('user-it-2'))
                .andExpect(jsonPath('$[0].verdict').value('BLOCK'))
                .andExpect(jsonPath('$[0].reasons[0]').value('BLACKLISTED_MERCHANT'))
    }

    def "challenges user exceeding 1-minute Redis velocity limit"() {
        given:
        5.times {
            mockMvc.perform(post('/api/v1/transactions/evaluate')
                    .contentType(MediaType.APPLICATION_JSON)
                    .content('''
                        {
                          "userId": "user-it-3",
                          "amount": 100.00,
                          "currency": "PLN",
                          "merchantCountry": "PL",
                          "ipCountry": "PL",
                          "cardCountry": "PL",
                          "merchantId": "merchant-999",
                          "timestamp": "2026-12-06T12:00:00Z"
                        }
                    '''))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath('$.verdict').value('APPROVE'))
        }

        when:
        def evaluateResult = mockMvc.perform(post('/api/v1/transactions/evaluate')
                .contentType(MediaType.APPLICATION_JSON)
                .content('''
                    {
                      "userId": "user-it-3",
                      "amount": 100.00,
                      "currency": "PLN",
                      "merchantCountry": "PL",
                      "ipCountry": "PL",
                      "cardCountry": "PL",
                      "merchantId": "merchant-999",
                      "timestamp": "2026-12-06T12:00:00Z"
                    }
                '''))

        then:
        evaluateResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$.verdict').value('CHALLENGE'))
                .andExpect(jsonPath('$.riskScore').value(45))

        when:
        def historyResult = mockMvc.perform(get('/api/v1/users/user-it-3/risk-history'))

        then:
        historyResult
                .andExpect(status().isOk())
                .andExpect(jsonPath('$[0].userId').value('user-it-3'))
                .andExpect(jsonPath('$[0].verdict').value('CHALLENGE'))
                .andExpect(jsonPath('$[0].reasons[0]').value('HIGH_VELOCITY_1M'))
    }

}
