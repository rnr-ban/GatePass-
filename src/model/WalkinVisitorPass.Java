package model;

import enums.PassStatus;
import enums.VisitorType;
import java.time.LocalDateTime;

public class WalkInVisitorPass extends VisitorPass {
    private final String contactNumber;

    public WalkInVisitorPass(String passId, String badgeNumber, String visitorName,
                             String idPresented, String destinationZone, String purpose,
                             String contactNumber) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose);
        this.contactNumber = contactNumber != null ? contactNumber : "";
    }

    public WalkInVisitorPass(String passId, String badgeNumber, String visitorName,
                             String idPresented, String destinationZone, String purpose,
                             LocalDateTime timeIn, LocalDateTime timeOut, PassStatus status,
                             String contactNumber) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose, timeIn, timeOut, status);
        this.contactNumber = contactNumber != null ? contactNumber : "";
    }

    @Override
    public VisitorType getVisitorType() {
        return VisitorType.WALK_IN;
    }

    @Override
    public String getExtraDetail() {
        return "Contact:" + contactNumber;
    }

    public String getContactNumber() { return contactNumber; }
}
