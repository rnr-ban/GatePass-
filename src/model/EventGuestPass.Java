package model;

import enums.PassStatus;
import enums.VisitorType;
import java.time.LocalDateTime;

public class EventGuestPass extends VisitorPass {
    private final String eventName;
    private final String hostDepartment;

    public EventGuestPass(String passId, String badgeNumber, String visitorName,
                          String idPresented, String destinationZone, String purpose,
                          String eventName, String hostDepartment) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose);
        this.eventName = eventName != null ? eventName : "";
        this.hostDepartment = hostDepartment != null ? hostDepartment : "";
    }

    public EventGuestPass(String passId, String badgeNumber, String visitorName,
                          String idPresented, String destinationZone, String purpose,
                          LocalDateTime timeIn, LocalDateTime timeOut, PassStatus status,
                          String eventName, String hostDepartment) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose, timeIn, timeOut, status);
        this.eventName = eventName != null ? eventName : "";
        this.hostDepartment = hostDepartment != null ? hostDepartment : "";
    }

    @Override
    public VisitorType getVisitorType() {
        return VisitorType.EVENT_GUEST;
    }

    @Override
    public String getExtraDetail() {
        return "Event:" + eventName + " [" + hostDepartment + "]";
    }

    public String getEventName() { return eventName; }
    public String getHostDepartment() { return hostDepartment; }
}
