package repository;

import enums.ZoneCategory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.AuditLog;
import model.CampusZone;
import model.VisitorPass;

public class PassRepository {
    private final FileStorageManager storageManager;
    private final List<VisitorPass> activePasses = new ArrayList<>();
    private final List<VisitorPass> passHistory = new ArrayList<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();
    private final Map<ZoneCategory, CampusZone> zones = new EnumMap<>(ZoneCategory.class);

    public PassRepository(FileStorageManager storageManager) {
        this.storageManager = storageManager;
        for (ZoneCategory category : ZoneCategory.values()) {
            zones.put(category, new CampusZone(category));
        }
    }

    public void loadAll() throws IOException {
        storageManager.ensureStorageFilesExist();
        activePasses.clear();
        passHistory.clear();
        activePasses.addAll(storageManager.loadActivePasses());
        passHistory.addAll(storageManager.loadPassHistory());
        recalculateZoneOccupancy();
    }

    public void saveAll() throws IOException {
        storageManager.ensureStorageFilesExist();
        storageManager.saveActivePasses(activePasses);
        storageManager.savePassHistory(passHistory);
        storageManager.saveAuditLogs(auditLogs);
    }

    public void recalculateZoneOccupancy() {
        for (CampusZone zone : zones.values()) {
            zone.setCurrentOccupancy(0);
        }
        for (VisitorPass pass : activePasses) {
            if (pass.isActiveOnCampus()) {
                CampusZone zone = zones.get(pass.getDestinationZone());
                if (zone != null) {
                    zone.incrementOccupancy();
                }
            }
        }
    }

    public List<VisitorPass> getActivePasses() {
        return activePasses;
    }

    public List<VisitorPass> getPassHistory() {
        return passHistory;
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogs;
    }

    public CampusZone getZone(ZoneCategory category) {
        return zones.get(category);
    }

    public Map<ZoneCategory, CampusZone> getAllZones() {
        return zones;
    }

    public Optional<VisitorPass> findActiveByPassId(String passId) {
        for (VisitorPass pass : activePasses) {
            if (pass.getPassId().equalsIgnoreCase(passId)) {
                return Optional.of(pass);
            }
        }
        return Optional.empty();
    }

    public boolean isBadgeInUse(String badgeNumber) {
        for (VisitorPass pass : activePasses) {
            if (pass.isActiveOnCampus() && pass.getBadgeNumber().equalsIgnoreCase(badgeNumber)) {
                return true;
            }
        }
        return false;
    }

    public int nextSequenceNumber() {
        int max = 0;
        for (VisitorPass pass : activePasses) {
            max = Math.max(max, parseNumericSuffix(pass.getPassId()));
        }
        for (VisitorPass pass : passHistory) {
            max = Math.max(max, parseNumericSuffix(pass.getPassId()));
        }
        return max + 1;
    }

    private int parseNumericSuffix(String passId) {
        if (passId == null) {
            return 0;
        }
        int dash = passId.lastIndexOf('-');
        if (dash < 0 || dash + 1 >= passId.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(passId.substring(dash + 1).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
