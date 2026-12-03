package com.illiatkachenko.fraud_scoring.repository;

import static com.illiatkachenko.fraud_scoring.jooq.Tables.RISK_AUDIT_LOG;

import java.util.Arrays;
import java.util.List;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import com.illiatkachenko.fraud_scoring.api.RiskHistoryItem;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateRequest;
import com.illiatkachenko.fraud_scoring.api.TransactionEvaluateResponse;
import com.illiatkachenko.fraud_scoring.domain.Verdict;

@Repository
public class RiskAuditRepository {
    private final DSLContext dsl;

    public RiskAuditRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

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

}
