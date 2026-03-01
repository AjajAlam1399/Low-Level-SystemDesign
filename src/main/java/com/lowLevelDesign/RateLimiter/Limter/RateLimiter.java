package com.lowLevelDesign.RateLimiter.Limter;

import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public abstract class RateLimiter {
    protected final RateLimiterConfig rateLimiterConfig;
    protected final RateLimiterType  rateLimiterType;

    public abstract boolean allowRequest(String userId);
}
