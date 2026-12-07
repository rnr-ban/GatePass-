package repository;

import enums.ZoneCategory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.AuditLog;
import model.CampusZone;
import model.VisitorPass;

public class PassRepository {
    private final List<VisitorPass> activePasses = new ArrayList<>();
    private final List<VisitorPass> historyPasses = new ArrayList<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();
    private final Map<String, CampusZone> zones = new LinkedHashMap<>();

    public PassRepository() {
        seedDefaultStcZones();
    }

    private void seedDefaultStcZones() {
        addZone(new CampusZone("REGISTRAR", "Registrar Office", ZoneCategory.ADMIN_OFFICE, 25));
        addZone(new CampusZone("FINANCE", "Finance / Accounting Office", ZoneCategory.ADMIN_OFFICE, 25));
        addZone(new CampusZone("PRESIDENT_OFFICE", "Office of the President", ZoneCategory.ADMIN_OFFICE, 15));
        addZone(new CampusZone("LIBRARY", "Campus Library", ZoneCategory.ADMIN_OFFICE, 40));
        addZone(new CampusZone("COLLEGE_BLDG", "College Building", ZoneCategory.ACADEMIC_BLDG, 60));
        addZone(new CampusZone("HIGH_SCHOOL_BLDG", "High School Building", ZoneCategory.ACADEMIC_BLDG, 45));
        addZone(new CampusZone("GRADE_SCHOOL_BLDG", "Grade School Building", ZoneCategory.ACADEMIC_BLDG, 40));
        addZone(new CampusZone("SAN_LORENZO_RUIZ_GYM", "San Lorenzo Ruiz Gym", ZoneCategory.EVENT_VENUE, 150));
        addZone(new CampusZone("SAN_PEDRO_CALUNGSOD_GYM", "San Pedro Calungsod Gym", ZoneCategory.EVENT_VENUE, 150));
        addZone(new CampusZone("FUNCTION_HALL_1", "Function Hall 1", ZoneCategory.EVENT_VENUE, 80));
        addZone(new CampusZone("FUNCTION_HALL_2", "Function Hall 2", ZoneCategory.EVENT_VENUE, 80));
        addZone(new CampusZone("FUNCTION_HALL_3", "Function Hall 3", ZoneCategory.EVENT_VENUE, 80));
    }

    public void addZone(CampusZone zone) {
        zones.put(zone.getCode(), zone);
    }

    public CampusZone getZone(String code) {
        return zones.get(code);
    }

    public Map<String, CampusZone> getAllZones() {
        return Collections.unmodifiableMap(zones);
    }

    public List<VisitorPass> getActivePasses() {
        return activePasses;
    }

    public List<VisitorPass> getHistoryPasses() {
        return historyPasses;
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogs;
    }

    public void addActivePass(VisitorPass pass) {
        activePasses.add(pass);
        CampusZone zone = zones.get(pass.getDestinationZone());
        if (zone != null) {
            zone.incrementOccupancy();
        }
    }

    public void moveToHistory(VisitorPass pass) {
        activePasses.remove(pass);
        historyPasses.add(0, pass);
        CampusZone zone = zones.get(pass.getDestinationZone());
        if (zone != null) {
            zone.decrementOccupancy();
        }
    }

    public void addAuditLog(AuditLog log) {
        auditLogs.add(0, log);
    }

    public void recalculateZoneOccupancy() {
        for (CampusZone zone : zones.values()) {
            zone.setCurrentOccupancy(0);
        }
        for (VisitorPass pass : activePasses) {
            CampusZone zone = zones.get(pass.getDestinationZone());
            if (zone != null) {
                zone.incrementOccupancy();
            }
        }
    }
}
