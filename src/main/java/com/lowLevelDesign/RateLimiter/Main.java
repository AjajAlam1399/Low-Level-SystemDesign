package com.lowLevelDesign.RateLimiter;

import com.lowLevelDesign.RateLimiter.EnumType.UserTire;
import com.lowLevelDesign.RateLimiter.model.RateLimiterConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;


public class Main {
    public static void main(String[] args) {
        User user1= new User("abc",User_TIRE.FREE);
        RateLimitingService rateLimitingService = new RateLimitingService();

        for(int i=0;i<20;i++){
            boolean isAllowed = rateLimitingService.isAllowed(user1);
            if(isAllowed){
                System.out.println(user1.getId()+" is Allowed to make Request");
            }
            else{
                System.out.println(user1.getId()+" is NOT Allowed");
            }
            try{
                Thread.sleep(1500);
            }catch (InterruptedException e){

            }
        }
    }
}

enum User_TIRE {
    FREE,
    PREMIUM
}
enum RATE_LIMITER_TYPE{
    TOKEN_BUCKET,
    FIXED_WINDOW_SIZE,
    SLIDING_WINDOW_LOG,
    SLIDING_WINDOW_COUNTER,
    LEAKING_BUCKET
}

@AllArgsConstructor
@Getter
class User{
    private String id;
    private User_TIRE tire;
}

@AllArgsConstructor
@Getter
class RateLimitterConfig{
    private long noOfRequests;
    private long durationInseconds;
}

@AllArgsConstructor
@Getter
abstract class RateLimiterStrategy{
    protected final RateLimiterConfig rateLimiterConfig;
    public abstract boolean isAllowed(User user);
}

class TokenBucketRateLimiter extends RateLimiterStrategy{
    private Map<String,Long> tokenBucketMap = new ConcurrentHashMap<>();
    private Map<String,Long>lastRequest = new ConcurrentHashMap<>();
    public TokenBucketRateLimiter(RateLimiterConfig rateLimiterConfig){
        super(rateLimiterConfig);
    }
    @Override
    public boolean isAllowed(User user) {
        AtomicBoolean isAllowed = new AtomicBoolean(false);
        tokenBucketMap. compute(user.getId(),(id,cnt)->{
            long getToken = computeToken(user.getId());
            if(getToken>0){
                isAllowed.set(true);
                return getToken-1;
            }
            return cnt;
        });
        return isAllowed.get();
    }

    private long computeToken(String userId){
        long currentTime = System.currentTimeMillis();
        long rateofTokenFilling = rateLimiterConfig.getWindowInSeconds()/rateLimiterConfig.getMaxRequests();
        long lastRequestTime = lastRequest.getOrDefault(userId,currentTime);
        long noOfNewTokens = rateofTokenFilling*(currentTime-lastRequestTime);
        long totalToken = Math.min(tokenBucketMap.getOrDefault(userId,rateLimiterConfig.getMaxRequests())+noOfNewTokens,rateLimiterConfig.getMaxRequests());
        if(totalToken>0){
            lastRequest.put(userId,currentTime);
        }
        return totalToken;
    }
}

class FixedWindowRateLimiter extends RateLimiterStrategy{
    Map<String , Long> RequestCnt = new ConcurrentHashMap<>();
    Map<String,Long> windowStartTime = new ConcurrentHashMap<>();
    public FixedWindowRateLimiter(RateLimiterConfig rateLimiterConfig){
        super(rateLimiterConfig);
    }

    @Override
    public boolean isAllowed(User user) {
        AtomicBoolean isAllowed = new AtomicBoolean(false);
        long currentWindow = System.currentTimeMillis()/rateLimiterConfig.getWindowInSeconds();
        RequestCnt.compute(user.getId(),(id,cnt)->{
            long lastWindow =  windowStartTime.getOrDefault(user.getId(),System.currentTimeMillis())/rateLimiterConfig.getWindowInSeconds();
            if(currentWindow!=lastWindow || cnt==null){
                isAllowed.set(true);
                windowStartTime.put(user.getId(),System.currentTimeMillis());
                return (long)1;
            }
            else if (cnt<rateLimiterConfig.getMaxRequests()){
                isAllowed.set(true);
                return cnt+1;
            }
            return cnt;
        });

        return isAllowed.get();
    }
}

class SlidingWindowRateLimiter extends RateLimiterStrategy{
    Map<String , ArrayDeque<Long>> reqeustLogs = new ConcurrentHashMap<>();
    public SlidingWindowRateLimiter(RateLimiterConfig rateLimiterConfig){
        super(rateLimiterConfig);
    }

