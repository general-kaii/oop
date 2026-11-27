package theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.LayoutManager;



public class Theme {
    public static final Color YELLOW = new Color(255, 204, 0);
    public static final Color LIGHT_YELLOW = new Color(255, 245, 190);
    public static final Color BLACK = new Color(25, 25, 25);

    
    public static JPanel newPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(LIGHT_YELLOW);
        return panel;
    }

    
    public static void styleButton(JButton button) {
        button.setBackground(BLACK);
        button.setForeground(YELLOW);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    
    public static TitledBorder titledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BLACK, 2), title);
        border.setTitleColor(BLACK);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return border;
    }

    
    public static void applyToPopups() {
        UIManager.put("OptionPane.background", LIGHT_YELLOW);
        UIManager.put("Panel.background", LIGHT_YELLOW);
        UIManager.put("OptionPane.messageForeground", BLACK);
    }
}
