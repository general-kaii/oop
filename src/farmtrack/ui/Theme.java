package farmtrack.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/** All colors, fonts and ready-made modern components in one place. */
public final class Theme {
    private Theme() {}

    public static final Color PRIMARY = new Color(22, 163, 74);
    public static final Color PRIMARY_DARK = new Color(21, 128, 61);
    public static final Color SIDEBAR = new Color(15, 47, 31);
    public static final Color BG = new Color(243, 246, 244);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARN = new Color(217, 119, 6);
    public static final Color INFO = new Color(37, 99, 235);
    public static final Color SLATE = new Color(71, 85, 105);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font H1 = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font H2 = new Font("Segoe UI", Font.BOLD, 17);

    public static String money(double v) { return String.format("\u20B1%,.2f", v); }

    public static void install() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", BOLD);
        UIManager.put("Label.font", FONT);
        UIManager.put("TextField.font", FONT);
        UIManager.put("Button.font", BOLD);
    }

    // ---------- Basic components ----------
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static Border fieldBorder(Color line) {
        return BorderFactory.createCompoundBorder(new LineBorder(line, 1, true), new EmptyBorder(8, 12, 8, 12));
    }

    private static void decorate(JComponent c) {
        c.setFont(FONT);
        c.setForeground(TEXT);
        c.setBackground(Color.WHITE);
        c.setBorder(fieldBorder(BORDER));
        c.setPreferredSize(new Dimension(220, 42));
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.setBorder(fieldBorder(PRIMARY)); }
            @Override public void focusLost(FocusEvent e) { c.setBorder(fieldBorder(BORDER)); }
        });
    }

    public static JTextField field() { JTextField f = new JTextField(); decorate(f); return f; }
    public static JPasswordField password() { JPasswordField f = new JPasswordField(); decorate(f); return f; }

    public static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT);
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(180, 42));
        return c;
    }

    public static JPanel labeled(String text, JComponent comp) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = label(text, new Font("Segoe UI", Font.BOLD, 12), SLATE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(comp);
        p.add(Box.createVerticalStrut(14));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static void message(JLabel label, String text, boolean ok) {
        label.setForeground(ok ? PRIMARY_DARK : DANGER);
        label.setText("<html>" + text + "</html>");
    }

    public static RoundedButton button(String text, Color color) { return new RoundedButton(text, color); }

    // ---------- Table ----------
    public static void styleTable(JTable t) {
        t.setFont(FONT);
        t.setForeground(TEXT);
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(220, 252, 231));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setFocusable(false);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 42));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setForeground(MUTED);
                l.setBackground(new Color(248, 250, 252));
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, false, r, c);
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(241, 245, 249)), new EmptyBorder(0, 12, 0, 12)));
                if (!s) l.setBackground(Color.WHITE);
                return l;
            }
        });
    }

    public static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Colored bold text for status cells. */
    public static Color statusColor(String status) {
        switch (status) {
            case "In stock": case "ACTIVE": return PRIMARY_DARK;
            case "Low stock": case "PENDING": case "Needs care": return WARN;
            default: return DANGER; // Expired, Needs repair, DISABLED
        }
    }

    // ---------- Custom painted components ----------
    public static class RoundedButton extends JButton {
        private final Color base;
        private boolean hover;

        RoundedButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(BOLD);
            setForeground(Color.WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 20, 11, 20));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(203, 213, 225) : (hover ? base.darker() : base);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int radius;

        public RoundedPanel(LayoutManager lm, Color fill, int radius) {
            super(lm);
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
