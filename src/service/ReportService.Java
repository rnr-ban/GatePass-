package service;

import java.util.LinkedHashMap;
import java.util.Map;
import model.CampusZone;
import model.VisitorPass;
import repository.PassRepository;

public class ReportService {
    private final PassRepository repository;

    public ReportService(PassRepository repository) {
        this.repository = repository;
    }

    public String buildMusterRollReport() {
        Map<String, Integer> countsByZone = new LinkedHashMap<>();
        for (CampusZone zone : repository.getAllZones().values()) {
            countsByZone.put(zone.getCode(), 0);
        }
        for (VisitorPass pass : repository.getActivePasses()) {
            countsByZone.merge(pass.getDestinationZone(), 1, Integer::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("STA. TERESA COLLEGE (BAUAN) - EMERGENCY MUSTER ROLL\n");
        sb.append("=======================================================\n");
        int totalInside = 0;
        for (Map.Entry<String, Integer> entry : countsByZone.entrySet()) {
            CampusZone z = repository.getZone(entry.getKey());
            String label = z != null ? z.getDisplayName() : entry.getKey();
            int cap = z != null ? z.getMaxCapacity() : 0;
            int count = entry.getValue();
            totalInside += count;
            sb.append(String.format("%-30s : %3d / %3d%n", label, count, cap));
        }
        sb.append("-------------------------------------------------------\n");
        sb.append(String.format("TOTAL ACTIVE VISITORS ON CAMPUS: %d%n", totalInside));

        if (!repository.getActivePasses().isEmpty()) {
            sb.append("\nACTIVE VISITOR DETAILS:\n");
            for (VisitorPass p : repository.getActivePasses()) {
                sb.append(String.format(" - [%s] %s | %s -> %s (In: %s, %d min)%n",
                        p.getBadgeNumber(), p.getVisitorName(), p.getPassId(),
                        p.getDestinationZone(), p.getFormattedTimeIn(), p.getElapsedMinutes()));
            }
        }
        return sb.toString();
    }

    public String buildDailySummaryReport() {
        int activeCount = repository.getActivePasses().size();
        int historyCount = repository.getHistoryPasses().size();
        int walkIn = 0;
        int parent = 0;
        int event = 0;
        int vendor = 0;

        for (VisitorPass p : repository.getActivePasses()) {
            switch (p.getVisitorType()) {
                case WALK_IN -> walkIn++;
                case PARENT_GUARDIAN -> parent++;
                case EVENT_GUEST -> event++;
                case VENDOR -> vendor++;
            }
        }
        for (VisitorPass p : repository.getHistoryPasses()) {
            switch (p.getVisitorType()) {
                case WALK_IN -> walkIn++;
                case PARENT_GUARDIAN -> parent++;
                case EVENT_GUEST -> event++;
                case VENDOR -> vendor++;
            }
        }

        return String.format(
                "STC GATEPASS DAILY SUMMARY%n"
                        + "==========================%n"
                        + "Active Visitors Inside : %d%n"
                        + "Completed / Logged Out : %d%n"
                        + "Total Recorded Passes  : %d%n%n"
                        + "By Visitor Category:%n"
                        + " - Walk-In Visitors    : %d%n"
                        + " - Parents / Guardians : %d%n"
                        + " - Event Guests        : %d%n"
                        + " - Service Vendors     : %d%n",
                activeCount, historyCount, activeCount + historyCount,
                walkIn, parent, event, vendor
        );
    }
}
