package com.lowLevelDesign.RateLimiter.Factory;

import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.Limter.FixedWindowSizeRateLimiter;
import com.lowLevelDesign.RateLimiter.Limter.RateLimiter;
import com.lowLevelDesign.RateLimiter.Limter.SlidingWindowLogsRateLimiter;
import com.lowLevelDesign.RateLimiter.Limter.TokenBucketRateLimter;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;

public class RateLimterFactory {
    public static RateLimiter createRateLimiter(RateLimiterType rateLimiterType,RateLimiterConfig rateLimiterConfig) {
        switch (rateLimiterType) {
            case RateLimiterType.FIXED_WINDOW :
                return new FixedWindowSizeRateLimiter(rateLimiterConfig);
            case RateLimiterType.SLIDING_WINDOW_LOG:
                return new SlidingWindowLogsRateLimiter(rateLimiterConfig);
            case RateLimiterType.TOKEN_BUCKET:
                return new TokenBucketRateLimter(rateLimiterConfig);
            default:
                throw new IllegalArgumentException("no such rate limiter type");
        }
    }

}
