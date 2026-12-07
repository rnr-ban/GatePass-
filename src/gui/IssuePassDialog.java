package gui;

import enums.VisitorType;
import exception.BadgeInUseException;
import exception.InvalidPassException;
import exception.ZoneCapacityExceededException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.EventGuestPass;
import model.ParentGuardianPass;
import model.ServiceVendorPass;
import model.VisitorPass;
import model.WalkInVisitorPass;
import service.GatePassService;

public class IssuePassDialog extends JDialog {
    private final GatePassService service;
    private boolean issued = false;

    private final JComboBox<VisitorType> typeCombo;
    private final JTextField badgeField;
    private final JTextField nameField;
    private final JTextField idField;
    private final JComboBox<String> zoneCombo;
    private final JTextField purposeField;

    private final JTextField contactField = new JTextField();
    private final JTextField studentNameField = new JTextField();
    private final JTextField studentLevelField = new JTextField();
    private final JTextField eventNameField = new JTextField();
    private final JTextField hostDeptField = new JTextField();
    private final JTextField companyField = new JTextField();
    private final JTextField plateField = new JTextField();

    private final CardLayout extraCardLayout = new CardLayout();
    private final JPanel extraCardsPanel = new JPanel(extraCardLayout);

    public IssuePassDialog(Frame owner, GatePassService service, String[] zoneCodes) {
        super(owner, "Issue New Visitor Pass - STC GatePass", true);
        this.service = service;

        setSize(480, 410);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        formPanel.setBorder(new EmptyBorder(12, 12, 6, 12));

        typeCombo = new JComboBox<>(VisitorType.values());
        badgeField = new JTextField("STC-V001");
        nameField = new JTextField();
        idField = new JTextField();
        zoneCombo = new JComboBox<>(zoneCodes);
        purposeField = new JTextField();

        formPanel.add(new JLabel("Visitor Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Badge Number:"));
        formPanel.add(badgeField);
        formPanel.add(new JLabel("Visitor Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("ID Presented:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Destination Zone:"));
        formPanel.add(zoneCombo);
        formPanel.add(new JLabel("Purpose of Visit:"));
        formPanel.add(purposeField);

        extraCardsPanel.setBorder(new EmptyBorder(0, 12, 8, 12));

        JPanel walkInPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        walkInPanel.add(new JLabel("Contact Number:"));
        walkInPanel.add(contactField);

        JPanel parentPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        parentPanel.add(new JLabel("Student Name:"));
        parentPanel.add(studentNameField);
        parentPanel.add(new JLabel("Grade / Year & Section:"));
        parentPanel.add(studentLevelField);

        JPanel eventPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        eventPanel.add(new JLabel("Event / Activity:"));
        eventPanel.add(eventNameField);
        eventPanel.add(new JLabel("Host Department:"));
        eventPanel.add(hostDeptField);

        JPanel vendorPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        vendorPanel.add(new JLabel("Company / Supplier:"));
        vendorPanel.add(companyField);
        vendorPanel.add(new JLabel("Vehicle Plate #:"));
        vendorPanel.add(plateField);

        extraCardsPanel.add(walkInPanel, VisitorType.WALK_IN.name());
        extraCardsPanel.add(parentPanel, VisitorType.PARENT_GUARDIAN.name());
        extraCardsPanel.add(eventPanel, VisitorType.EVENT_GUEST.name());
        extraCardsPanel.add(vendorPanel, VisitorType.VENDOR.name());

        typeCombo.addActionListener(e -> {
            VisitorType selected = (VisitorType) typeCombo.getSelectedItem();
            if (selected != null) {
                extraCardLayout.show(extraCardsPanel, selected.name());
            }
        });

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(extraCardsPanel, BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton cancelBtn = new JButton("Cancel");
        JButton submitBtn = new JButton("Issue Pass");

        cancelBtn.addActionListener(e -> dispose());
        submitBtn.addActionListener(e -> handleIssue());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(submitBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void handleIssue() {
        VisitorType type = (VisitorType) typeCombo.getSelectedItem();
        String passId = service.generateNextPassId();
        String badge = badgeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        String idPresented = idField.getText().trim();
        String zone = (String) zoneCombo.getSelectedItem();
        String purpose = purposeField.getText().trim();

        VisitorPass pass;
        if (type == VisitorType.PARENT_GUARDIAN) {
            pass = new ParentGuardianPass(passId, badge, name, idPresented, zone, purpose,
                    studentNameField.getText().trim(), studentLevelField.getText().trim());
        } else if (type == VisitorType.EVENT_GUEST) {
            pass = new EventGuestPass(passId, badge, name, idPresented, zone, purpose,
                    eventNameField.getText().trim(), hostDeptField.getText().trim());
        } else if (type == VisitorType.VENDOR) {
            pass = new ServiceVendorPass(passId, badge, name, idPresented, zone, purpose,
                    companyField.getText().trim(), plateField.getText().trim());
        } else {
            pass = new WalkInVisitorPass(passId, badge, name, idPresented, zone, purpose,
                    contactField.getText().trim());
        }

        try {
            service.issuePass(pass);
            issued = true;
            JOptionPane.showMessageDialog(this,
                    "Issued " + pass.getPassId() + " with badge " + pass.getBadgeNumber() + ".",
                    "Pass Issued", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (InvalidPassException | BadgeInUseException | ZoneCapacityExceededException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gate Rule Alert", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isIssued() {
        return issued;
    }
}
