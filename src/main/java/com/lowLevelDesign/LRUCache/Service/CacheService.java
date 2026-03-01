package com.lowLevelDesign.LRUCache.Service;

import com.lowLevelDesign.LRUCache.EvectionStrategy.EvectionStrategy;
import com.lowLevelDesign.LRUCache.Storage.Storage;

public class CacheService<K,V> {
    private final EvectionStrategy<K,V> evectionStrategy;
    private final Storage<K,V> storage;

    public CacheService(EvectionStrategy<K,V> evectionStrategy, Storage<K,V> storage) {
        this.evectionStrategy = evectionStrategy;
        this.storage = storage;
    }
    public void put(K key, V value) {
        if(storage.isFull()){
            K keyRemoved = (K) evectionStrategy.evict();
            storage.remove(keyRemoved);
        }
        storage.put(key, value);
        evectionStrategy.hasAccessed(key);
    }
    public V get(K key) {
        V currentAccessedKey = (V) storage.get(key);
        evectionStrategy.hasAccessed((K) currentAccessedKey);
        return currentAccessedKey;
    }
}
