package com.lowLevelDesign.LRUCache;

import com.lowLevelDesign.LRUCache.EvectionStrategy.EvectionStrategy;
import com.lowLevelDesign.LRUCache.EvectionStrategy.LRUEvectionPolicy;
import com.lowLevelDesign.LRUCache.Service.CacheService;
import com.lowLevelDesign.LRUCache.Storage.Storage;
import com.lowLevelDesign.LRUCache.Storage.inMemoryStorage;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Storage<String,Integer> storage = new inMemoryStorage<>(4);
        EvectionStrategy<String,Integer> evectionStrategy = new LRUEvectionPolicy<>();
        CacheService<String,Integer> cacheService = new CacheService<>(evectionStrategy,storage);
        cacheService.put("key1", 1);
        cacheService.put("key2", 2);
        cacheService.put("key3", 3);
        System.out.println(cacheService.get("key1"));
        cacheService.put("key4", 4);
        System.out.println(cacheService.get("key1"));
        System.out.println(cacheService.get("key4"));
    }
}


// LRU CACHE

class LRUCache {

    @Getter
    @Setter
    private class Node {
        public int val;
        public int key;
        Node prev;
        Node next;

        public Node(int key, int val) {
            this.val = val;
            this.key = key;
            prev = null;
            next = null;
        }
    }

    Map<Integer, Node> map;
    Node Head;
    Node Tail;
    int capacity;

    public LRUCache(int capacity) {
        map = new HashMap<>();
        this.capacity = capacity;
        Head = new Node(-1, -1);
        Tail = new Node(-1, -1);
        Head.next = Tail;
        Tail.prev = Head;
    }

    public int get(int key) {
        if (!map.containsKey(key)) {
            return -1;
        }
        Node node = map.get(key);
        deleteNode(node);
        insertAtHead(node);
        return node.val;
    }

    public void put(int key, int value) {
        if (map.containsKey(key)) {
            Node node = map.get(key);
            node.setVal(value);
            deleteNode(node);
            insertAtHead(node);
        } else {
            Node node;
            if (map.size() == capacity) {
                node = Tail.prev;
                deleteNode(node);
                map.remove(node.getKey());
            }
            node = new Node(key, value);
            insertAtHead(node);
            map.put(key, node);
        }
    }

    private void insertAtHead(Node node) {
        Node currHeadNext = Head.next;
        Head.next = node;
        node.prev = Head;
        node.next = currHeadNext;
        currHeadNext.prev = node;
    }

    private void deleteNode(Node node) {
        Node nodeNext = node.next;
        Node nodePrev = node.prev;

        nodePrev.next = nodeNext;
        nodeNext.prev = nodePrev;
    }

}



/*--------------------------------------------------------------LFU------------------------------------ */

class LFUCache {

    /* ---------------- NODE ---------------- */
    private class Node {
        int key;
        int val;
        int freq;
        Node prev, next;

        Node(int key, int val) {
            this.key = key;
            this.val = val;
            this.freq = 1;
        }
    }

    /* ---------------- DOUBLY LIST ---------------- */
    private class List {
        int size;
        Node head, tail;

        List() {
            head = new Node(-1, -1);
            tail = new Node(-1, -1);
            head.next = tail;
            tail.prev = head;
            size = 0;
        }

        void insertAtHead(Node node) {
            Node next = head.next;

            head.next = node;
            node.prev = head;

            node.next = next;
            next.prev = node;

            size++;
        }

        void deleteNode(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            size--;
        }

        Node removeLRU() {
            if (size == 0)
                return null;
            Node node = tail.prev;
            deleteNode(node);
            return node;
        }
    }

    /* ---------------- LFU STRUCTURE ---------------- */

    Map<Integer, Node> nodeMap; // key -> node
    Map<Integer, List> freqMap; // freq -> DLL

    int capacity;
    int minFreq;

    public LFUCache(int capacity) {
        this.capacity = capacity;
        nodeMap = new HashMap<>();
        freqMap = new HashMap<>();
        minFreq = 0;
    }

    /* ---------------- GET ---------------- */

    public int get(int key) {
        Node node = nodeMap.get(key);
        if (node == null)
            return -1;

        updateFrequency(node);
        return node.val;
    }

    /* ---------------- PUT ---------------- */

    public void put(int key, int value) {

        if (capacity == 0)
            return;

        // key already exists
        if (nodeMap.containsKey(key)) {
            Node node = nodeMap.get(key);
            node.val = value;
            updateFrequency(node);
            return;
        }

        // eviction required
        if (nodeMap.size() == capacity) {
            List minList = freqMap.get(minFreq);
            Node lru = minList.removeLRU();
            nodeMap.remove(lru.key);

            if (minList.size == 0) {
                freqMap.remove(minFreq);
            }
        }

        // insert new node
        Node node = new Node(key, value);
        nodeMap.put(key, node);

        freqMap
                .computeIfAbsent(1, k -> new List())
                .insertAtHead(node);

        minFreq = 1;
    }

    /* ---------------- CORE LFU STEP ---------------- */

    private void updateFrequency(Node node) {

        int freq = node.freq;
        List oldList = freqMap.get(freq);

        oldList.deleteNode(node);

        if (oldList.size == 0) {
            freqMap.remove(freq);
            if (minFreq == freq) {
                minFreq++;
            }
        }

        node.freq++;

        freqMap
                .computeIfAbsent(node.freq, k -> new List())
                .insertAtHead(node);
    }
}


