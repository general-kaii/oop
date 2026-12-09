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
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;


public class StockPanel extends JPanel {
    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final Runnable onChange; 
    private final JComboBox<String> itemBox;
    private final JTextField amountField;

    public StockPanel(JFrame frame, ArrayList<InventoryItem> items, Runnable onChange) {
        super(new BorderLayout());
        this.frame = frame;
        this.items = items;
        this.onChange = onChange;
        setBackground(Theme.LIGHT_ORANGE);
        setBorder(Theme.titledBorder("Update Stock"));

        itemBox = new JComboBox<>();
        itemBox.setPreferredSize(new Dimension(260, 36));
        Theme.styleComboBox(itemBox);
        amountField = new JTextField(8);
        amountField.setPreferredSize(new Dimension(100, 36));
        Theme.styleTextField(amountField);

        JButton addStockButton = new JButton("Add Stock");
        JButton removeStockButton = new JButton("Remove Stock");
        Theme.styleButton(addStockButton);
        Theme.styleSecondaryButton(removeStockButton);
        addStockButton.addActionListener(e -> updateStock(true));
        removeStockButton.addActionListener(e -> updateStock(false));

        JLabel itemLabel = new JLabel("Item:");
        JLabel amountLabel = new JLabel("Amount:");
        Theme.styleLabel(itemLabel);
        Theme.styleLabel(amountLabel);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setOpaque(false);
        controls.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 5, 0, 5);

        gbc.gridx = 0;
        gbc.weightx = 0;
        controls.add(itemLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        controls.add(itemBox, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        controls.add(amountLabel, gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.25;
        controls.add(amountField, gbc);
        gbc.gridx = 4;
        gbc.weightx = 0;
        controls.add(addStockButton, gbc);
        gbc.gridx = 5;
        gbc.weightx = 0;
        controls.add(removeStockButton, gbc);

        add(controls, BorderLayout.CENTER);
    }

    
    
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

        
        InventoryItem item = items.get(itemBox.getSelectedIndex());

        
        if (adding) {
            item.addStock(amount);
        } else if (!item.removeStock(amount)) {
            GuiHelper.showError(frame, "Not Enough Stock", "There is not enough stock to remove that amount.");
            return;
        }

        
        FileManager.saveAll(items);

        amountField.setText("");
        onChange.run();
        GuiHelper.showInfo(frame, "Stock Updated", "Updated: " + item);
    }
}
