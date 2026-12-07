package service;

import enums.PassStatus;
import exception.BadgeInUseException;
import exception.InvalidPassException;
import exception.ZoneCapacityExceededException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.AuditLog;
import model.CampusZone;
import model.VisitorPass;
import repository.FileStorageManager;
import repository.PassRepository;

public class GatePassService {
    public static final int TOTAL_BADGES = 100;
    public static final long OVERSTAY_THRESHOLD_MINUTES = 240;

    private final PassRepository repository;
    private final FileStorageManager storageManager;
    private int sequenceCounter = 1;

    public GatePassService(PassRepository repository, FileStorageManager storageManager) {
        this.repository = repository;
        this.storageManager = storageManager;
    }

    public void initializeData() throws IOException {
        storageManager.loadAll(repository);
        syncSequenceCounter();
        refreshOverstayFlags();
    }

    private void syncSequenceCounter() {
        int maxNum = 0;
        for (VisitorPass p : repository.getActivePasses()) {
            maxNum = Math.max(maxNum, extractNumberSuffix(p.getPassId()));
        }
        for (VisitorPass p : repository.getHistoryPasses()) {
            maxNum = Math.max(maxNum, extractNumberSuffix(p.getPassId()));
        }
        this.sequenceCounter = maxNum + 1;
    }

    private int extractNumberSuffix(String passId) {
        if (passId == null) {
            return 0;
        }
        int lastDash = passId.lastIndexOf('-');
        if (lastDash == -1) {
            return 0;
        }
        try {
            return Integer.parseInt(passId.substring(lastDash + 1).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public String generateNextPassId() {
        String id = String.format("GP-STC-%04d", sequenceCounter++);
        return id;
    }

    public void issuePass(VisitorPass pass)
            throws InvalidPassException, BadgeInUseException, ZoneCapacityExceededException {
        if (pass == null) {
            throw new InvalidPassException("Pass details cannot be empty.");
        }
        if (isBlank(pass.getVisitorName())) {
            throw new InvalidPassException("Visitor name is required.");
        }
        if (isBlank(pass.getBadgeNumber())) {
            throw new InvalidPassException("Badge number is required.");
        }
        if (isBlank(pass.getIdPresented())) {
            throw new InvalidPassException("ID presented is required.");
        }
        if (isBlank(pass.getPurpose())) {
            throw new InvalidPassException("Visit purpose is required.");
        }

        String normalizedBadge = pass.getBadgeNumber().trim().toUpperCase(Locale.ROOT);
        for (VisitorPass active : repository.getActivePasses()) {
            if (active.getBadgeNumber().equalsIgnoreCase(normalizedBadge)) {
                throw new BadgeInUseException(
                        "Badge " + normalizedBadge + " is currently ACTIVE for "
                                + active.getVisitorName() + " (" + active.getPassId() + ").");
            }
        }

        CampusZone zone = repository.getZone(pass.getDestinationZone());
        if (zone == null) {
            throw new InvalidPassException("Unknown campus destination: " + pass.getDestinationZone());
        }
        if (zone.isFull()) {
            throw new ZoneCapacityExceededException(
                    zone.getDisplayName() + " is at full capacity ("
                            + zone.getCurrentOccupancy() + "/" + zone.getMaxCapacity() + ").");
        }

        repository.addActivePass(pass);
        repository.addAuditLog(new AuditLog(
                "ISSUE_PASS",
                "Issued " + pass.getPassId() + " [" + normalizedBadge + "] to "
                        + pass.getVisitorName() + " -> " + pass.getDestinationZone()
        ));
    }

    public VisitorPass checkOutPass(String passId) throws InvalidPassException {
        if (isBlank(passId)) {
            throw new InvalidPassException("Please select a pass to check out.");
        }
        VisitorPass target = null;
        for (VisitorPass active : repository.getActivePasses()) {
            if (active.getPassId().equalsIgnoreCase(passId.trim())) {
                target = active;
                break;
            }
        }
        if (target == null) {
            throw new InvalidPassException("Active pass not found: " + passId);
        }

        target.checkOut();
        repository.moveToHistory(target);
        repository.addAuditLog(new AuditLog(
                "CHECK_OUT",
                "Checked out " + target.getPassId() + " [" + target.getBadgeNumber() + "] ("
                        + target.getVisitorName() + ") after " + target.getElapsedMinutes() + " mins."
        ));
        return target;
    }

    public int refreshOverstayFlags() {
        int flagged = 0;
        for (VisitorPass active : repository.getActivePasses()) {
            if (active.getElapsedMinutes() >= OVERSTAY_THRESHOLD_MINUTES && active.getStatus() == PassStatus.ACTIVE) {
                active.setStatus(PassStatus.OVERSTAY);
                flagged++;
            }
        }
        return flagged;
    }

    public List<VisitorPass> searchActivePasses(String zoneCode, String keyword) {
        refreshOverstayFlags();
        String query = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
        boolean filterAllZones = zoneCode == null || zoneCode.isBlank() || "ALL ZONES".equalsIgnoreCase(zoneCode);

        List<VisitorPass> results = new ArrayList<>();
        for (VisitorPass pass : repository.getActivePasses()) {
            boolean zoneMatch = filterAllZones || pass.getDestinationZone().equalsIgnoreCase(zoneCode.trim());
            boolean textMatch = query.isEmpty()
                    || pass.getPassId().toLowerCase(Locale.ROOT).contains(query)
                    || pass.getBadgeNumber().toLowerCase(Locale.ROOT).contains(query)
                    || pass.getVisitorName().toLowerCase(Locale.ROOT).contains(query)
                    || pass.getDestinationZone().toLowerCase(Locale.ROOT).contains(query)
                    || pass.getPurpose().toLowerCase(Locale.ROOT).contains(query)
                    || pass.getExtraDetail().toLowerCase(Locale.ROOT).contains(query);
            if (zoneMatch && textMatch) {
                results.add(pass);
            }
        }
        return results;
    }

    public List<VisitorPass> getOverstayPasses() {
        refreshOverstayFlags();
        List<VisitorPass> overstays = new ArrayList<>();
        for (VisitorPass pass : repository.getActivePasses()) {
            if (pass.getStatus() == PassStatus.OVERSTAY) {
                overstays.add(pass);
            }
        }
        return overstays;
    }

    public int getAvailableBadgeCount() {
        return Math.max(0, TOTAL_BADGES - repository.getActivePasses().size());
    }

    public void saveRecords() throws IOException {
        storageManager.saveAll(repository);
        repository.addAuditLog(new AuditLog("SAVE_DATA", "Saved active passes, history, and audit log to disk."));
    }

    public PassRepository getRepository() {
        return repository;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
