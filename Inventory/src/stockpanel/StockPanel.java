package stockpanel;

import filemanager.FileManager;
import guihelper.GuiHelper;
import inventoryitem.InventoryItem;
import theme.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;

// Stock Panel: add or remove stock. (replaces updateStock() prompts)
public class StockPanel extends JPanel {
    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final Runnable onChange; // tells Main to redraw the screen
    private final JComboBox<String> itemBox;
    private final JTextField amountField;

    public StockPanel(JFrame frame, ArrayList<InventoryItem> items, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 10, 5));
        this.frame = frame;
        this.items = items;
        this.onChange = onChange;
        setBackground(Theme.LIGHT_ORANGE);
        setBorder(Theme.titledBorder("Update Stock"));

        itemBox = new JComboBox<>();
        itemBox.setPreferredSize(new Dimension(200, 26));
        amountField = new JTextField(8);

        JButton addStockButton = new JButton("Add Stock");
        JButton removeStockButton = new JButton("Remove Stock");
        Theme.styleButton(addStockButton);
        Theme.styleButton(removeStockButton);
        addStockButton.addActionListener(e -> updateStock(true));
        removeStockButton.addActionListener(e -> updateStock(false));

        add(new JLabel("Item:"));
        add(itemBox);
        add(new JLabel("Amount:"));
        add(amountField);
        add(addStockButton);
        add(removeStockButton);
    }

    // Rebuilds the "Item" drop-down so it matches the items in the list.
    // It remembers which item was selected, so it does not jump back to item 1.
    public void refreshItemBox() {
        int selected = itemBox.getSelectedIndex();
        itemBox.removeAllItems();
        for (int i = 0; i < items.size(); i++) {
            itemBox.addItem((i + 1) + ". " + items.get(i).getName());
        }
        if (selected >= 0 && selected < items.size()) {
            itemBox.setSelectedIndex(selected);
        }
    }

    private void updateStock(boolean adding) {
        if (items.isEmpty()) {
            GuiHelper.showWarning(frame, "No Items", "Add an item before updating stock.");
            return;
        }

        int amount = GuiHelper.readNumber(amountField);
        if (amount <= 0) {
            GuiHelper.showError(frame, "Invalid Amount", "Enter a whole number greater than zero for the amount.");
            return;
        }

        // The combo box position matches the position of the item in the list.
        InventoryItem item = items.get(itemBox.getSelectedIndex());

        // Polymorphism: item may be a Crop, Livestock, or FarmSupply. Java picks the right one.
        if (adding) {
            item.addStock(amount);
        } else if (!item.removeStock(amount)) {
            GuiHelper.showError(frame, "Not Enough Stock", "There is not enough stock to remove that amount.");
            return;
        }

        // The quantity changed, so overwrite the file with the new numbers.
        FileManager.saveAll(items);

        amountField.setText("");
        onChange.run();
        GuiHelper.showInfo(frame, "Stock Updated", "Updated: " + item);
    }
}
