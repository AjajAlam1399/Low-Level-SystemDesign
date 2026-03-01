package com.lowLevelDesign.LRUCache.Storage;

import java.util.HashMap;
import java.util.Map;

public class inMemoryStorage<K,V> implements Storage<K,V> {
    private final Map<K,V> map;
    private final int capacity;

    public inMemoryStorage(int capacity) {
        this.capacity = capacity;
        this.map = new HashMap<K,V>(capacity);
    }
    @Override
    public void put(K key, V value) {
        map.put(key,value);
    }

    @Override
    public V get(K key) {
       return map.get(key);
    }

    @Override
    public void remove(K key) {
        map.remove(key);
    }

    @Override
    public boolean isFull() {
        return this.capacity == map.size();
    }
}
