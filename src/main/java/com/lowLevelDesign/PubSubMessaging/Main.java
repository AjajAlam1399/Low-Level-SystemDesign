package com.lowLevelDesign.PubSubMessaging;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {
        ConsumerGroup consumerGroup = new ConsumerGroup("consumerGroup");
        Consumer consumer1= new Consumer("consumer1");
        Consumer consumer2= new Consumer("consumer2");
        Consumer consumer3= new Consumer("consumer3");
        consumerGroup.addConsumer(consumer1);
        consumerGroup.addConsumer(consumer2);
        consumerGroup.addConsumer(consumer3);
        Topic topic = new Topic("Order",3,consumerGroup);

        Producer producer = new Producer(topic,"Producer");

        Thread th1= new Thread(consumer1);
        Thread th2= new Thread(consumer2);
        Thread th3= new Thread(consumer3);
        th1.start();
        th2.start();
        th3.start();

        for(int i=0;i<10;i++){
            producer.produceMessage(new Message("Key"+i,"Message-"+i));
        }

    }
}
// ---------------------------------------------------------simple PUB-SUB
class PubSub{
    private final ArrayBlockingQueue<String> queue;
    private int size;
    public PubSub(int size){
        System.out.println("Initializing Queue with the size:"+size);
        queue = new ArrayBlockingQueue<>(size);
    }
    public void publishMessage(String message){
        try {
            System.out.println("Publishing message:"+message);
            queue.put(message);
            Thread.sleep(1000);
        }catch (InterruptedException e){
            e.printStackTrace();
        }
    }
    public void consumeMessage(){
        try {
            String String = queue.take();
            System.out.println("Consuming message:"+String);
            Thread.sleep(1000);
        }catch (InterruptedException e){
            e.printStackTrace();
        }
    }
}


// --------------------------------------------------------Type - 2
// message -> topic -> all subscriber

//class Message{
//    private String message;
//    public Message(String message){
//        this.message = message;
//    }
//    public String getMessage(){
//        return message;
//    }
//};
//
//@Getter
//class Subscriber implements Runnable{
//    private final String name;
//    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<>();
//
//    Subscriber(String name){
//        this.name = name;
//    }
//    public void reciveMessage(Message message){
//        queue.offer(message);
//    }
//    @Override
//    public void run() {
//        while (true){
//            try {
//                Message message = queue.take();
//                System.out.println("Reading message:"+message.getMessage());
//            }catch (InterruptedException e){
//                e.printStackTrace();
//            }
//        }
//    }
//}
//
//@Getter
//class Topic {
//    private final String name;
//    private final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();
//
//    public Topic(String name){
//        this.name = name;
//    }
//
//    public void subscribe(Subscriber subscriber){
//        subscribers.add(subscriber);
//    }
//    public void publishMessage(Message message){
//        for (Subscriber subscriber : subscribers){
//            System.out.println("Publishing message to subscriber:"+subscriber.getName());
//            subscriber.reciveMessage(message);
//        }
//    }
//}
//
//class PubSubService{
//    private final Map<String,Topic> topicMap = new ConcurrentHashMap<>();
//
//    public void createTopic(Topic topic){
//        System.out.println("Creating topic "+topic.getName());
//        topicMap.computeIfAbsent(topic.getName(),key->new Topic(topic.getName()));
//    }
//
//    public void subscribeTopic(Subscriber subscriber,Topic topic){
//        Topic currTopic = topicMap.getOrDefault(topic.getName(), new Topic(topic.getName()));
//        System.out.println("Subscribing to topic "+topic.getName());
//        currTopic.subscribe(subscriber);
//    }
//
//    public void publiMessage(  Message message,Topic topic){
//        Topic currTopic = topicMap.get(topic.getName());
//        if(currTopic==null){
//            System.out.println("Topic "+topic.getName()+" not found");
//        }else{
//            System.out.println("Published message To Topic:"+ topic.getName());
//            currTopic.publishMessage(message);
//        }
//    }
//}


// --------------------------------------------------------------------------------
// producer -> topic-> partition -> consumerGroup -> consumer

@Getter
class Message{
    private String key;
    private String message;
    public Message(String key,String message){
        this.message = message;
        this.key = key;
    }
}

@Getter
class Partition {
    private final String name;
    private final BlockingQueue<Message> queue = new LinkedBlockingQueue<>();
    public Partition(String name){
        this.name = name;
    }
    void  addMessage(Message message){
        System.out.println("Adding message to Partition:"+name);
        queue.add(message);
    }
    Message getMessage(){
        try {
            return queue.take();
        }catch (InterruptedException e){
            e.printStackTrace();
        }
        return null;
    }
}

@Getter
class Topic{
    private final String name;
    private final int noOfPartitions;
    private final ConsumerGroup consumerGroup;
    private final List<Partition> partitions =  new ArrayList<>();

