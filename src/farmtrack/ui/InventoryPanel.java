package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.factory.ItemFactory;
import farmtrack.model.Account;
import farmtrack.model.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Inventory page: search, filter, add, edit, delete. */
public class InventoryPanel extends BasePanel {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Qty", "Unit", "Price", "Total value", "Details", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = Theme.field();
    private final JComboBox<String> filter;
    private final JLabel count = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final JButton editBtn = Theme.button("Edit", Theme.INFO);
    private final JButton deleteBtn = Theme.button("Delete", Theme.DANGER);
    private List<Item> shown = new ArrayList<>();

    public InventoryPanel(AppData data, Account user) {
        super(data, user);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header("Inventory", "Manage your crops, livestock, equipment and supplies."), BorderLayout.WEST);
        JButton add = Theme.button("+  Add item", Theme.PRIMARY);
        add.addActionListener(e -> addItem());
        JPanel addWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        addWrap.setOpaque(false);
        addWrap.add(add);
        top.add(addWrap, BorderLayout.EAST);

        // tools row
        String[] cats = new String[ItemFactory.CATEGORIES.size() + 1];
        cats[0] = "All categories";
        for (int i = 0; i < ItemFactory.CATEGORIES.size(); i++) cats[i + 1] = ItemFactory.CATEGORIES.get(i);
        filter = Theme.combo(cats);

        search.setPreferredSize(new Dimension(280, 42));
        search.putClientProperty("JTextField.placeholderText", "Search...");
        JLabel searchLabel = Theme.label("Search:", Theme.BOLD, Theme.SLATE);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tools.setOpaque(false);
        tools.add(searchLabel);
        tools.add(search);
        tools.add(filter);
        tools.add(editBtn);
        tools.add(deleteBtn);
        deleteBtn.setVisible(user.canDeleteItems());

        JPanel north = new JPanel(new BorderLayout(0, 16));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(tools, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // table
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {80, 180, 100, 60, 70, 100, 120, 200, 110};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer statusR = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setForeground(Theme.statusColor(String.valueOf(v)));
                l.setFont(Theme.BOLD);
                l.setText("\u25CF  " + v);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        };
        table.getColumnModel().getColumn(8).setCellRenderer(statusR);

        add(Theme.scroll(table), BorderLayout.CENTER);
        add(count, BorderLayout.SOUTH);

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
        });
        filter.addActionListener(e -> refresh());
        editBtn.addActionListener(e -> editItem());
        deleteBtn.addActionListener(e -> deleteItem());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editItem(); }
        });
    }

    @Override
    public void refresh() {
        String q = search.getText().trim().toLowerCase();
        String cat = (String) filter.getSelectedItem();
        shown = new ArrayList<>();
        model.setRowCount(0);
        for (Item i : data.getItems()) {
            if (!cat.startsWith("All") && !i.getCategory().equals(cat)) continue;
            String hay = (i.getId() + " " + i.getName() + " " + i.getDetail()).toLowerCase();
            if (!q.isEmpty() && !hay.contains(q)) continue;
            shown.add(i);
            model.addRow(new Object[]{i.getId(), i.getName(), i.getCategory(), i.getQuantity(), i.getUnit(),
                    Theme.money(i.getPricePerUnit()), Theme.money(i.getTotalValue()),
                    i.getDetailLabel() + ": " + i.getDetail(), i.getStatus()});
        }
        count.setText("Showing " + shown.size() + " of " + data.getItems().size() + " items");
    }

    private Item selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item first.", "No item selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return shown.get(row);
    }

    private Frame owner() { return (Frame) SwingUtilities.getWindowAncestor(this); }

    private void addItem() {
        ItemDialog d = new ItemDialog(owner(), data, null);
        d.setVisible(true);
        if (d.wasSaved()) {
            data.log(user, "Added a new item");
            refresh();
        }
    }

    private void editItem() {
        Item it = selected();
        if (it == null) return;
        ItemDialog d = new ItemDialog(owner(), data, it);
        d.setVisible(true);
        if (d.wasSaved()) {
            data.log(user, "Edited " + it.getName() + " (" + it.getId() + ")");
            refresh();
        }
    }

    private void deleteItem() {
        Item it = selected();
        if (it == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + it.getName() + "\"? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            data.removeItem(it);
            data.log(user, "Deleted " + it.getName() + " (" + it.getId() + ")");
            refresh();
        }
    }
}
