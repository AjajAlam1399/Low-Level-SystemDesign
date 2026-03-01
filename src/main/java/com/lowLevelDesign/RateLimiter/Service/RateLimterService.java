package com.lowLevelDesign.RateLimiter.Service;

import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.EnumType.UserTire;
import com.lowLevelDesign.RateLimiter.Factory.RateLimterFactory;
import com.lowLevelDesign.RateLimiter.Limter.RateLimiter;
import com.lowLevelDesign.RateLimiter.Limter.SlidingWindowLogsRateLimiter;
import com.lowLevelDesign.RateLimiter.Limter.TokenBucketRateLimter;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;
import com.lowLevelDesign.RateLimiter.model.User;

import java.util.HashMap;
import java.util.Map;

public class RateLimterService {
    private final Map<UserTire, RateLimiter> rateLimiterMap = new HashMap<>();

    public RateLimterService() {
        rateLimiterMap.put(
                UserTire.FREE,
                RateLimterFactory.createRateLimiter(RateLimiterType.TOKEN_BUCKET,new RateLimiterConfig((long)10,(long)60))
        );

        rateLimiterMap.put(
                UserTire.PREMIUM,
                RateLimterFactory.createRateLimiter(RateLimiterType.SLIDING_WINDOW_LOG,new RateLimiterConfig((long)100,(long)60))
        );
    }

    public  boolean alloweRequest(User user){
        RateLimiter rateLimiter = rateLimiterMap.get(user.getUserTire());
        if(rateLimiter == null){
            throw new IllegalArgumentException("No rate limiter for given userTire");
        }
        return rateLimiter.allowRequest(user.getUserId());
    }
}
