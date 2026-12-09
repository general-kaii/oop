package theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.LayoutManager;

// All the colors of the program are here, so the theme can be changed in one place.
// Current theme: yellow and black.
public class Theme {
    public static final Color ORANGE = new Color(208, 232, 214);
    public static final Color LIGHT_ORANGE = new Color(236, 247, 238);
    public static final Color BLACK = new Color(26, 66, 49);

    // Makes a new panel that already has the light yellow background.
    public static JPanel newPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(LIGHT_ORANGE);
        return panel;
    }

    // Makes a button black with yellow text.
    public static void styleButton(JButton button) {
        button.setBackground(BLACK);
        button.setForeground(ORANGE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    // A titled border with a black line and a black title.
    public static TitledBorder titledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BLACK, 2), title);
        border.setTitleColor(BLACK);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return border;
    }

    // Makes the popup messages (JOptionPane) use the same colors.
    public static void applyToPopups() {
        UIManager.put("OptionPane.background", LIGHT_ORANGE);
        UIManager.put("Panel.background", LIGHT_ORANGE);
        UIManager.put("OptionPane.messageForeground", BLACK);
    }
}
