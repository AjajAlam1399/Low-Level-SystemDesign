package com.lowLevelDesign.Loging;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Logger logger = LoggerFactory.getLogger();

        logger.info("Application Started");

        logger.debug("Cache Loaded");

        logger.warn("Memory Usage High");

        logger.error("Database Down");

    }
}


enum LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR
}

// ------------------------------------

class LogMessage {

    private final LogLevel level;
    private final String message;
    private final LocalDateTime timestamp;
    private final String threadName;

    private LogMessage(LogMessage.Builder builder) {
        this.level = builder.level;
        this.message = builder.message;
        this.timestamp = builder.timestamp;
        this.threadName = builder.threadName;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getThreadName() {
        return threadName;
    }

    public static class Builder {

        private LogLevel level;
        private String message;
        private LocalDateTime timestamp;
        private String threadName;

        public LogMessage.Builder level(LogLevel level) {
            this.level = level;
            return this;
        }

        public LogMessage.Builder message(String message) {
            this.message = message;
            return this;
        }

        public LogMessage.Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public LogMessage.Builder threadName(String threadName) {
            this.threadName = threadName;
            return this;
        }

        public LogMessage build() {
            return new LogMessage(this);
        }
    }
}

// ------------------------


 class Logger {

    private final List<Appender> appenders;

    public Logger(List<Appender> appenders) {
        this.appenders = appenders;
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    private void log(LogLevel level, String message) {

        LogMessage logMessage =
                new LogMessage.Builder()
                        .level(level)
                        .message(message)
                        .timestamp(LocalDateTime.now())
                        .threadName(Thread.currentThread().getName())
                        .build();

        for (Appender appender : appenders) {

            try {
                appender.append(logMessage);
            } catch (Exception e) {
                // Ignore appender failures
            }

        }

    }

}


// -----------------

class LoggerFactory {

    public static Logger getLogger() {

        List<Appender> appenders = new ArrayList<>();

        Formatter formatter = new TextFormatter();

        appenders.add(new ConsoleAppender(formatter));

        return new Logger(appenders);

    }

}


// ----------------------------------------------- if we do not want to print every log

/*
We can assign a priority to each log level.
DEBUG = 1
INFO = 2
WARN = 3
ERROR = 4

public enum LogLevel {

    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4);

    private final int priority;

    LogLevel(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}
Modify Logger
Add
private LogLevel configuredLevel;
Constructor
Logger(List<Appender> appenders,
       LogLevel configuredLevel)
Then
private void log(LogLevel level, String message) {

    if(level.getPriority() <
       configuredLevel.getPriority()) {
        return;
    }

    ...
}

import java.time.LocalDateTime;
import java.util.List;

public class Logger {

    private final List<Appender> appenders;
    private final LogLevel configuredLevel;

    public Logger(List<Appender> appenders, LogLevel configuredLevel) {
        this.appenders = appenders;
        this.configuredLevel = configuredLevel;
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    private void log(LogLevel level, String message) {

        // Skip logs below configured level
        if (level.getPriority() < configuredLevel.getPriority()) {
            return;
        }

        LogMessage logMessage = new LogMessage.Builder()
                .level(level)
                .message(message)
                .timestamp(LocalDateTime.now())
                .threadName(Thread.currentThread().getName())
                .build();

        for (Appender appender : appenders) {
            try {
                appender.append(logMessage);
            } catch (Exception e) {
                // Ignore failures of individual appenders
            }
        }
    }
}



import java.util.ArrayList;
import java.util.List;

public class LoggerFactory {

    public static Logger getLogger(LogLevel level) {

        List<Appender> appenders = new ArrayList<>();

        Formatter formatter = new TextFormatter();

        appenders.add(new ConsoleAppender(formatter));

        return new Logger(appenders, level);
    }
}

 */




/*
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class AsyncLogProcessor {

    private final BlockingQueue<LogMessage> queue;

    private final List<Appender> appenders;

    private final ExecutorService executor;

    private volatile boolean running = true;

    public AsyncLogProcessor(List<Appender> appenders) {

        this.appenders = appenders;

        this.queue = new LinkedBlockingQueue<>(10000);

        this.executor = Executors.newSingleThreadExecutor();

        startWorker();
    }

    private void startWorker() {

        executor.submit(() -> {

            while (running || !queue.isEmpty()) {

                try {

                    LogMessage logMessage = queue.poll(500, TimeUnit.MILLISECONDS);

                    if (logMessage == null)
                        continue;

                    for (Appender appender : appenders) {

                        try {

                            appender.append(logMessage);

                        } catch (Exception e) {

                            System.out.println("Appender Failed : " + e.getMessage());

                        }

                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    break;

                }

            }

        });

    }

    public void publish(LogMessage logMessage) {

        boolean success = queue.offer(logMessage);

        if (!success) {

            System.out.println("Queue Full. Log Dropped.");

        }

    }

    public void shutdown() {

        running = false;

        executor.shutdown();

        try {

            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {

                executor.shutdownNow();

            }

        } catch (InterruptedException e) {

            executor.shutdownNow();

            Thread.currentThread().interrupt();

        }

    }

}


import java.time.LocalDateTime;

public class Logger {

    private final AsyncLogProcessor processor;

    private final LogLevel configuredLevel;

    public Logger(AsyncLogProcessor processor,
                  LogLevel configuredLevel) {

        this.processor = processor;

        this.configuredLevel = configuredLevel;

    }

    public void debug(String message) {

        log(LogLevel.DEBUG, message);

    }

    public void info(String message) {

        log(LogLevel.INFO, message);

    }

    public void warn(String message) {

        log(LogLevel.WARN, message);

    }

    public void error(String message) {

        log(LogLevel.ERROR, message);

    }

    private void log(LogLevel level,
                     String message) {

        if (level.getPriority() < configuredLevel.getPriority())
            return;

        LogMessage logMessage = new LogMessage.Builder()
                .level(level)
                .message(message)
                .timestamp(LocalDateTime.now())
                .threadName(Thread.currentThread().getName())
                .build();

        processor.publish(logMessage);

    }

    public void shutdown() {

        processor.shutdown();

    }

}

import java.util.ArrayList;
import java.util.List;

public class LoggerFactory {

    public static Logger getLogger(LogLevel level) {

        Formatter formatter = new TextFormatter();

        List<Appender> appenders = new ArrayList<>();

        appenders.add(new ConsoleAppender(formatter));

        AsyncLogProcessor processor =
                new AsyncLogProcessor(appenders);

        return new Logger(processor, level);

    }

}
* */