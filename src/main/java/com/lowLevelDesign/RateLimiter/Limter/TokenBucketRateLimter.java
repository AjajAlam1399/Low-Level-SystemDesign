package com.lowLevelDesign.RateLimiter.Limter;


import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenBucketRateLimter extends RateLimiter {
        private  final Map<String,Long> tokens = new ConcurrentHashMap<>();
        private final Map<String,Long> lastRefillTime = new ConcurrentHashMap<>();


    public TokenBucketRateLimter(RateLimiterConfig rateLimiterConfig) {
        super(rateLimiterConfig, RateLimiterType.TOKEN_BUCKET);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis();

        tokens.compute(userId,(id,availableToken)->{
            long currentToken  = refillTokens(userId,now);
            if (currentToken>0){
                allowed.set(true); // mark allowed BEFORE we decrement
                return currentToken-1; // consume 1 token
            }
            return currentToken; // remain at 0
        });
        return allowed.get();
    }

    // 0 1 2 3 4 5 6 7 8 9 10 11 12 13 14
    // free user refill rate = 60 / 10 = 6
    private long refillTokens(String userId, long now) {
        double refillRate = (double) rateLimiterConfig.getWindowInSeconds() / rateLimiterConfig.getMaxRequests();

        long lastRefill = lastRefillTime.getOrDefault(userId, now);
        long elapsedSeconds = (now - lastRefill) / 1000;
        long refillTokens = (long) (elapsedSeconds / refillRate);

        long currentTokens = tokens.getOrDefault(userId, rateLimiterConfig.getMaxRequests());
        currentTokens = Math.min(rateLimiterConfig.getMaxRequests(), currentTokens + refillTokens);
        if (refillTokens > 0) lastRefillTime.put(userId, now);

        return currentTokens;
    }
}
