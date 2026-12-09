package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.data.FileStorage;
import farmtrack.factory.ItemFactory;
import farmtrack.model.Account;
import farmtrack.model.Item;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Overview page: stat cards, category chart, and recent activity. */
public class DashboardPanel extends BasePanel {
    private final JLabel[] values = new JLabel[4];
    private final JLabel[] notes = new JLabel[4];
    private final JLabel[] titles = new JLabel[4];
    private final ChartPanel chart = new ChartPanel();
    private final JPanel activityList = new JPanel();
    private final JPanel alertList = new JPanel();

    public DashboardPanel(AppData data, Account user) {
        super(data, user);
        add(header("Hello, " + firstName(user.getFullName()) + " \uD83D\uDC4B", "Here is what is happening on your farm today."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsRow.setOpaque(false);
        Color[] accents = {Theme.PRIMARY, Theme.INFO, Theme.WARN, new Color(124, 58, 237)};
        for (int i = 0; i < 4; i++) cardsRow.add(statCard(i, accents[i]));
        cardsRow.setPreferredSize(new Dimension(0, 120));
        body.add(cardsRow, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);

        Theme.RoundedPanel chartCard = new Theme.RoundedPanel(new BorderLayout(), Theme.CARD, 18);
        chartCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        chartCard.add(Theme.label("Inventory value by category", Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);
        lower.add(chartCard);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 16));
        right.setOpaque(false);
        right.add(listCard("Alerts", alertList));
        right.add(listCard("Recent activity", activityList));
        lower.add(right);

        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private static String firstName(String full) { return full.trim().split("\\s+")[0]; }

    private Theme.RoundedPanel statCard(int i, Color accent) {
        Theme.RoundedPanel c = new Theme.RoundedPanel(new BorderLayout(0, 4), Theme.CARD, 18);
        c.setBorder(new EmptyBorder(16, 20, 16, 20));
        titles[i] = Theme.label(" ", new Font("Segoe UI", Font.BOLD, 12), Theme.MUTED);
        values[i] = Theme.label("0", new Font("Segoe UI", Font.BOLD, 28), accent);
        notes[i] = Theme.label(" ", Theme.SMALL, Theme.MUTED);
        c.add(titles[i], BorderLayout.NORTH);
        c.add(values[i], BorderLayout.CENTER);
        c.add(notes[i], BorderLayout.SOUTH);
        return c;
    }

    private Theme.RoundedPanel listCard(String title, JPanel list) {
        Theme.RoundedPanel c = new Theme.RoundedPanel(new BorderLayout(0, 8), Theme.CARD, 18);
        c.setBorder(new EmptyBorder(14, 20, 14, 20));
        c.add(Theme.label(title, Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        c.add(list, BorderLayout.CENTER);
        return c;
    }

    @Override
    public void refresh() {
        List<Item> items = data.getItems();
        double total = 0;
        for (Item i : items) total += i.getTotalValue();
        List<Item> alerts = data.lowStockItems();

        titles[0].setText("TOTAL ITEMS");
        values[0].setText(String.valueOf(items.size()));
        notes[0].setText("across all categories");

        titles[1].setText("INVENTORY VALUE");
        values[1].setText(Theme.money(total));
        notes[1].setText("estimated total");

        titles[2].setText("NEEDS ATTENTION");
        values[2].setText(String.valueOf(alerts.size()));
        notes[2].setText("low stock, expired or repair");

        if (user.canManageUsers()) {
            titles[3].setText("ACTIVE USERS");
            values[3].setText(String.valueOf(data.countByStatus(Account.Status.ACTIVE)));
            int pending = data.countByStatus(Account.Status.PENDING);
            notes[3].setText(pending + " waiting for approval");
        } else {
            titles[3].setText("CATEGORIES");
            values[3].setText(String.valueOf(ItemFactory.CATEGORIES.size()));
            notes[3].setText("crop, livestock, equipment, supply");
        }

        // chart data (uses POLYMORPHISM: getCategory() / getTotalValue() work for any Item)
        Map<String, Double> totals = new LinkedHashMap<>();
        for (String c : ItemFactory.CATEGORIES) totals.put(c, 0.0);
        for (Item i : items) totals.merge(i.getCategory(), i.getTotalValue(), Double::sum);
        chart.setData(totals);

        // alerts
        alertList.removeAll();
        if (alerts.isEmpty()) alertList.add(Theme.label("\u2713 Everything looks good.", Theme.FONT, Theme.PRIMARY_DARK));
        for (int k = 0; k < Math.min(4, alerts.size()); k++) {
            Item it = alerts.get(k);
            JLabel l = Theme.label("\u25CF " + it.getName() + " \u2013 " + it.getStatus(), Theme.FONT, Theme.statusColor(it.getStatus()));
            l.setBorder(new EmptyBorder(2, 0, 2, 0));
            alertList.add(l);
        }

        // activity
        activityList.removeAll();
        List<String> logs = FileStorage.readLastLogs(4);
        if (logs.isEmpty()) activityList.add(Theme.label("No activity yet.", Theme.FONT, Theme.MUTED));
        for (String line : logs) {
            JLabel l = Theme.label(line, Theme.SMALL, Theme.SLATE);
            l.setBorder(new EmptyBorder(3, 0, 3, 0));
            activityList.add(l);
        }
        revalidate();
        repaint();
    }

    /** Horizontal bar chart drawn by hand. */
    private static class ChartPanel extends JPanel {
        private Map<String, Double> totals = new LinkedHashMap<>();
        private static final Color[] COLORS = {Theme.PRIMARY, Theme.INFO, Theme.WARN, new Color(124, 58, 237)};

        ChartPanel() { setOpaque(false); }
        void setData(Map<String, Double> t) { totals = t; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            double max = 1;
            for (double v : totals.values()) max = Math.max(max, v);
            int rows = Math.max(1, totals.size());
            int rowH = getHeight() / rows;
            int labelW = 95, valueW = 110;
            int barX = labelW, barW = Math.max(20, getWidth() - labelW - valueW);
            int idx = 0;
            for (Map.Entry<String, Double> e : totals.entrySet()) {
                int y = idx * rowH + rowH / 2;
                g2.setFont(Theme.FONT);
                g2.setColor(Theme.TEXT);
                g2.drawString(e.getKey(), 0, y + 5);
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(barX, y - 10, barW, 20, 20, 20);
                int w = (int) (barW * (e.getValue() / max));
                g2.setColor(COLORS[idx % COLORS.length]);
                if (w > 0) g2.fillRoundRect(barX, y - 10, Math.max(w, 20), 20, 20, 20);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.SMALL);
                g2.drawString(Theme.money(e.getValue()), barX + barW + 10, y + 4);
                idx++;
            }
            g2.dispose();
        }
    }
}
