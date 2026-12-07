package repository;

import enums.PassStatus;
import enums.VisitorType;
import enums.ZoneCategory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.AuditLog;
import model.EventGuestPass;
import model.ParentGuardianPass;
import model.ServiceVendorPass;
import model.VisitorPass;
import model.WalkInVisitorPass;

public class FileStorageManager {
    private static final String CSV_HEADER =
            "passId,type,badgeNumber,visitorName,idPresented,destinationZone,purpose,timeIn,timeOut,status,extra";

    private final Path dataDir;
    private final Path activePassesPath;
    private final Path passHistoryPath;
    private final Path auditLogPath;

    public FileStorageManager(String dataDirectory) {
        this.dataDir = Paths.get(dataDirectory);
        this.activePassesPath = this.dataDir.resolve("active_passes.csv");
        this.passHistoryPath = this.dataDir.resolve("pass_history.csv");
        this.auditLogPath = this.dataDir.resolve("audit_log.txt");
    }

    public void ensureStorageFilesExist() throws IOException {
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }
        if (!Files.exists(activePassesPath)) {
            writeLines(activePassesPath, List.of(CSV_HEADER));
        }
        if (!Files.exists(passHistoryPath)) {
            writeLines(passHistoryPath, List.of(CSV_HEADER));
        }
        if (!Files.exists(auditLogPath)) {
            writeLines(auditLogPath, List.of());
        }
    }

    public List<VisitorPass> loadActivePasses() throws IOException {
        return readPassesCsv(activePassesPath);
    }

    public List<VisitorPass> loadPassHistory() throws IOException {
        return readPassesCsv(passHistoryPath);
    }

    public void saveActivePasses(List<VisitorPass> passes) throws IOException {
        writePassesCsv(activePassesPath, passes);
    }

    public void savePassHistory(List<VisitorPass> passes) throws IOException {
        writePassesCsv(passHistoryPath, passes);
    }

    public void saveAuditLogs(List<AuditLog> logs) throws IOException {
        List<String> lines = new ArrayList<>(logs.size());
        for (AuditLog log : logs) {
            lines.add(log.formatLine());
        }
        writeLines(auditLogPath, lines);
    }

    private List<VisitorPass> readPassesCsv(Path path) throws IOException {
        List<VisitorPass> passes = new ArrayList<>();
        if (!Files.exists(path)) {
            return passes;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("passId,")) {
                    continue;
                }
                VisitorPass parsed = parsePassRow(trimmed);
                if (parsed != null) {
                    passes.add(parsed);
                }
            }
        }
        return passes;
    }

    private void writePassesCsv(Path path, List<VisitorPass> passes) throws IOException {
        List<String> lines = new ArrayList<>(passes.size() + 1);
        lines.add(CSV_HEADER);
        for (VisitorPass pass : passes) {
            lines.add(pass.toCsvRow());
        }
        writeLines(path, lines);
    }

    private void writeLines(Path path, List<String> lines) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private VisitorPass parsePassRow(String row) {
        String[] parts = row.split(",", 11);
        if (parts.length < 10) {
            return null;
        }
        String passId = parts[0].trim();
        VisitorType type = VisitorType.valueOf(parts[1].trim());
        String badgeNumber = parts[2].trim();
        String visitorName = parts[3].trim();
        String idPresented = parts[4].trim();
        ZoneCategory destinationZone = ZoneCategory.valueOf(parts[5].trim());
        String purpose = parts[6].trim();
        LocalDateTime timeIn = LocalDateTime.parse(parts[7].trim(), VisitorPass.FMT);
        String outRaw = parts[8].trim();
        LocalDateTime timeOut = ("NULL".equalsIgnoreCase(outRaw) || outRaw.isEmpty())
                ? null
                : LocalDateTime.parse(outRaw, VisitorPass.FMT);
        PassStatus status = PassStatus.valueOf(parts[9].trim());
        String extra = (parts.length >= 11) ? parts[10].trim() : "";

        return switch (type) {
            case WALK_IN -> {
                String contact = extra.startsWith("Contact:") ? extra.substring("Contact:".length()).trim() : extra;
                yield new WalkInVisitorPass(passId, badgeNumber, visitorName, idPresented,
                        destinationZone, purpose, timeIn, timeOut, status, contact);
            }
            case PARENT_GUARDIAN -> {
                String student = "N/A";
                String section = "N/A";
                if (extra.startsWith("Student:")) {
                    String body = extra.substring("Student:".length()).trim();
                    int openIdx = body.lastIndexOf('(');
                    int closeIdx = body.lastIndexOf(')');
                    if (openIdx > 0 && closeIdx > openIdx) {
                        student = body.substring(0, openIdx).trim();
                        section = body.substring(openIdx + 1, closeIdx).trim();
                    } else {
                        student = body;
                    }
                }
                yield new ParentGuardianPass(passId, badgeNumber, visitorName, idPresented,
                        destinationZone, purpose, timeIn, timeOut, status, student, section);
            }
            case EVENT_GUEST -> {
                String event = "Campus Event";
                String dept = "General";
                if (extra.startsWith("Event:")) {
                    String body = extra.substring("Event:".length()).trim();
                    int openIdx = body.lastIndexOf('[');
                    int closeIdx = body.lastIndexOf(']');
                    if (openIdx > 0 && closeIdx > openIdx) {
                        event = body.substring(0, openIdx).trim();
                        dept = body.substring(openIdx + 1, closeIdx).trim();
                    } else {
                        event = body;
                    }
                }
                yield new EventGuestPass(passId, badgeNumber, visitorName, idPresented,
                        destinationZone, purpose, timeIn, timeOut, status, event, dept);
            }
            case VENDOR -> {
                String company = "Vendor";
                String plate = "N/A";
                if (extra.startsWith("Company:")) {
                    String body = extra.substring("Company:".length()).trim();
                    String[] split = body.split("\\| Plate:");
                    company = split[0].trim();
                    if (split.length > 1) {
                        plate = split[1].trim();
                    }
                }
                yield new ServiceVendorPass(passId, badgeNumber, visitorName, idPresented,
                        destinationZone, purpose, timeIn, timeOut, status, company, plate);
            }
        };
    }
}
