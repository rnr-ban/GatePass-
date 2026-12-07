package gui;

import exception.InvalidPassException;
import exception.UnauthorizedGuardException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.VisitorPass;
import repository.FileStorageManager;
import repository.PassRepository;
import service.GatePassService;
import service.ReportService;

public class GatePassFrame extends JFrame {
    private final GatePassService gatePassService;
    private final ReportService reportService;
    private final PassTableModel tableModel = new PassTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(20);
    private final JTextField guardField = new JTextField(12);
    private final JLabel statusLabel = new JLabel("Ready");

    public GatePassFrame() {
        super("GatePass - Sta. Teresa College (Bauan, Batangas)");
        FileStorageManager storage = new FileStorageManager("data");
        PassRepository repository = new PassRepository(storage);
        this.gatePassService = new GatePassService(repository);
        this.reportService = new ReportService(this.gatePassService);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        try {
            gatePassService.initialize();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Storage initialization warning: " + ex.getMessage(),
                    "Storage Notice", JOptionPane.WARNING_MESSAGE);
        }

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.setBorder(new EmptyBorder(4, 6, 0, 6));

        JButton issueBtn = new JButton("Issue Pass");
        JButton checkOutBtn = new JButton("Check Out");
        JButton revokeBtn = new JButton("Revoke Pass");
        JButton musterBtn = new JButton("Muster Roll");
        JButton historyBtn = new JButton("History");
        JButton refreshBtn = new JButton("Refresh");

        top.add(issueBtn);
        top.add(checkOutBtn);
        top.add(revokeBtn);
        top.add(musterBtn);
        top.add(historyBtn);
        top.add(refreshBtn);

        top.add(new JLabel("Guard ID:"));
        top.add(guardField);

        top.add(new JLabel("Search:"));
        top.add(searchField);

        issueBtn.addActionListener(e -> {
            IssuePassDialog dialog = new IssuePassDialog(this, gatePassService);
            dialog.setVisible(true);
            if (dialog.isPassIssued()) {
                refreshTable();
                statusLabel.setText("New visitor pass issued and saved.");
            }
        });

        checkOutBtn.addActionListener(e -> handleCheckOut());
        revokeBtn.addActionListener(e -> handleRevoke());
        musterBtn.addActionListener(e -> new MusterRollDialog(this, reportService.buildMusterRollReport()).setVisible(true));
        historyBtn.addActionListener(e -> showHistoryDialog());
        refreshBtn.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());

        return top;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(4, 10, 8, 10));
        bottom.add(statusLabel, BorderLayout.WEST);
        return bottom;
    }

    private VisitorPass getSelectedPass() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a visitor pass row first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return tableModel.getPassAt(row);
    }

    private void handleCheckOut() {
        VisitorPass selected = getSelectedPass();
        if (selected == null) {
            return;
        }
        try {
            gatePassService.checkOutPass(selected.getPassId(), guardField.getText());
            refreshTable();
            statusLabel.setText("Checked out " + selected.getPassId() + ".");
        } catch (InvalidPassException | UnauthorizedGuardException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Check-Out Error", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRevoke() {
        VisitorPass selected = getSelectedPass();
        if (selected == null) {
            return;
        }
        String reason = JOptionPane.showInputDialog(this, "Enter reason for revoking " + selected.getPassId() + ":");
        if (reason == null) {
            return;
        }
        try {
            gatePassService.revokePass(selected.getPassId(), guardField.getText(), reason);
            refreshTable();
            statusLabel.setText("Revoked " + selected.getPassId() + ".");
        } catch (InvalidPassException | UnauthorizedGuardException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Revoke Error", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistoryDialog() {
        List<VisitorPass> history = gatePassService.getAllHistoryPasses();
        PassTableModel historyModel = new PassTableModel();
        historyModel.setPasses(history);

        JDialog dialog = new JDialog(this, "Visitor Pass History (" + history.size() + " records)", true);
        dialog.setSize(860, 420);
        dialog.setLocationRelativeTo(this);
        dialog.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void refreshTable() {
        List<VisitorPass> passes = gatePassService.searchActivePasses(searchField.getText());
        tableModel.setPasses(passes);
        statusLabel.setText("Active visitors on campus: " + passes.size());
    }
}