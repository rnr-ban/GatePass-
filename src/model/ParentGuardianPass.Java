package model;

import enums.PassStatus;
import enums.VisitorType;
import java.time.LocalDateTime;

public class ParentGuardianPass extends VisitorPass {
    private final String studentName;
    private final String studentLevelSection;

    public ParentGuardianPass(String passId, String badgeNumber, String visitorName,
                              String idPresented, String destinationZone, String purpose,
                              String studentName, String studentLevelSection) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose);
        this.studentName = studentName != null ? studentName : "";
        this.studentLevelSection = studentLevelSection != null ? studentLevelSection : "";
    }

    public ParentGuardianPass(String passId, String badgeNumber, String visitorName,
                              String idPresented, String destinationZone, String purpose,
                              LocalDateTime timeIn, LocalDateTime timeOut, PassStatus status,
                              String studentName, String studentLevelSection) {
        super(passId, badgeNumber, visitorName, idPresented, destinationZone, purpose, timeIn, timeOut, status);
        this.studentName = studentName != null ? studentName : "";
        this.studentLevelSection = studentLevelSection != null ? studentLevelSection : "";
    }

    @Override
    public VisitorType getVisitorType() {
        return VisitorType.PARENT_GUARDIAN;
    }

    @Override
    public String getExtraDetail() {
        return "Student:" + studentName + " (" + studentLevelSection + ")";
    }

    public String getStudentName() { return studentName; }
    public String getStudentLevelSection() { return studentLevelSection; }
}
