package gui;

import exception.InvalidPassException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.AuditLog;
import model.CampusZone;
import model.VisitorPass;
import repository.FileStorageManager;
import repository.PassRepository;
import service.GatePassService;
import service.ReportService;

public class GatePassFrame extends JFrame {
    private final GatePassService service;
    private final ReportService reportService;

    private final PassTableModel activeTableModel = new PassTableModel();
    private final PassTableModel historyTableModel = new PassTableModel();
    private final JTable activeTable = new JTable(activeTableModel);
    private final JTable historyTable = new JTable(historyTableModel);
    private final JTextArea zonesArea = new JTextArea();
    private final JTextArea auditArea = new JTextArea();

    private final JComboBox<String> zoneFilterCombo;
    private final JTextField searchField = new JTextField(18);
    private final JLabel statusBarLabel = new JLabel("Initializing...");

    public GatePassFrame() {
        super("GatePass - Sta. Teresa College (Bauan)");
        PassRepository repository = new PassRepository();
        FileStorageManager storageManager = new FileStorageManager();
        this.service = new GatePassService(repository, storageManager);
        this.reportService = new ReportService(repository);

        List<String> zoneOptions = new ArrayList<>();
        zoneOptions.add("ALL ZONES");
        zoneOptions.addAll(repository.getAllZones().keySet());
        this.zoneFilterCombo = new JComboBox<>(zoneOptions.toArray(new String[0]));

        initLayout();
        loadInitialData();
    }

