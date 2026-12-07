package model;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.time.LocalDateTime;

public class ParentGuardianPass extends VisitorPass {
    private final String studentName;
    private final String gradeOrSection;

    public ParentGuardianPass(
            String passId,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory destinationZone,
            String purpose,
            LocalDateTime timeIn,
            LocalDateTime timeOut,
            PassStatus status,
            String studentName,
            String gradeOrSection) {
        super(passId, VisitorType.PARENT_GUARDIAN, badgeNumber, visitorName, idPresented,
                destinationZone, purpose, timeIn, timeOut, status);
        this.studentName = studentName;
        this.gradeOrSection = gradeOrSection;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getGradeOrSection() {
        return gradeOrSection;
    }

    @Override
    public String getExtraDetail() {
        return "Student:" + studentName + " (" + gradeOrSection + ")";
    }
}
