package gui;

import enums.VisitorType;
import enums.ZoneCategory;
import exception.BadgeInUseException;
import exception.InvalidPassException;
import exception.ZoneCapacityExceededException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import service.GatePassService;

public class IssuePassDialog extends JDialog {
    private final GatePassService service;
    private boolean passIssued = false;

    private final JComboBox<VisitorType> typeCombo = new JComboBox<>(VisitorType.values());
    private final JTextField badgeField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField idField = new JTextField();
    private final JComboBox<ZoneCategory> zoneCombo = new JComboBox<>(ZoneCategory.values());
    private final JTextField purposeField = new JTextField();

    private final JLabel labelA = new JLabel("Contact Number:");
    private final JTextField fieldA = new JTextField();
    private final JLabel labelB = new JLabel("Extra Detail:");
    private final JTextField fieldB = new JTextField();

    public IssuePassDialog(JFrame owner, GatePassService service) {
        super(owner, "Issue Visitor Gate Pass", true);
        this.service = service;

        setSize(460, 410);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 8, 8));
        formPanel.setBorder(new EmptyBorder(12, 12, 6, 12));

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

        formPanel.add(labelA);
        formPanel.add(fieldA);

        formPanel.add(labelB);
        formPanel.add(fieldB);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton submitBtn = new JButton("Issue Pass");
        JButton cancelBtn = new JButton("Cancel");
        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        typeCombo.addActionListener(e -> updateDynamicFields());
        updateDynamicFields();

        submitBtn.addActionListener(e -> handleIssue());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void updateDynamicFields() {
        VisitorType selected = (VisitorType) typeCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        switch (selected) {
            case WALK_IN -> {
                labelA.setText("Contact Number:");
                labelB.setText("Notes (Optional):");
                fieldB.setEnabled(false);
                fieldB.setText("");
            }
            case PARENT_GUARDIAN -> {
                labelA.setText("Student Name:");
                labelB.setText("Grade / Section:");
                fieldB.setEnabled(true);
            }
            case EVENT_GUEST -> {
                labelA.setText("Event Name:");
                labelB.setText("Host Department:");
                fieldB.setEnabled(true);
            }
            case VENDOR -> {
                labelA.setText("Company Name:");
                labelB.setText("Vehicle Plate:");
                fieldB.setEnabled(true);
            }
        }
    }

    private void handleIssue() {
        try {
            VisitorType type = (VisitorType) typeCombo.getSelectedItem();
            ZoneCategory zone = (ZoneCategory) zoneCombo.getSelectedItem();
            service.issuePass(
                    type,
                    badgeField.getText(),
                    nameField.getText(),
                    idField.getText(),
                    zone,
                    purposeField.getText(),
                    fieldA.getText(),
                    fieldB.getText());
            passIssued = true;
            dispose();
        } catch (InvalidPassException | BadgeInUseException | ZoneCapacityExceededException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save pass: " + ex.getMessage(),
                    "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isPassIssued() {
        return passIssued;
    }
}
