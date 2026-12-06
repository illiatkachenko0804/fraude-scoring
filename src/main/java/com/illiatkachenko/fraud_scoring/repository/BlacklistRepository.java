package com.illiatkachenko.fraud_scoring.repository;

import java.util.Optional;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import static com.illiatkachenko.fraud_scoring.jooq.Tables.BLACKLISTED_MERCHANTS;

/**
 * Queries sanctioned and high-risk merchants stored in PostgreSQL via jOOQ.
 */
@Repository 
public class BlacklistRepository {
    private final DSLContext dsl;

    public BlacklistRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<String> findReasonByMerchantId(String merchantId) {
        return dsl.select(BLACKLISTED_MERCHANTS.REASON)
                .from(BLACKLISTED_MERCHANTS)
                .where(BLACKLISTED_MERCHANTS.MERCHANT_ID.eq(merchantId))
                .fetchOptional(BLACKLISTED_MERCHANTS.REASON);
    }


}
