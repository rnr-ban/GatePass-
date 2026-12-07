package repository;

import enums.PassStatus;
import enums.VisitorType;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import model.AuditLog;
import model.EventGuestPass;
import model.ParentGuardianPass;
import model.ServiceVendorPass;
import model.VisitorPass;
import model.WalkInVisitorPass;

public class FileStorageManager {
    private final Path dataDir;
    private final Path activeCsv;
    private final Path historyCsv;
    private final Path auditTxt;

    public FileStorageManager() {
        this.dataDir = Paths.get("data");
        this.activeCsv = dataDir.resolve("active_passes.csv");
        this.historyCsv = dataDir.resolve("pass_history.csv");
        this.auditTxt = dataDir.resolve("audit_log.txt");
    }

    public void ensureDataDirectory() throws IOException {
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }
        if (!Files.exists(activeCsv)) {
            Files.createFile(activeCsv);
        }
        if (!Files.exists(historyCsv)) {
            Files.createFile(historyCsv);
        }
        if (!Files.exists(auditTxt)) {
            Files.createFile(auditTxt);
        }
    }

    public void loadAll(PassRepository repo) throws IOException {
        ensureDataDirectory();
        repo.getActivePasses().clear();
        repo.getHistoryPasses().clear();
        repo.getAuditLogs().clear();

        loadPassFile(activeCsv, repo.getActivePasses(), true);
        loadPassFile(historyCsv, repo.getHistoryPasses(), false);
        loadAuditFile(auditTxt, repo.getAuditLogs());
        repo.recalculateZoneOccupancy();
    }

    private void loadPassFile(Path file, List<VisitorPass> target, boolean activeList) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("passId,")) {
                    continue;
                }
                VisitorPass parsed = parsePassRow(trimmed, activeList);
                if (parsed != null) {
                    target.add(parsed);
                }
            }
        }
    }

    private VisitorPass parsePassRow(String row, boolean activeList) {
        String[] parts = row.split(",", -1);
        if (parts.length < 10) {
            return null;
        }
        try {
            String passId = parts[0].trim();
            VisitorType type = VisitorType.valueOf(parts[1].trim());
            String badge = parts[2].trim();
            String name = parts[3].trim();
            String idPresented = parts[4].trim();
            String zone = parts[5].trim();
            String purpose = parts[6].trim();
            LocalDateTime timeIn = LocalDateTime.parse(parts[7].trim(), VisitorPass.FMT);
            LocalDateTime timeOut = "NULL".equalsIgnoreCase(parts[8].trim()) || parts[8].trim().isEmpty()
                    ? null
                    : LocalDateTime.parse(parts[8].trim(), VisitorPass.FMT);
            PassStatus status = PassStatus.valueOf(parts[9].trim());
            String extra = parts.length > 10 ? parts[10].trim() : "";

            if (activeList && status == PassStatus.COMPLETED) {
                status = PassStatus.ACTIVE;
                timeOut = null;
            }

            switch (type) {
                case PARENT_GUARDIAN: {
                    String student = extractBetween(extra, "Student:", " (");
                    String level = extractBetween(extra, " (", ")");
                    return new ParentGuardianPass(passId, badge, name, idPresented, zone, purpose,
                            timeIn, timeOut, status, student, level);
                }
                case EVENT_GUEST: {
                    String event = extractBetween(extra, "Event:", " [");
                    String dept = extractBetween(extra, " [", "]");
                    return new EventGuestPass(passId, badge, name, idPresented, zone, purpose,
                            timeIn, timeOut, status, event, dept);
                }
                case VENDOR: {
                    String company = extractBetween(extra, "Company:", " | Plate:");
                    String plate = extra.contains("| Plate:") ? extra.substring(extra.indexOf("| Plate:") + 8).trim() : "";
                    return new ServiceVendorPass(passId, badge, name, idPresented, zone, purpose,
                            timeIn, timeOut, status, company, plate);
                }
                case WALK_IN:
                default: {
                    String contact = extra.startsWith("Contact:") ? extra.substring("Contact:".length()).trim() : extra;
                    return new WalkInVisitorPass(passId, badge, name, idPresented, zone, purpose,
                            timeIn, timeOut, status, contact);
                }
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private String extractBetween(String source, String startToken, String endToken) {
        if (source == null) {
            return "";
        }
        int start = source.indexOf(startToken);
        if (start == -1) {
            return "";
        }
        start += startToken.length();
        int end = source.indexOf(endToken, start);
        if (end == -1) {
            return source.substring(start).trim();
        }
        return source.substring(start, end).trim();
    }

    private void loadAuditFile(Path file, List<AuditLog> target) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    target.add(new AuditLog("HISTORY", trimmed));
                }
            }
        }
    }

    public void saveAll(PassRepository repo) throws IOException {
        ensureDataDirectory();
        writePasses(activeCsv, repo.getActivePasses());
        writePasses(historyCsv, repo.getHistoryPasses());
        writeAudit(auditTxt, repo.getAuditLogs());
    }

    private void writePasses(Path file, List<VisitorPass> passes) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("passId,type,badgeNumber,visitorName,idPresented,destinationZone,purpose,timeIn,timeOut,status,extra");
            writer.newLine();
            for (VisitorPass pass : passes) {
                writer.write(pass.toCsvRow());
                writer.newLine();
            }
        }
    }

    private void writeAudit(Path file, List<AuditLog> logs) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = logs.size() - 1; i >= 0; i--) {
                writer.write(logs.get(i).formatLine());
                writer.newLine();
            }
        }
    }
}
