package com.illiatkachenko.fraud_scoring.repository;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Repository;

import com.illiatkachenko.fraud_scoring.domain.VelocityCounts;

/**
 * Tracks per-user transaction timestamps in Redis using a sliding-window Sorted Set ({@code ZSET}).
 */
@Repository 
public class VelocityRepository {

    private final StringRedisTemplate redisTemplate;

    public VelocityRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Prunes entries older than 1 hour, records this transaction using a unique UUID member
     * (preventing same-millisecond overwrites), and counts events in the last 1m and 1h windows.
     */
    public VelocityCounts recordAndCount(String userID, Instant timestamp){
        String key = "velocity:" + userID;
        long nowMs = timestamp.toEpochMilli();
        long oneMinuteAgoMs = nowMs - 60_000L;
        long oneHourAgoMs = nowMs - 3_600_000L;

        ZSetOperations<String, String> zSetOps = redisTemplate.opsForZSet();
        zSetOps.removeRangeByScore(key, 0, oneHourAgoMs - 1);
        zSetOps.add(key, UUID.randomUUID().toString(), nowMs);

        Long minuteCount = zSetOps.count(key, oneMinuteAgoMs, nowMs);
        Long hourCount = zSetOps.zCard(key);
        redisTemplate.expire(key, Duration.ofHours(1));

        return new VelocityCounts(minuteCount != null ? minuteCount : 0L, hourCount != null ? hourCount : 0L);
        
    }
    
}
