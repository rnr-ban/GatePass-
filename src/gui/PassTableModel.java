package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.VisitorPass;

public class PassTableModel extends AbstractTableModel {
    private final String[] columns = {
            "Pass ID", "Type", "Badge #", "Visitor Name", "Destination", "Time In", "Time Out", "Status", "Details"
    };
    private List<VisitorPass> rows = new ArrayList<>();

    public void setPasses(List<VisitorPass> passes) {
        this.rows = passes != null ? new ArrayList<>(passes) : new ArrayList<>();
        fireTableDataChanged();
    }

    public VisitorPass getPassAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= rows.size()) {
            return null;
        }
        return rows.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        VisitorPass pass = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> pass.getPassId();
            case 1 -> pass.getVisitorType().name();
            case 2 -> pass.getBadgeNumber();
            case 3 -> pass.getVisitorName();
            case 4 -> pass.getDestinationZone();
            case 5 -> pass.getFormattedTimeIn();
            case 6 -> pass.getFormattedTimeOut();
            case 7 -> pass.getStatus().name();
            case 8 -> pass.getExtraDetail();
            default -> "";
        };
    }
}
