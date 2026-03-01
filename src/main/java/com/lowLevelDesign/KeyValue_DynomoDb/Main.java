package com.lowLevelDesign.KeyValue_DynomoDb;

import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Main {
    public static void main(String[] args) {
        LeaderStorageNode leader1 = new LeaderStorageNode("leader1",3,3,3);;
        LeaderStorageNode leader2 = new LeaderStorageNode("leader2",2,2,2);
        LeaderStorageNode leader3 = new LeaderStorageNode("leader3",2,2,2);

        leader1.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode1",0,0,0));
        leader1.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode2",0,0,0));
        leader1.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode3",0,0,0));

        leader2.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode1",0,0,0));
        leader2.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode2",0,0,0));

        leader3.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode1",0,0,0));
        leader3.insertReplicaStorageNode(new LeaderStorageNode("FollowerNode2",0,0,0));

        ConsistingHashing consistingHashing = new ConsistingHashing();
        consistingHashing.insertLeaderStorageNode(leader1);
        consistingHashing.insertLeaderStorageNode(leader2);
        consistingHashing.insertLeaderStorageNode(leader3);

        RouterLB routerLB = new RouterLB(consistingHashing);

        routerLB.put("key1","A");
        routerLB.put("key2","B");
        routerLB.put("key3","C");
        routerLB.put("key4","D");
        routerLB.put("key5","E");
        routerLB.put("key6","F");

        consistingHashing.removeLeaderStorageNode(leader1);

        System.out.println(routerLB.get("key1"));
        System.out.println(routerLB.get("key2"));
        System.out.println(routerLB.get("key3"));
        System.out.println(routerLB.get("key4"));
        System.out.println(routerLB.get("key5"));
        System.out.println(routerLB.get("key6"));
    }
}

// client -> RouterLb -> VirtualRing -> LeaderStorageNode -> ReplicaStorageNode

@Getter
@Setter
class VersionedValue {
    private String value;
    private int version;
    public VersionedValue(String value, int version) {
        this.value = value;
        this.version = version;
    }
}

@Getter
class StorageNode {
    private final Map<String,VersionedValue> map = new ConcurrentHashMap<>();
    private String Id;
    private int version;
    public StorageNode(String Id) {
        this.Id = Id;
        this.version = 1;
    }
    public void put(String key, String value){
        map.put(key,new VersionedValue(value,version++));
    }
    public String get(String key){
        return map.get(key).getValue();
    }
    public  void updateKeyToLatestVersion(String key,String value){
        VersionedValue versionedValue = map.get(key);
        synchronized (versionedValue) {
            versionedValue.setVersion(1);
            versionedValue.setValue(value);
        }
    }
};

class LeaderStorageNode extends StorageNode {
    List<LeaderStorageNode> replicaStorageNode = new ArrayList<>();
    private int N, R , W ;
    public LeaderStorageNode(String Id , int N, int R, int W) {
        super(Id);
        this.N = N;
        this.R = R;
        this.W = W;
    }
    public  void insertReplicaStorageNode (LeaderStorageNode StorageNode){
        replicaStorageNode.add(StorageNode);
    }

    public boolean insert(String key, String value){
        int currW = 0;
        System.out.println("Inserting key: "+key + " to Node:"+this.getId());
        put(key,value);
        for(StorageNode StorageNode : replicaStorageNode){
            StorageNode.put(key, value);
            currW++;
            if (currW>=W){
                return true;
            }
        }
        return false;
    }
    public String read (String key){
        VersionedValue versionedValue = new VersionedValue("",0);
        int currRead = 0;

        for(StorageNode replicaNode : replicaStorageNode){
            VersionedValue currVerrValue = replicaNode.getMap().getOrDefault(key,new VersionedValue("",0));
            if(currVerrValue.getVersion()>0){
                currRead++;
                if(currVerrValue.getVersion()>versionedValue.getVersion()){
                    versionedValue = currVerrValue;
                }
            }
            if(currRead>=R){
                break;
            }
        }
         String updatedValue = versionedValue.getValue() == "" ? get(key) : versionedValue.getValue();
        for(StorageNode replicaNode : replicaStorageNode){
            replicaNode.updateKeyToLatestVersion(key,updatedValue);
        }
        return updatedValue;
    }

    public LeaderStorageNode electLeaderStorageNode(){
        Optional<LeaderStorageNode> electedNode =  replicaStorageNode.stream().max(Comparator.comparing(StorageNode::getId));
        return electedNode.get();
    }
}

class ConsistingHashing {
    private final TreeMap<Integer,LeaderStorageNode> virtualRing = new TreeMap<>();

    public void insertLeaderStorageNode(LeaderStorageNode node){
        int nodeHash = Math.abs(node.getId().hashCode());
        virtualRing.put(nodeHash,node);
    }

    public void removeLeaderStorageNode(LeaderStorageNode node){
        int nodeHash = Math.abs(node.getId().hashCode());
        LeaderStorageNode currentLeader = virtualRing.get(nodeHash);
        LeaderStorageNode newLeaderStorageNode = currentLeader.electLeaderStorageNode();
        virtualRing.put(nodeHash,newLeaderStorageNode);
    }

    public LeaderStorageNode  getLeaderNode(String key){
        int nodeHash = Math.abs(key.hashCode());
        Map.Entry<Integer,LeaderStorageNode> entry = virtualRing.ceilingEntry(nodeHash);
        if(entry == null){
            entry = virtualRing.firstEntry();
        }
        return entry.getValue();
    }
}

class RouterLB {
    private  ConsistingHashing consistingHashing;

    public RouterLB(ConsistingHashing consistingHashing){
        this.consistingHashing = consistingHashing;
    }

    public void put(String key, String value){
        LeaderStorageNode leaderStorageNode = consistingHashing.getLeaderNode(key);
        if(!leaderStorageNode.insert(key, value)){
            System.out.println("Insert of key:"+key+" failed");
        }
    }

    public String get(String key){
        LeaderStorageNode leaderStorageNode = consistingHashing.getLeaderNode(key);
        return leaderStorageNode.read(key);
    }
}
