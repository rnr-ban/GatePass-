package model;

import enums.PassStatus;
import enums.VisitorType;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class VisitorPass {
    protected String passId;
    protected String badgeNumber;
    protected String visitorName;
    protected String idPresented;
    protected String destinationZone;
    protected String purpose;
    protected LocalDateTime timeIn;
    protected LocalDateTime timeOut;
    protected PassStatus status;

    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public VisitorPass(String passId, String badgeNumber, String visitorName,
                       String idPresented, String destinationZone, String purpose) {
        this(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose,
                LocalDateTime.now(), null, PassStatus.ACTIVE);
    }

    public VisitorPass(String passId, String badgeNumber, String visitorName,
                       String idPresented, String destinationZone, String purpose,
                       LocalDateTime timeIn, LocalDateTime timeOut, PassStatus status) {
        this.passId = passId;
        this.badgeNumber = badgeNumber;
        this.visitorName = visitorName;
        this.idPresented = idPresented;
        this.destinationZone = destinationZone;
        this.purpose = purpose;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
    }

    public abstract VisitorType getVisitorType();
    public abstract String getExtraDetail();

    public void checkOut() {
        this.timeOut = LocalDateTime.now();
        this.status = PassStatus.COMPLETED;
    }

    public void revoke() {
        if (this.timeOut == null) {
            this.timeOut = LocalDateTime.now();
        }
        this.status = PassStatus.REVOKED;
    }

    public long getElapsedMinutes() {
        LocalDateTime end = (timeOut != null) ? timeOut : LocalDateTime.now();
        return Math.max(0, Duration.between(timeIn, end).toMinutes());
    }

    public String toCsvRow() {
        return String.join(",",
                escapeCsv(passId),
                getVisitorType().name(),
                escapeCsv(badgeNumber),
                escapeCsv(visitorName),
                escapeCsv(idPresented),
                escapeCsv(destinationZone),
                escapeCsv(purpose),
                timeIn.format(FMT),
                timeOut != null ? timeOut.format(FMT) : "NULL",
                status.name(),
                escapeCsv(getExtraDetail())
        );
    }

    protected static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", ";").replace("\n", " ").trim();
    }

    public String getPassId() { return passId; }
    public String getBadgeNumber() { return badgeNumber; }
    public String getVisitorName() { return visitorName; }
    public String getIdPresented() { return idPresented; }
    public String getDestinationZone() { return destinationZone; }
    public String getPurpose() { return purpose; }
    public LocalDateTime getTimeIn() { return timeIn; }
    public LocalDateTime getTimeOut() { return timeOut; }
    public PassStatus getStatus() { return status; }
    public void setStatus(PassStatus status) { this.status = status; }
    public String getFormattedTimeIn() { return timeIn.format(FMT); }
    public String getFormattedTimeOut() { return timeOut != null ? timeOut.format(FMT) : "-"; }
}
