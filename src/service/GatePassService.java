package service;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import exception.BadgeInUseException;
import exception.InvalidPassException;
import exception.UnauthorizedGuardException;
import exception.ZoneCapacityExceededException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.AuditLog;
import model.CampusZone;
import model.EventGuestPass;
import model.ParentGuardianPass;
import model.ServiceVendorPass;
import model.VisitorPass;
import model.WalkInVisitorPass;
import repository.PassRepository;

public class GatePassService {
    private final PassRepository repository;

    public GatePassService(PassRepository repository) {
        this.repository = repository;
    }

    public void initialize() throws IOException {
        repository.loadAll();
        refreshAllStatuses(LocalDateTime.now());
        recordAudit("SYSTEM_INIT", "Loaded GatePass data for Sta. Teresa College (Bauan).");
        repository.saveAll();
    }

    public void refreshAllStatuses(LocalDateTime now) {
        for (VisitorPass pass : repository.getActivePasses()) {
            pass.refreshOverstayStatus(now);
        }
    }

    public VisitorPass issuePass(
            VisitorType type,
            String badgeNumber,
            String visitorName,
            String idPresented,
            ZoneCategory zoneCategory,
            String purpose,
            String fieldA,
            String fieldB)
            throws InvalidPassException, BadgeInUseException, ZoneCapacityExceededException, IOException {
        String cleanBadge = requireNonBlank(badgeNumber, "Badge number is required.");
        String cleanName = requireNonBlank(visitorName, "Visitor full name is required.");
        String cleanId = requireNonBlank(idPresented, "Valid ID presented is required.");
        String cleanPurpose = requireNonBlank(purpose, "Purpose of visit is required.");

        if (type == null || zoneCategory == null) {
            throw new InvalidPassException("Visitor type and destination zone are required.");
        }

        if (repository.isBadgeInUse(cleanBadge)) {
            throw new BadgeInUseException("Badge '" + cleanBadge + "' is currently assigned to an active visitor.");
        }

        CampusZone zone = repository.getZone(zoneCategory);
        if (zone == null || !zone.hasCapacity()) {
            throw new ZoneCapacityExceededException(zoneCategory.getDisplayName() + " has reached maximum capacity.");
        }

        LocalDateTime now = LocalDateTime.now();
        String passId = String.format(Locale.ROOT, "GP-STC-%04d", repository.nextSequenceNumber());

        VisitorPass pass = switch (type) {
            case WALK_IN -> new WalkInVisitorPass(
                    passId, cleanBadge, cleanName, cleanId, zoneCategory, cleanPurpose,
                    now, null, PassStatus.ACTIVE, requireNonBlank(fieldA, "Contact number is required."));
            case PARENT_GUARDIAN -> new ParentGuardianPass(
                    passId, cleanBadge, cleanName, cleanId, zoneCategory, cleanPurpose,
                    now, null, PassStatus.ACTIVE,
                    requireNonBlank(fieldA, "Student name is required."),
                    requireNonBlank(fieldB, "Grade/section is required."));
            case EVENT_GUEST -> new EventGuestPass(
                    passId, cleanBadge, cleanName, cleanId, zoneCategory, cleanPurpose,
                    now, null, PassStatus.ACTIVE,
                    requireNonBlank(fieldA, "Event name is required."),
                    requireNonBlank(fieldB, "Host department is required."));
            case VENDOR -> new ServiceVendorPass(
                    passId, cleanBadge, cleanName, cleanId, zoneCategory, cleanPurpose,
                    now, null, PassStatus.ACTIVE,
                    requireNonBlank(fieldA, "Company name is required."),
                    requireNonBlank(fieldB, "Vehicle plate or 'Walk-in' is required."));
        };

        repository.getActivePasses().add(pass);
        repository.recalculateZoneOccupancy();
        recordAudit("ISSUE_PASS", "Issued " + passId + " [" + cleanBadge + "] to " + cleanName + " -> " + zoneCategory.name());
        repository.saveAll();
        return pass;
    }

    public void checkOutPass(String passId, String guardCode)
            throws InvalidPassException, UnauthorizedGuardException, IOException {
        verifyGuard(guardCode);
        VisitorPass pass = repository.findActiveByPassId(passId)
                .orElseThrow(() -> new InvalidPassException("Active pass '" + passId + "' was not found."));

        LocalDateTime now = LocalDateTime.now();
        long mins = pass.getDurationMinutes(now);
        pass.setTimeOut(now);
        pass.setStatus(PassStatus.COMPLETED);

        repository.getActivePasses().remove(pass);
        repository.getPassHistory().add(pass);
        repository.recalculateZoneOccupancy();

        recordAudit("CHECK_OUT", "Checked out " + pass.getPassId() + " [" + pass.getBadgeNumber() + "] ("
                + pass.getVisitorName() + ") after " + mins + " mins. Guard: " + guardCode.trim());
        repository.saveAll();
    }

    public void revokePass(String passId, String guardCode, String reason)
            throws InvalidPassException, UnauthorizedGuardException, IOException {
        verifyGuard(guardCode);
        String cleanReason = requireNonBlank(reason, "Revocation reason is required.");
        VisitorPass pass = repository.findActiveByPassId(passId)
                .orElseThrow(() -> new InvalidPassException("Active pass '" + passId + "' was not found."));

        LocalDateTime now = LocalDateTime.now();
        pass.setTimeOut(now);
        pass.setStatus(PassStatus.REVOKED);

        repository.getActivePasses().remove(pass);
        repository.getPassHistory().add(pass);
        repository.recalculateZoneOccupancy();

        recordAudit("REVOKE_PASS", "Revoked " + pass.getPassId() + " (" + pass.getVisitorName()
                + ") - Reason: " + cleanReason + " [Guard: " + guardCode.trim() + "]");
        repository.saveAll();
    }

    public List<VisitorPass> searchActivePasses(String query) {
        refreshAllStatuses(LocalDateTime.now());
        String needle = (query == null) ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return new ArrayList<>(repository.getActivePasses());
        }
        List<VisitorPass> matches = new ArrayList<>();
        for (VisitorPass p : repository.getActivePasses()) {
            if (p.getPassId().toLowerCase(Locale.ROOT).contains(needle)
                    || p.getVisitorName().toLowerCase(Locale.ROOT).contains(needle)
                    || p.getBadgeNumber().toLowerCase(Locale.ROOT).contains(needle)
                    || p.getDestinationZone().getDisplayName().toLowerCase(Locale.ROOT).contains(needle)
                    || p.getExtraDetail().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(p);
            }
        }
        return matches;
    }

    public List<VisitorPass> getAllHistoryPasses() {
        return new ArrayList<>(repository.getPassHistory());
    }

    public List<AuditLog> getAuditLogs() {
        return new ArrayList<>(repository.getAuditLogs());
    }

    public List<CampusZone> getZones() {
        return new ArrayList<>(repository.getAllZones().values());
    }

    private void verifyGuard(String guardCode) throws UnauthorizedGuardException {
        if (guardCode == null || guardCode.trim().length() < 3) {
            throw new UnauthorizedGuardException("Enter a valid guard badge/ID (at least 3 characters) to authorize.");
        }
    }

    private String requireNonBlank(String input, String message) throws InvalidPassException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidPassException(message);
        }
        return input.trim();
    }

    private void recordAudit(String action, String details) {
        repository.getAuditLogs().add(new AuditLog(LocalDateTime.now(), action, details));
    }
}
