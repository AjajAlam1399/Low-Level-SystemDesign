package com.lowLevelDesign.HashMap;

public class HashMap <K,V>{
    private final int INITIAL_CAPACITY = 1<<4;
    private final int MAXIMUM_CAPACITY = 1 << 30; // because int lies between (-2^31 to 2^31-1) then next best power of 2 is 30
    private Entity [] hashTable;

    public  HashMap(){
        hashTable = new Entity[INITIAL_CAPACITY];
    }
    public  HashMap(int initialCapacity){
        hashTable = new Entity[initialCapacity];
    }
    public void put(K key,V value){
        int pos = key.hashCode()%hashTable.length;
        Entity node = hashTable[pos];

        if(node == null){
            hashTable[pos] = new Entity(key, value);
        }
        else{
            Entity prevNode = node;

            while(node != null){
                if(node.getKey().equals(key)){
                    node.setValue(value);
                    return;
                }
                prevNode = node;
                node = node.getNext();
            }
            prevNode.setNext(new Entity(key, value));
        }
    }
    public V get(K key){
        int pos = key.hashCode()%hashTable.length;
        Entity node = hashTable[pos];
        if(node == null){
            return null;
        }
        while(node != null){
            if(node.getKey().equals(key)){
                return (V) node.getValue();
            }
            node = node.getNext();
        }
        return null;
    }
    private int findCapacity(int n){
        n = n-1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return n<0 ?1 :n>=MAXIMUM_CAPACITY?MAXIMUM_CAPACITY:n+1;
    }
}
