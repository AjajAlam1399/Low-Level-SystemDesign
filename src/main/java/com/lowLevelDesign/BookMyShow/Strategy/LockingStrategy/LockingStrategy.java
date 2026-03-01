package com.lowLevelDesign.BookMyShow.Strategy.LockingStrategy;

import com.lowLevelDesign.BookMyShow.Models.Booking;

public interface LockingStrategy {
    boolean tryLock(String key , String UserId , long ttlMs);
    void unlock(String key);
    boolean isLockExpired(String key);
    boolean isLockedBy(String key ,String UserId);
}
