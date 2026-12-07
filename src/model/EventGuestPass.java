package model;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.time.LocalDateTime;

public class EventGuestPass extends VisitorPass {
    private final String eventName;
    private final String hostDepartment;

    public EventGuestPass(
            String passId,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory destinationZone,
            String purpose,
            LocalDateTime timeIn,
            LocalDateTime timeOut,
            PassStatus status,
            String eventName,
            String hostDepartment) {
        super(passId, VisitorType.EVENT_GUEST, badgeNumber, visitorName, idPresented,
                destinationZone, purpose, timeIn, timeOut, status);
        this.eventName = eventName;
        this.hostDepartment = hostDepartment;
    }

    public String getEventName() {
        return eventName;
    }

    public String getHostDepartment() {
        return hostDepartment;
    }

    @Override
    public String getExtraDetail() {
        return "Event:" + eventName + " [" + hostDepartment + "]";
    }
}