    private void initLayout() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveSilentlyAndExit();
            }
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBorder(new EmptyBorder(6, 8, 0, 8));

        JButton searchBtn = new JButton("Search / Filter");
        JButton overstayBtn = new JButton("Overstay Alerts");
        searchBtn.addActionListener(e -> refreshTables());
        searchField.addActionListener(e -> refreshTables());
        zoneFilterCombo.addActionListener(e -> refreshTables());
        overstayBtn.addActionListener(e -> showOverstayAlert());

        topPanel.add(new JLabel("Zone:"));
        topPanel.add(zoneFilterCombo);
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(overstayBtn);
        add(topPanel, BorderLayout.NORTH);

        zonesArea.setEditable(false);
        zonesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        zonesArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        auditArea.setEditable(false);
        auditArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        auditArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Active Visitors", new JScrollPane(activeTable));
        tabs.addTab("Visitor History", new JScrollPane(historyTable));
        tabs.addTab("Campus Zones", new JScrollPane(zonesArea));
        tabs.addTab("Audit Log", new JScrollPane(auditArea));
        add(tabs, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

        JButton issueBtn = new JButton("+ Issue Pass");
        JButton checkOutBtn = new JButton("Check Out Selected");
        JButton musterBtn = new JButton("Muster Roll");
        JButton summaryBtn = new JButton("Daily Summary");
        JButton saveBtn = new JButton("Save Records");

        issueBtn.addActionListener(e -> openIssueDialog());
        checkOutBtn.addActionListener(e -> checkOutSelected());
        musterBtn.addActionListener(e ->
                new MusterRollDialog(this, "Emergency Muster Roll", reportService.buildMusterRollReport()).setVisible(true));
        summaryBtn.addActionListener(e ->
                new MusterRollDialog(this, "Daily Gate Summary", reportService.buildDailySummaryReport()).setVisible(true));
        saveBtn.addActionListener(e -> saveRecords());

        buttonsPanel.add(issueBtn);
        buttonsPanel.add(checkOutBtn);
        buttonsPanel.add(musterBtn);
        buttonsPanel.add(summaryBtn);
        buttonsPanel.add(saveBtn);

        statusBarLabel.setBorder(new EmptyBorder(4, 12, 8, 12));
        bottomPanel.add(buttonsPanel, BorderLayout.NORTH);
        bottomPanel.add(statusBarLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadInitialData() {
        try {
            service.initializeData();
            refreshTables();
            statusBarLabel.setText("Loaded records | Active: "
                    + service.getRepository().getActivePasses().size()
                    + " | Badges Available: " + service.getAvailableBadgeCount() + "/" + GatePassService.TOTAL_BADGES);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load saved data: " + ex.getMessage(),
                    "Storage Warning", JOptionPane.WARNING_MESSAGE);
            refreshTables();
        }
    }

    private void openIssueDialog() {
        String[] zones = service.getRepository().getAllZones().keySet().toArray(new String[0]);
        IssuePassDialog dialog = new IssuePassDialog(this, service, zones);
        dialog.setVisible(true);
        if (dialog.isIssued()) {
            refreshTables();
        }
    }

    private void checkOutSelected() {
        int selectedRow = activeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an active visitor row to check out.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String passId = String.valueOf(activeTableModel.getValueAt(selectedRow, 0));
        try {
            VisitorPass checkedOut = service.checkOutPass(passId);
            refreshTables();
            JOptionPane.showMessageDialog(this,
                    "Checked out " + checkedOut.getVisitorName() + " (" + checkedOut.getPassId() + ").",
                    "Checked Out", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidPassException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Check-Out Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOverstayAlert() {
        List<VisitorPass> overstays = service.getOverstayPasses();
        if (overstays.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No active visitors have exceeded the overstay threshold ("
                            + GatePassService.OVERSTAY_THRESHOLD_MINUTES + " minutes).",
                    "Overstay Check", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Overstay / Unreturned Badge Alerts:\n\n");
        for (VisitorPass p : overstays) {
            sb.append("- ").append(p.getBadgeNumber()).append(" | ")
                    .append(p.getVisitorName()).append(" (").append(p.getDestinationZone())
                    .append(", ").append(p.getElapsedMinutes()).append(" mins)\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "Overstay Alerts", JOptionPane.WARNING_MESSAGE);
    }

    private void saveRecords() {
        try {
            service.saveRecords();
            refreshAuditView();
            statusBarLabel.setText("Saved records | Active: "
                    + service.getRepository().getActivePasses().size()
                    + " | Badges Available: " + service.getAvailableBadgeCount() + "/" + GatePassService.TOTAL_BADGES);
            JOptionPane.showMessageDialog(this, "Records saved to data/ folder.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save records: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSilentlyAndExit() {
        try {
            service.saveRecords();
        } catch (IOException ignored) {
        }
        dispose();
        System.exit(0);
    }

    private void refreshTables() {
        String selectedZone = (String) zoneFilterCombo.getSelectedItem();
        String query = searchField.getText();

        List<VisitorPass> filteredActive = service.searchActivePasses(selectedZone, query);
        activeTableModel.setPasses(filteredActive);
        historyTableModel.setPasses(service.getRepository().getHistoryPasses());

        StringBuilder zoneText = new StringBuilder("STC CAMPUS ZONES & OCCUPANCY\n");
        zoneText.append("------------------------------------------------------------\n");
        for (CampusZone z : service.getRepository().getAllZones().values()) {
            zoneText.append(String.format("%-26s [%-13s] %3d / %3d%n",
                    z.getCode(), z.getCategory().name(), z.getCurrentOccupancy(), z.getMaxCapacity()));
        }
        zonesArea.setText(zoneText.toString());

        refreshAuditView();

        statusBarLabel.setText("Active Inside: " + service.getRepository().getActivePasses().size()
                + " | Showing: " + filteredActive.size()
                + " | Badges Available: " + service.getAvailableBadgeCount() + "/" + GatePassService.TOTAL_BADGES);
    }

    private void refreshAuditView() {
        StringBuilder sb = new StringBuilder();
        for (AuditLog log : service.getRepository().getAuditLogs()) {
            sb.append(log.formatLine()).append("\n");
        }
        auditArea.setText(sb.toString());
    }
}
