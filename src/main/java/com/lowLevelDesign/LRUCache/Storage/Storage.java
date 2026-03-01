package com.lowLevelDesign.LRUCache.Storage;

public interface Storage<K,V> {
    public void put(K key, V value);
    public V get(K key);
    public void remove(K key);
    public  boolean isFull();
}
