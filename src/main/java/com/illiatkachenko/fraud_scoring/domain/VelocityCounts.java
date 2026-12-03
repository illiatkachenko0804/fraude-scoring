package com.illiatkachenko.fraud_scoring.domain;

public record VelocityCounts(
    long lastMinuteCount,
    long lastHourCount
) {
    
}
