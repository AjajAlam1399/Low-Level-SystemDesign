package com.lowLevelDesign.LRUCache.EvectionStrategy;

public interface EvectionStrategy<K,V> {
    public K evict();
    public void hasAccessed(K key);
}
