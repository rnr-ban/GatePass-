package gui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.VisitorPass;

public class PassTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
        "Pass ID", "Type", "Badge", "Visitor Name", "Zone", "Time In", "Duration", "Status", "Details"
    };

    private List<VisitorPass> passes = new ArrayList<>();

    public void setPasses(List<VisitorPass> passes) {
        this.passes = (passes != null) ? passes : new ArrayList<>();
        fireTableDataChanged();
    }

    public VisitorPass getPassAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= passes.size()) {
            return null;
        }
        return passes.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return passes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        VisitorPass p = passes.get(rowIndex);
        long mins = p.getDurationMinutes(LocalDateTime.now());
        return switch (columnIndex) {
            case 0 -> p.getPassId();
            case 1 -> p.getType().getLabel();
            case 2 -> p.getBadgeNumber();
            case 3 -> p.getVisitorName();
            case 4 -> p.getDestinationZone().getDisplayName();
            case 5 -> p.getTimeIn().format(VisitorPass.FMT);
            case 6 -> mins + " min";
            case 7 -> p.getStatus().name();
            case 8 -> p.getExtraDetail();
            default -> "";
        };
    }
}