    @Override
    public boolean isAllowed(User user) {
        AtomicBoolean isAllowed = new AtomicBoolean(false);
        reqeustLogs.compute(user.getId(),(id,log)->{
            if(log==null){
                log=new ArrayDeque<>();
            }
            while(!log.isEmpty() && log.peekFirst()<System.currentTimeMillis()-rateLimiterConfig.getWindowInSeconds()){
                log.pollFirst();
            }
            if(log.size()<rateLimiterConfig.getMaxRequests()){
                isAllowed.set(true);
                log.offerLast(System.currentTimeMillis());
            }
            return log;
        });
        return isAllowed.get();
    }
}

class SlidingWindowCounterRateLimiter extends RateLimiterStrategy{

    @Getter
    @Setter
    private class WindowCounter{
        private long previousCounter;
        private long currentCounter;
        private long windowStartTime;

        public WindowCounter(){
            previousCounter=0;
            currentCounter=0;
            windowStartTime=0;
        }
    }

    private final Map<String,WindowCounter> counterMap = new ConcurrentHashMap<>();

    public SlidingWindowCounterRateLimiter(RateLimiterConfig rateLimiterConfig){
        super(rateLimiterConfig);
    }

    @Override
    public boolean isAllowed(User user) {
        AtomicBoolean isAllowed = new AtomicBoolean(false);
        long now =  System.currentTimeMillis();
        long windowMills = rateLimiterConfig.getWindowInSeconds()*1000;
        counterMap.compute(user.getId(),(id,counter)->{
            if(counter==null){
                counter=new WindowCounter();
            }
            synchronized (counter) {
                if(counter.getWindowStartTime()==0){
                    counter.setWindowStartTime(now);
                }
                long timeElapsed = now-counter.getWindowStartTime();

                if (timeElapsed >= windowMills) {

                    // if more than 1 full window passed → reset completely
                    if (timeElapsed >= 2 * windowMills) {
                        counter.setPreviousCounter(0);
                    } else {
                        counter.setPreviousCounter(counter.getCurrentCounter());
                    }

                    counter.setCurrentCounter(0);
                    counter.setWindowStartTime(now);
                    timeElapsed = 0;
                }
                double prevCounterRatio = (double) (windowMills-timeElapsed)/windowMills;
                double approxNoOfRequest = counter.getCurrentCounter()+ counter.getPreviousCounter()*prevCounterRatio;

                if(approxNoOfRequest<rateLimiterConfig.getMaxRequests()){
                    isAllowed.set(true);
                    counter.setCurrentCounter(counter.getCurrentCounter()+1);
                }
                return counter;
            }
        });
        return isAllowed.get();
    }
}

class LeakingBucketRateLimiter extends RateLimiterStrategy{
    @Getter
    @Setter
    private class LeakingBucket{
        private long lastRequestTime;
        private long waterLevel;
        public LeakingBucket(){
            lastRequestTime=0;
            waterLevel=0;
        }
    }
    private final Map<String,LeakingBucket> bucketMap = new ConcurrentHashMap<>();
    public LeakingBucketRateLimiter(RateLimiterConfig rateLimiterConfig){
        super(rateLimiterConfig);
    }

    @Override
    public boolean isAllowed(User user) {
        AtomicBoolean isAllowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis();
        long windowMills = rateLimiterConfig.getWindowInSeconds()*1000;
        bucketMap.compute(user.getId(),(id, bucket)->{
            if(bucket==null){
                bucket=new LeakingBucket();
            }
            synchronized (bucket) {
                if(bucket.getLastRequestTime()==0){
                    bucket.setLastRequestTime(now);
                }
                long timeElapsed = now-bucket.getLastRequestTime();
                double rateOfLeaking = (double)rateLimiterConfig.getMaxRequests()/windowMills;
                long amountLeak = (long)(rateOfLeaking*timeElapsed);
                bucket.setWaterLevel(Math.max(0,bucket.getWaterLevel()-amountLeak));
                bucket.setLastRequestTime(now);
                if(bucket.getWaterLevel()<rateLimiterConfig.getMaxRequests()){
                    isAllowed.set(true);
                    bucket.setWaterLevel(bucket.getWaterLevel()+1);
                }
                return bucket;
            }
        });
        return isAllowed.get();

    }
}

class RateLimitingService {
    private final Map<User_TIRE,RateLimiterStrategy> rateLimiterStrategyMap = new HashMap<>();

    public RateLimitingService(){
        rateLimiterStrategyMap.put(User_TIRE.FREE,new TokenBucketRateLimiter(new RateLimiterConfig((long)5,(long)10)));
//        rateLimiterStrategyMap.put(User_TIRE.PREMIUM,new TokenBucketRateLimiter(new RateLimiterConfig((long)10,(long)60)));
    }

    public boolean isAllowed(User user){
        RateLimiterStrategy rateLimiterStrategy = rateLimiterStrategyMap.get(user.getTire());
        return rateLimiterStrategy.isAllowed(user);
    }
}

