package com.orthodoxcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Collects what's logged: through its own {@link #logger}, or any logger it's {@link #attachTo attached} to. */
public final class CapturedLog extends Handler {
    public final Logger logger = Logger.getAnonymousLogger();
    private final List<LogRecord> records = new ArrayList<>();

    public CapturedLog() {
        logger.setUseParentHandlers(false);
        logger.addHandler(this);
    }

    /** Also captures {@code other}'s records, until {@link #detachFrom}. */
    public CapturedLog attachTo(Logger other) {
        other.addHandler(this);
        return this;
    }

    public void detachFrom(Logger other) {
        other.removeHandler(this);
    }

    /** Every message, in order. */
    public synchronized List<String> messages() {
        return records.stream().map(LogRecord::getMessage).toList();
    }

    /** Messages logged at {@link Level#WARNING}. */
    public synchronized List<String> warnings() {
        return records.stream()
                .filter(r -> r.getLevel() == Level.WARNING)
                .map(LogRecord::getMessage)
                .toList();
    }

    public boolean contains(String text) {
        return messages().stream().anyMatch(m -> m.contains(text));
    }

    @Override
    public synchronized void publish(LogRecord r) {
        records.add(r);
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}
}
