package guihelper;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

// Small helper methods used by the panels, so we don't repeat the same code.
public class GuiHelper {
    public static void showInfo(JFrame frame, String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(JFrame frame, String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(JFrame frame, String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
    }

    // Reads a whole number from a text field. Gives 0 if it is not a number.
    public static int readNumber(JTextField field) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
