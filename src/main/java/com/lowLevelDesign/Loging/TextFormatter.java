package com.lowLevelDesign.Loging;

public class TextFormatter implements Formatter {

    @Override
    public String format(LogMessage message) {

        return String.format(
                "[%s] [%s] [%s] %s",
                message.getLevel(),
                message.getTimestamp(),
                message.getThreadName(),
                message.getMessage()
        );

    }
}

