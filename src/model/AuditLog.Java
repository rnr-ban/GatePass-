package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLog {
    private static final DateTimeFormatter LOG_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final LocalDateTime timestamp;
    private final String action;
    private final String details;

    public AuditLog(String action, String details) {
        this.timestamp = LocalDateTime.now();
        this.action = action;
        this.details = details;
    }

    public AuditLog(LocalDateTime timestamp, String action, String details) {
        this.timestamp = timestamp;
        this.action = action;
        this.details = details;
    }

    public String formatLine() {
        return "[" + timestamp.format(LOG_FMT) + "] [" + action + "] " + details;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}
