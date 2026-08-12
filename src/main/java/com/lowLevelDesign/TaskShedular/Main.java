package com.lowLevelDesign.TaskShedular;

import lombok.Getter;
import lombok.Setter;

import java.util.PriorityQueue;

public class Main {
    public static void main(String[] args) {

    }
}

// --------------------------------------------------------------------------------------------------------------
enum TaskStatus {
    CREATED,
    SCHEDULED,
    RUNNING,
    PROCCESSING,
    COMPLETED,
    FAILED
}

enum TaskPriority {
    LOW(1),
    MEDIUM(5),
    HIGH(10);

    private final int value;

    TaskPriority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}

//-------------------------------------------------------------------------------------------------------------

@Getter
@Setter
class Task implements Comparable<Task> {
    private int id;
    private Runnable task;
    private TaskStatus status;
    private long delay;
    private TaskPriority priority;
    private int currRetryCount;
    private int maxRetryCount;
    private boolean isRepeatable;
    private long repeatDelay;

    public Task(Runnable task , long delay) {
        this.task = task;
        this.status = TaskStatus.CREATED;
        this.priority = TaskPriority.LOW;
        this.currRetryCount = 0;
        this.maxRetryCount = 0;
        this.isRepeatable = false;
        this.repeatDelay = 0;
        this.delay = System.currentTimeMillis() + delay;
    }

    @Override
    public int compareTo(Task o) {
        if(this.delay==o.delay) {
            return Integer.compare(o.getPriority().getValue(), this.priority.getValue());
        }
        return Long.compare(this.delay, o.delay);
    }
}

//------------------------------------------------------------------------------------------------------------

class TaskShedular {
    PriorityQueue<Task> taskQueue = new PriorityQueue<>();
    int poolSize;
    WorkerThread [] workerThreads;
    public TaskShedular(int poolSize) {
        this.poolSize = poolSize;
        workerThreads = new WorkerThread[poolSize];
        for (int i = 0; i < poolSize; i++) {
            workerThreads[i] = new WorkerThread(this);
            workerThreads[i].start();
        }
    }
    public synchronized Task getNextTask(){
        try {
            while(taskQueue.isEmpty() || taskQueue.peek().getDelay() >= System.currentTimeMillis()) {
                long waitTime = taskQueue.isEmpty() ? 0 :
                        taskQueue.peek().getDelay() - System.currentTimeMillis();

                if (waitTime > 0) {
                    wait(waitTime);
                } else {
                    wait();
                }

            }
            Task task = taskQueue.poll();
            notifyAll();
            return task;
        }catch (InterruptedException e){
            e.printStackTrace();
        }
        return null;
    }
    public synchronized void submitTask(Task task){
        task.setStatus(TaskStatus.SCHEDULED);
        taskQueue.add(task);
        notifyAll();
    }

    public void processTask(Task task){try {
        task.setStatus(TaskStatus.PROCCESSING);
        task.getTask().run();
        task.setStatus(TaskStatus.COMPLETED);

        if(task.isRepeatable()) {
            task.setDelay(System.currentTimeMillis() + task.getRepeatDelay());
            submitTask(task);
        }

    } catch(Exception e){
        task.setCurrRetryCount(task.getCurrRetryCount() + 1);

        if(task.getCurrRetryCount() <= task.getMaxRetryCount()){
            task.setDelay(System.currentTimeMillis() + 1000);
            submitTask(task);
        } else {
            task.setStatus(TaskStatus.FAILED);
        }
    }

    }
    public boolean shutdown(Task task){
        for( WorkerThread workerThread : workerThreads) {
            workerThread.terminate();
        }
        return true;
    }

}

class WorkerThread extends Thread {
    private TaskShedular taskShedular;
    private boolean isStop;
    WorkerThread(TaskShedular taskShedular ) {
        this.taskShedular = taskShedular;
        this.isStop = false;
    }
    @Override
    public void run() {
        while (!isStop) {
            Task task = taskShedular.getNextTask();
            if (task != null) {
                taskShedular.processTask(task);
            }
        }
    }
    public boolean terminate() {
        this.isStop = true;
        this.interrupt();
        return true;
    }
}
