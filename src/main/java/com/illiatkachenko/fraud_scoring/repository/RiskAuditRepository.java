package com.illiatkachenko.fraud_scoring.repository;

import static com.illiatkachenko.fraud_scoring.jooq.Tables.RISK_AUDIT_LOG;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import com.illiatkachenko.fraud_scoring.api.RiskHistoryItem;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateResponse;
import com.illiatkachenko.fraud_scoring.domain.Verdict;

/**
 * Persists and queries transaction evaluation audit logs in PostgreSQL via jOOQ.
 */
@Repository
public class RiskAuditRepository {
    private final DSLContext dsl;

    public RiskAuditRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    /** Returns a user's evaluation history ordered newest-first. */
    public List<RiskHistoryItem> findByUserId(String userId) {
        return dsl.selectFrom(RISK_AUDIT_LOG)
                .where(RISK_AUDIT_LOG.USER_ID.eq(userId))
                .orderBy(RISK_AUDIT_LOG.CREATED_AT.desc())
                .fetch(r -> new RiskHistoryItem(
                        r.getId(),
                        r.getUserId(),
                        r.getAmount(),
                        r.getCurrency(),
                        r.getRiskScore(),
                        Verdict.valueOf(r.getVerdict()),
                        r.getReasons().isBlank() ? List.of() : Arrays.asList(r.getReasons().split(",")),
                        r.getCreatedAt().toInstant()));
    }

    public void save(TransactionEvaluateRequest tx, TransactionEvaluateResponse response) {
        dsl.insertInto(RISK_AUDIT_LOG)
                .set(RISK_AUDIT_LOG.USER_ID, tx.userId())
                .set(RISK_AUDIT_LOG.AMOUNT, tx.amount())
                .set(RISK_AUDIT_LOG.CURRENCY, tx.currency())
                .set(RISK_AUDIT_LOG.RISK_SCORE, response.riskScore())
                .set(RISK_AUDIT_LOG.VERDICT, response.verdict().name())
                .set(RISK_AUDIT_LOG.REASONS, String.join(",", response.reasons()))
                .execute();
    }

    /**
     * Computes the user's historical average spend in the given currency,
     * excluding previously blocked transactions so fraud attempts do not skew the baseline.
     */
    public Optional<BigDecimal> findAverageAmount(String userId, String currency) {
        return Optional.ofNullable(
                dsl.select(DSL.avg(RISK_AUDIT_LOG.AMOUNT))
                        .from(RISK_AUDIT_LOG)
                        .where(RISK_AUDIT_LOG.USER_ID.eq(userId)
                                .and(RISK_AUDIT_LOG.CURRENCY.eq(currency))
                                .and(RISK_AUDIT_LOG.VERDICT.ne(Verdict.BLOCK.name())))
                        .fetchOne(0, BigDecimal.class));
    }

}
