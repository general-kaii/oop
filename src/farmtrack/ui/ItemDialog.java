package farmtrack.ui;

import farmtrack.data.AppData;
import farmtrack.factory.ItemFactory;
import farmtrack.model.Item;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

/** Pop-up window to add a new item or edit an existing one. */
public class ItemDialog extends JDialog {
    private final AppData data;
    private final Item editing; // null = adding new
    private boolean saved = false;

    private final JComboBox<String> category = Theme.combo(ItemFactory.CATEGORIES.toArray(new String[0]));
    private final JTextField name = Theme.field();
    private final JTextField qty = Theme.field();
    private final JTextField unit = Theme.field();
    private final JTextField price = Theme.field();
    private final JTextField detail = Theme.field();
    private final JLabel detailLabel = Theme.label(" ", new Font("Segoe UI", Font.BOLD, 12), Theme.SLATE);
    private final JLabel msg = Theme.label(" ", Theme.SMALL, Theme.DANGER);

    public ItemDialog(Frame owner, AppData data, Item editing) {
        super(owner, editing == null ? "Add item" : "Edit item", true);
        this.data = data;
        this.editing = editing;

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(24, 28, 20, 28));

        JLabel title = Theme.label(editing == null ? "Add new item" : "Edit item", Theme.H1, Theme.TEXT);
        title.setAlignmentX(0f);
        p.add(title);
        p.add(Box.createVerticalStrut(18));

        category.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(Theme.labeled("CATEGORY", category));
        p.add(Theme.labeled("ITEM NAME", name));

        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(0f);
        row.add(Theme.labeled("QUANTITY", qty));
        row.add(Theme.labeled("UNIT", unit));
        row.add(Theme.labeled("PRICE / UNIT", price));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        p.add(row);

        JPanel d = new JPanel();
        d.setOpaque(false);
        d.setLayout(new BoxLayout(d, BoxLayout.Y_AXIS));
        detailLabel.setAlignmentX(0f);
        detail.setAlignmentX(0f);
        detail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        d.add(detailLabel);
        d.add(Box.createVerticalStrut(5));
        d.add(detail);
        d.setAlignmentX(0f);
        p.add(d);
        p.add(Box.createVerticalStrut(8));

        msg.setAlignmentX(0f);
        p.add(msg);
        p.add(Box.createVerticalStrut(10));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(0f);
        JButton cancel = Theme.button("Cancel", Theme.SLATE);
        JButton save = Theme.button(editing == null ? "Add item" : "Save changes", Theme.PRIMARY);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        p.add(buttons);

        category.addActionListener(e -> updateHints());
        if (editing != null) {
            category.setSelectedItem(editing.getCategory());
            category.setEnabled(false); // category cannot change after creation
            name.setText(editing.getName());
            qty.setText(String.valueOf(editing.getQuantity()));
            unit.setText(editing.getUnit());
            price.setText(String.valueOf(editing.getPricePerUnit()));
            detail.setText(editing.getDetail());
        } else {
            qty.setText("0");
            price.setText("0");
            unit.setText(ItemFactory.defaultUnit("Crop"));
            detail.setText(LocalDate.now().toString());
        }
        updateHintsLabelOnly();

        setContentPane(p);
        setSize(480, 600);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void updateHintsLabelOnly() {
        String c = (String) category.getSelectedItem();
        detailLabel.setText(labelFor(c).toUpperCase() + "  (" + ItemFactory.hint(c) + ")");
    }

    /** Changes the label and default unit when the category changes (only when adding). */
    private void updateHints() {
        String c = (String) category.getSelectedItem();
        updateHintsLabelOnly();
        if (editing == null) {
            unit.setText(ItemFactory.defaultUnit(c));
            detail.setText(c.equals("Crop") ? LocalDate.now().toString() : c.equals("Livestock") ? "Healthy"
                    : c.equals("Equipment") ? "Good" : "");
        }
    }

    private String labelFor(String c) {
        // ask a sample child class for its own label (POLYMORPHISM)
        return ItemFactory.create(c, "x", "x", 0, "x", 0, null, "").getDetailLabel();
    }

    private void save() {
        try {
            int q = Integer.parseInt(qty.getText().trim());
            double pr = Double.parseDouble(price.getText().trim());
            if (editing == null) {
                Item item = ItemFactory.create((String) category.getSelectedItem(), data.nextItemId(),
                        name.getText(), q, unit.getText(), pr, null, detail.getText());
                data.addItem(item);
            } else {
                editing.setName(name.getText());
                editing.setQuantity(q);
                editing.setUnit(unit.getText());
                editing.setPricePerUnit(pr);
                editing.setDetail(detail.getText());
                data.saveItems();
            }
            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            Theme.message(msg, "Quantity must be a whole number and price must be a number.", false);
        } catch (IllegalArgumentException ex) {
            Theme.message(msg, ex.getMessage(), false);
        }
    }

    public boolean wasSaved() { return saved; }
}
