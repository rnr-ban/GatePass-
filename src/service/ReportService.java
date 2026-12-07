package service;

import java.time.LocalDateTime;
import java.util.List;
import model.AuditLog;
import model.CampusZone;
import model.VisitorPass;

public class ReportService {
    private final GatePassService gatePassService;

    public ReportService(GatePassService gatePassService) {
        this.gatePassService = gatePassService;
    }

    public String buildMusterRollReport() {
        LocalDateTime now = LocalDateTime.now();
        List<VisitorPass> active = gatePassService.searchActivePasses("");
        List<CampusZone> zones = gatePassService.getZones();
        List<AuditLog> logs = gatePassService.getAuditLogs();

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("GATEPASS - STA. TERESA COLLEGE (BAUAN, BATANGAS)\n");
        sb.append("CAMPUS MUSTER ROLL & SECURITY SUMMARY\n");
        sb.append("Generated: ").append(now.format(VisitorPass.FMT)).append("\n");
        sb.append("============================================================\n\n");

        sb.append("[ZONE OCCUPANCY]\n");
        for (CampusZone zone : zones) {
            sb.append(String.format(" - %-26s : %2d / %2d%n",
                    zone.getCategory().getDisplayName(),
                    zone.getCurrentOccupancy(),
                    zone.getMaxCapacity()));
        }

        sb.append("\n[ACTIVE VISITORS ON CAMPUS: ").append(active.size()).append("]\n");
        if (active.isEmpty()) {
            sb.append(" No visitors currently on campus.\n");
        } else {
            for (VisitorPass p : active) {
                sb.append(String.format(" - %-11s | %-8s | %-18s | %-14s | %-10s | %d mins%n",
                        p.getPassId(),
                        p.getBadgeNumber(),
                        p.getVisitorName(),
                        p.getDestinationZone().name(),
                        p.getStatus().name(),
                        p.getDurationMinutes(now)));
            }
        }

        sb.append("\n[RECENT AUDIT LOGS]\n");
        int start = Math.max(0, logs.size() - 15);
        for (int i = start; i < logs.size(); i++) {
            sb.append(" ").append(logs.get(i).formatLine()).append("\n");
        }

        return sb.toString();
    }
}
