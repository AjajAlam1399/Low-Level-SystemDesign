package com.lowLevelDesign.RateLimiter.Limter;

import com.lowLevelDesign.RateLimiter.EnumType.RateLimiterType;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SlidingWindowLogsRateLimiter  extends RateLimiter {
    private final Map<String, ArrayDeque<Long>> userLogs = new ConcurrentHashMap<>();

    public SlidingWindowLogsRateLimiter(RateLimiterConfig rateLimiterConfig) {
        super(rateLimiterConfig, RateLimiterType.SLIDING_WINDOW_LOG);
    }

    @Override
    public boolean allowRequest(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long currentTime = System.currentTimeMillis()/1000;
        userLogs.compute(userId, (id , log)->{
            if(log==null) log=new ArrayDeque();
            while(!log.isEmpty() && (currentTime-log.peekFirst())>rateLimiterConfig.getWindowInSeconds()) {
                log.poll();
            }
            if(log.size()<rateLimiterConfig.getMaxRequests()) {
                allowed.set(true);
                log.offerLast(currentTime);
            }
            return log;
        });
        return allowed.get();
    }
}
