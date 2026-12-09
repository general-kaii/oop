package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.model.Account;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main window: dark green sidebar on the left, pages on the right. */
public class DashboardFrame extends JFrame {
    private final AppData data;
    private final Account user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, BasePanel> pages = new LinkedHashMap<>();
    private final Map<String, NavButton> navs = new LinkedHashMap<>();

    public DashboardFrame(AppData data, Account user) {
        this.data = data;
        this.user = user;
        setTitle("FarmTrack - " + user.getFullName());
        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        pages.put("Dashboard", new DashboardPanel(data, user));
        pages.put("Inventory", new InventoryPanel(data, user));
        if (user.canManageUsers()) pages.put("Users", new UsersPanel(data, user)); // POLYMORPHISM in action

        content.setBackground(Theme.BG);
        for (Map.Entry<String, BasePanel> e : pages.entrySet()) content.add(e.getValue(), e.getKey());

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        show("Dashboard");
    }

    private JPanel sidebar() {
        JPanel s = new JPanel();
        s.setBackground(Theme.SIDEBAR);
        s.setPreferredSize(new Dimension(235, 0));
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(new EmptyBorder(26, 16, 20, 16));

        JLabel logo = Theme.label("\uD83C\uDF3E  FarmTrack", new Font("Segoe UI", Font.BOLD, 22), Color.WHITE);
        logo.setBorder(new EmptyBorder(0, 8, 0, 0));
        logo.setAlignmentX(0f);
        s.add(logo);
        s.add(Box.createVerticalStrut(34));

        String[][] items = {{"Dashboard", "\u25A6  Dashboard"}, {"Inventory", "\u2616  Inventory"}, {"Users", "\u263A  Manage Users"}};
        for (String[] it : items) {
            if (!pages.containsKey(it[0])) continue;
            NavButton b = new NavButton(it[1]);
            b.addActionListener(e -> show(it[0]));
            navs.put(it[0], b);
            s.add(b);
            s.add(Box.createVerticalStrut(6));
        }

        s.add(Box.createVerticalGlue());

        // user card
        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 2), new Color(255, 255, 255, 18), 16);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.setAlignmentX(0f);
        card.add(Theme.label(user.getFullName(), Theme.BOLD, Color.WHITE), BorderLayout.NORTH);
        card.add(Theme.label(user.getRole() + "  \u2022  @" + user.getUsername(), Theme.SMALL, new Color(134, 239, 172)), BorderLayout.CENTER);
        s.add(card);
        s.add(Box.createVerticalStrut(12));

        JButton out = Theme.button("Log out", new Color(185, 28, 28));
        out.setAlignmentX(0f);
        out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        out.addActionListener(e -> logout());
        s.add(out);
        return s;
    }

    private void show(String name) {
        pages.get(name).refresh();
        cards.show(content, name);
        navs.forEach((k, b) -> b.setActive(k.equals(name)));
    }

    private void logout() {
        data.log(user, "Logged out");
        new LoginFrame(data).setVisible(true);
        dispose();
    }

    /** Sidebar button that highlights when active. */
    private static class NavButton extends JButton {
        private boolean active;
        private boolean hover;

        NavButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setAlignmentX(0f);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean a) { active = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) { g2.setColor(Theme.PRIMARY); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14); }
            else if (hover) { g2.setColor(new Color(255, 255, 255, 25)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14); }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
