CREATE TABLE blacklisted_merchants (
    merchant_id VARCHAR(100) PRIMARY KEY,
    reason VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE risk_audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    risk_score INT NOT NULL,
    verdict VARCHAR(20) NOT NULL,
    reasons TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_risk_audit_log_user_created ON risk_audit_log (user_id, created_at DESC);

INSERT INTO blacklisted_merchants (merchant_id, reason) VALUES
('merchant-123', 'Suspicious activity detected'),
('merchant-456', 'Fraudulent transactions reported');