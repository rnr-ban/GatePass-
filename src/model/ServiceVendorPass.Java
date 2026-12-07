package model;

import enums.PassStatus;
import enums.VisitorType;
import java.time.LocalDateTime;

public class ServiceVendorPass extends VisitorPass {
    private final String companyName;
    private final String vehiclePlate;

    public ServiceVendorPass(String passId, String badgeNumber, String visitorName,
                             String idPresented, String destinationZone, String purpose,
                             String companyName, String vehiclePlate) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose);
        this.companyName = companyName != null ? companyName : "";
        this.vehiclePlate = vehiclePlate != null ? vehiclePlate : "";
    }

    public ServiceVendorPass(String passId, String badgeNumber, String visitorName,
                             String idPresented, String destinationZone, String purpose,
                             LocalDateTime timeIn, LocalDateTime timeOut, PassStatus status,
                             String companyName, String vehiclePlate) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose, timeIn, timeOut, status);
        this.companyName = companyName != null ? companyName : "";
        this.vehiclePlate = vehiclePlate != null ? vehiclePlate : "";
    }

    @Override
    public VisitorType getVisitorType() {
        return VisitorType.VENDOR;
    }

    @Override
    public String getExtraDetail() {
        return "Company:" + companyName + " | Plate:" + vehiclePlate;
    }

    public String getCompanyName() { return companyName; }
    public String getVehiclePlate() { return vehiclePlate; }
}
