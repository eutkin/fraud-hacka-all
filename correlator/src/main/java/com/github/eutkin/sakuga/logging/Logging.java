package com.github.eutkin.sakuga.logging;

import org.apache.logging.log4j.LogBuilder;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Logging {

    public static final Marker RULE_MARKER = MarkerManager.getMarker("RULE");

    public final static Marker TRANSACTION_MARKER = MarkerManager.getMarker("TRANSACTION");

    public static final Marker ATTRIBUTE_MARKER = MarkerManager.getMarker("ATTRIBUTE");

    public static class LogRecord {
        private final String text;
        private Map<String, Object> tags = new HashMap<>();

        private LogRecord(String text) {
            this.text = text;
        }

        public LogRecord with(String name, Object value) {
            this.tags.put(name, value);
            return this;
        }

        public LogBuilder level(LogBuilder log) {
            this.tags.forEach((name, value) -> MDC.put(name, Objects.toString(value)));
            log.log(this.text);
            MDC.clear();
            return log;
        }
    }

    public static LogRecord logging(String message) {
        return new LogRecord(message);
    }
}
