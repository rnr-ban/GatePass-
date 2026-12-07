package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class MusterRollDialog extends JDialog {
    public MusterRollDialog(JFrame owner, String reportText) {
        super(owner, "Campus Muster Roll & Summary", true);
        setSize(640, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        JTextArea area = new JTextArea(reportText);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeBtn);
        add(bottom, BorderLayout.SOUTH);
    }
}
