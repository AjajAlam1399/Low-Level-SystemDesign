package com.lowLevelDesign.LRUCache.EvectionStrategy;

import java.util.*;

public class LRUEvectionPolicy<K,V> implements EvectionStrategy<K,V> {
    private final Deque<K> accesOrder;
    private final Set<K>keyPresent;

    public LRUEvectionPolicy(){
        this.accesOrder = new LinkedList<>();
        this.keyPresent = new HashSet<>();
    }
    @Override
    public K evict() {
        K evictKey = accesOrder.pollFirst();
        keyPresent.remove(evictKey);
        return evictKey;
    }

    @Override
    public void hasAccessed(K key) {
        if(keyPresent.contains(key)){
            accesOrder.remove(key);
        }
        keyPresent.add(key);
        accesOrder.offerLast(key);
    }
}
