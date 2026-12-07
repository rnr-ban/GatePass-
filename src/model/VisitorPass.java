package model;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class VisitorPass {
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final long OVERSTAY_MINUTES = 180;

    private final String passId;
    private final VisitorType type;
    private final String badgeNumber;
    private final String visitorName;
    private final String idPresented;
    private final ZoneCategory destinationZone;
    private final String purpose;
    private final LocalDateTime timeIn;
    private LocalDateTime timeOut;
    private PassStatus status;

    protected VisitorPass(
            String passId,
            VisitorType type,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory destinationZone,
            String purpose,
            LocalDateTime timeIn,
            LocalDateTime timeOut,
            PassStatus status) {
        this.passId = passId;
        this.type = type;
        this.badgeNumber = badgeNumber;
        this.visitorName = visitorName;
        this.idPresented = idPresented;
        this.destinationZone = destinationZone;
        this.purpose = purpose;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
    }

    public String getPassId() {
        return passId;
    }

    public VisitorType getType() {
        return type;
    }

    public String getBadgeNumber() {
        return badgeNumber;
    }

    public String getVisitorName() {
        return visitorName;
    }

    public String getIdPresented() {
        return idPresented;
    }

    public ZoneCategory getDestinationZone() {
        return destinationZone;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDateTime getTimeIn() {
        return timeIn;
    }

    public LocalDateTime getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(LocalDateTime timeOut) {
        this.timeOut = timeOut;
    }

    public PassStatus getStatus() {
        return status;
    }

    public void setStatus(PassStatus status) {
        this.status = status;
    }

    public boolean isActiveOnCampus() {
        return status == PassStatus.ACTIVE || status == PassStatus.OVERSTAY;
    }

    public long getDurationMinutes(LocalDateTime referenceTime) {
        LocalDateTime end = (timeOut != null) ? timeOut : referenceTime;
        return Math.max(0, Duration.between(timeIn, end).toMinutes());
    }

    public void refreshOverstayStatus(LocalDateTime now) {
        if (status == PassStatus.ACTIVE && getDurationMinutes(now) > OVERSTAY_MINUTES) {
            status = PassStatus.OVERSTAY;
        }
    }

    public abstract String getExtraDetail();

    public String toCsvRow() {
        String outStr = (timeOut == null) ? "NULL" : timeOut.format(FMT);
        return String.join(",",
                escapeCsv(passId),
                escapeCsv(type.name()),
                escapeCsv(badgeNumber),
                escapeCsv(visitorName),
                escapeCsv(idPresented),
                escapeCsv(destinationZone.name()),
                escapeCsv(purpose),
                escapeCsv(timeIn.format(FMT)),
                escapeCsv(outStr),
                escapeCsv(status.name()),
                escapeCsv(getExtraDetail()));
    }

    private static String escapeCsv(String val) {
        if (val == null) {
            return "";
        }
        return val.replace(",", ";");
    }
}
