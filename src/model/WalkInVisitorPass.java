package model;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.time.LocalDateTime;

public class WalkInVisitorPass extends VisitorPass {
    private final String contactNumber;

    public WalkInVisitorPass(
            String passId,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory destinationZone,
            String purpose,
            LocalDateTime timeIn,
            LocalDateTime timeOut,
            PassStatus status,
            String contactNumber) {
        super(passId, VisitorType.WALK_IN, badgeNumber, visitorName, idPresented,
                destinationZone, purpose, timeIn, timeOut, status);
        this.contactNumber = contactNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    @Override
    public String getExtraDetail() {
        return "Contact:" + contactNumber;
    }
}
