package model;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.time.LocalDateTime;

public class ServiceVendorPass extends VisitorPass {
    private final String companyName;
    private final String vehiclePlate;

    public ServiceVendorPass(
            String passId,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory destinationZone,
            String purpose,
            LocalDateTime timeIn,
            LocalDateTime timeOut,
            PassStatus status,
            String companyName,
            String vehiclePlate) {
        super(passId, VisitorType.VENDOR, badgeNumber, visitorName, idPresented,
                destinationZone, purpose, timeIn, timeOut, status);
        this.companyName = companyName;
        this.vehiclePlate = vehiclePlate;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    @Override
    public String getExtraDetail() {
        return "Company:" + companyName + " | Plate:" + vehiclePlate;
    }
}