    public Topic(String name,int noOfPartitions , ConsumerGroup consumerGroup){
        this.name = name;
        this.consumerGroup = consumerGroup;
        this.noOfPartitions = noOfPartitions;
        for(int i=0;i<noOfPartitions;i++){
            Partition partition = new Partition("P-"+i);
            partitions.add(partition);
            Consumer consumer =
                    consumerGroup.getConsumers()
                            .get(i % consumerGroup.getConsumers().size());

            consumer.setPartition(partitions.get(i));
        }
    }

    void publishMessage(Message message){
        int index = message.getKey().hashCode()%noOfPartitions;
        Partition partition = partitions.get(index);
        System.out.println("Publishing message to Partition:"+partition.getName());
        partition.addMessage(message);
    }
}

class Producer {
    private  final Topic topic;
    private final String name;
    public Producer(Topic topic,String name){
        this.topic = topic;
        this.name = name;
    }
    void produceMessage(Message message){
        System.out.println("producing Message to Topic:"+topic.getName());
        System.out.println("Producing message:"+message.getKey());
        topic.publishMessage(message);
    }
}

@Getter
class ConsumerGroup{
    private final String name;
    private  final List<Consumer> consumers =  new ArrayList<>();
    public ConsumerGroup(String name){
        this.name = name;
    }
    void addConsumer(Consumer consumer){
        consumers.add(consumer);
    }
}

@Getter
@Setter
class Consumer implements Runnable{
    private  Partition partition;
    private final String name;
    public Consumer(String name){
        this.name = name;
    }

    @Override
    public void run() {
        while (true){
            Message message = partition.getMessage();
            System.out.println("Consuming message from Partition:"+partition.getName());
            System.out.println("Message:"+message.getMessage());
        }
    }
}

// ----------------------------------------------------------------------WithOffSet


//class Partition {
//
//    private final String name;
//    private final List<Message> log = new ArrayList<>();
//    private final ReadWriteLock lock = new ReentrantReadWriteLock();
//
//    public Partition(String name) {
//        this.name = name;
//    }
//
//    public long append(Message message) {
//        lock.writeLock().lock();
//        try {
//            log.add(message);
//            return log.size() - 1; // offset
//        } finally {
//            lock.writeLock().unlock();
//        }
//    }
//
//    public Message read(long offset) {
//        lock.readLock().lock();
//        try {
//            if (offset < log.size())
//                return log.get((int) offset);
//            return null;
//        } finally {
//            lock.readLock().unlock();
//        }
//    }
//
//    public String getName() {
//        return name;
//    }
//}

//import java.util.concurrent.*;
//
//class OffsetManager {
//
//    private final ConcurrentHashMap<String,
//            ConcurrentHashMap<String, Long>> offsets
//            = new ConcurrentHashMap<>();
//
//    public long getOffset(String groupId, String partition) {
//        return offsets
//                .computeIfAbsent(groupId, g -> new ConcurrentHashMap<>())
//                .getOrDefault(partition, 0L);
//    }
//
//    public void commitOffset(String groupId,
//                             String partition,
//                             long offset) {
//
//        offsets
//                .computeIfAbsent(groupId, g -> new ConcurrentHashMap<>())
//                .put(partition, offset);
//    }
//}


//import java.util.*;

//class Topic {
//
//    private final String name;
//    private final List<Partition> partitions;
//
//    public Topic(String name, int partitionCount) {
//        this.name = name;
//        partitions = new ArrayList<>();
//
//        for (int i = 0; i < partitionCount; i++) {
//            partitions.add(new Partition("P-" + i));
//        }
//    }
//
//    public void publish(Message message) {
//
//        int index =
//                Math.abs(message.getKey().hashCode())
//                        % partitions.size();
//
//        Partition partition = partitions.get(index);
//
//        long offset = partition.append(message);
//
//        System.out.println(
//                "Published to " + partition.getName()
//                        + " offset=" + offset);
//    }
//
//    public List<Partition> getPartitions() {
//        return partitions;
//    }
//}

//class Consumer implements Runnable {
//
//    private final String name;
//    private final String groupId;
//    private final Partition partition;
//    private final OffsetManager offsetManager;
//
//    public Consumer(String name,
//                    String groupId,
//                    Partition partition,
//                    OffsetManager offsetManager) {
//
//        this.name = name;
//        this.groupId = groupId;
//        this.partition = partition;
//        this.offsetManager = offsetManager;
//    }
//
//    @Override
//    public void run() {
//
//        while (true) {
//
//            long offset =
//                    offsetManager.getOffset(
//                            groupId,
//                            partition.getName());
//
//            Message msg = partition.read(offset);
//
//            if (msg != null) {
//
//                System.out.println(name +
//                        " consumed: " + msg.getPayload());
//
//                // simulate processing
//                try { Thread.sleep(500); }
//                catch (InterruptedException ignored) {}
//
//                // commit AFTER processing
//                offsetManager.commitOffset(
//                        groupId,
//                        partition.getName(),
//                        offset + 1);
//            }
//        }
//    }
//}




