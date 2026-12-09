package theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.Insets;


public class Theme {
    public static final Color ORANGE = new Color(221, 161, 94);
    public static final Color LIGHT_ORANGE = new Color(246, 247, 242);
    public static final Color BLACK = new Color(31, 77, 58);
    public static final Color SURFACE = new Color(255, 255, 255);
    public static final Color MUTED = new Color(105, 118, 111);
    public static final Color BORDER = new Color(223, 229, 221);
    public static final Color ACCENT = new Color(221, 161, 94);
    public static final Color ACCENT_DARK = new Color(188, 108, 37);
    public static final Color DANGER = new Color(190, 72, 72);
    public static final Color TEXT = new Color(23, 55, 42);
    public static final Color HEADER_TEXT = new Color(255, 248, 233);

    public static final Font TITLE_FONT = new Font("Trebuchet MS", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("Trebuchet MS", Font.BOLD, 17);
    public static final Font BODY_FONT = new Font("Candara", Font.PLAIN, 13);
    public static final Font BODY_BOLD_FONT = new Font("Candara", Font.BOLD, 13);
    public static final Font SMALL_FONT = new Font("Candara", Font.PLAIN, 11);

    
    public static JPanel newPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(LIGHT_ORANGE);
        return panel;
    }

    
    public static void styleButton(JButton button) {
        button.setBackground(ACCENT_DARK);
        button.setForeground(HEADER_TEXT);
        button.setFocusPainted(false);
        button.setFont(BODY_BOLD_FONT);
        button.setMargin(new Insets(8, 14, 8, 14));
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        button.setOpaque(true);
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(SURFACE);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setFont(BODY_BOLD_FONT);
        button.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        button.setMargin(new Insets(8, 14, 8, 14));
        button.setOpaque(true);
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(BODY_FONT);
        box.setForeground(TEXT);
        box.setBackground(SURFACE);
        box.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    public static void styleLabel(JLabel label) {
        label.setFont(BODY_BOLD_FONT);
        label.setForeground(MUTED);
    }

    public static void styleRadio(JRadioButton radio) {
        radio.setBackground(LIGHT_ORANGE);
        radio.setForeground(TEXT);
        radio.setFont(BODY_FONT);
        radio.setFocusPainted(false);
    }

    
    public static TitledBorder titledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER, 1, true), title);
        border.setTitleColor(ACCENT_DARK);
        border.setTitleFont(BODY_BOLD_FONT);
        border.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return border;
    }

    
    public static void applyToPopups() {
        UIManager.put("OptionPane.background", LIGHT_ORANGE);
        UIManager.put("Panel.background", LIGHT_ORANGE);
        UIManager.put("OptionPane.messageForeground", BLACK);
        UIManager.put("OptionPane.buttonFont", BODY_BOLD_FONT);
        UIManager.put("Button.font", BODY_BOLD_FONT);
    }
}
