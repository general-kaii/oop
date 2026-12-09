package inventorypanel;

import inventoryitem.InventoryItem;
import theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;

// Inventory Panel: shows the list of items. (replaces showInventory())
public class InventoryPanel extends JPanel {
    private final ArrayList<InventoryItem> items;
    private final JTextArea inventoryArea;

    public InventoryPanel(ArrayList<InventoryItem> items) {
        super(new BorderLayout());
        this.items = items;
        setBackground(Theme.LIGHT_ORANGE);
        setBorder(Theme.titledBorder("Current Inventory"));

        // Black background with yellow text.
        inventoryArea = new JTextArea();
        inventoryArea.setEditable(false);
        inventoryArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        inventoryArea.setBackground(Theme.BLACK);
        inventoryArea.setForeground(Theme.ORANGE);

        JScrollPane scrollPane = new JScrollPane(inventoryArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BLACK));
        add(scrollPane, BorderLayout.CENTER);
    }

    // Redraws the list.
    public void refresh() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            text.append(i + 1).append(". ").append(items.get(i)).append("\n");
        }
        if (items.isEmpty()) {
            text.append("Your inventory is empty.");
        }
        inventoryArea.setText(text.toString());
    }
}
