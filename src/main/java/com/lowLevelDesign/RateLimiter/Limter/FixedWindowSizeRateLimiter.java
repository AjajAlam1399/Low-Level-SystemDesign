package com.lowLevelDesign.RateLimiter.Limter;

import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class FixedWindowSizeRateLimiter extends RateLimiter {
    private final Map<String,Long> userRequestCount = new ConcurrentHashMap<>();
    private final Map<String,Long> windowStartTimes = new ConcurrentHashMap<>();

    public FixedWindowSizeRateLimiter(RateLimiterConfig rateLimiterConfig) {
        super(rateLimiterConfig, RateLimiterType.FIXED_WINDOW);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        Long currentWindow = System.currentTimeMillis()/rateLimiterConfig.getWindowInSeconds();
        userRequestCount.compute(userId,(id,count)->{
            Long lastWindow = windowStartTimes.getOrDefault(userId,currentWindow);
            if(currentWindow!=lastWindow){
                allowed.set(true);
                windowStartTimes.put(userId,currentWindow);
                return (long)1;
            }
            else if(count<rateLimiterConfig.getMaxRequests()){
                allowed.set(true);
                return count+1;
            }
            return count;
        });

        return allowed.get();
    }
}
