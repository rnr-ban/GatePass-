import gui.GatePassFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class GuiMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            GatePassFrame frame = new GatePassFrame();
            frame.setVisible(true);
        });
    }
}
