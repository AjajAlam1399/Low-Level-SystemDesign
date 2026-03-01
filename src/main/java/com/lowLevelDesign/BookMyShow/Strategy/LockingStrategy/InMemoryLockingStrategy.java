package com.lowLevelDesign.BookMyShow.Strategy.LockingStrategy;

import java.util.Map;
import java.util.concurrent.*;

public class InMemoryLockingStrategy implements LockingStrategy{
    public static class Expiry{
        private final String owner;
        private final long expireTime;
        public Expiry(String owner,long expireTime){
            this.owner = owner;
            this.expireTime = expireTime;
        }
    }
    private final Map<String,Expiry> lockingMap = new ConcurrentHashMap<>();
    private final ScheduledExecutorService executor= Executors.newSingleThreadScheduledExecutor();

    public InMemoryLockingStrategy(){
        executor.scheduleAtFixedRate(this::removeExpiryKey,1,1,TimeUnit.MINUTES);
    }

    private void removeExpiryKey(){
        lockingMap.entrySet().removeIf(entry->entry.getValue().expireTime<System.currentTimeMillis());
    }

    @Override
    public boolean tryLock(String key, String UserId, long ttlMs) {
        long currentTime = System.currentTimeMillis()+ttlMs;
        Expiry currentExpriry = new Expiry(UserId,currentTime);
        return lockingMap.compute(key, (id, expiry) -> (expiry == null || expiry.expireTime < System.currentTimeMillis()) ? currentExpriry : expiry) == currentExpriry;
    }

    @Override
    public void unlock(String key) {
        lockingMap.remove(key);
    }

    @Override
    public boolean isLockExpired(String key) {
        return lockingMap.get(key)!=null && lockingMap.get(key).expireTime < System.currentTimeMillis();
    }

    @Override
    public boolean isLockedBy(String key, String UserId) {
        return  lockingMap.get(key)!=null && lockingMap.get(key).owner.equals(UserId);
    }
}
