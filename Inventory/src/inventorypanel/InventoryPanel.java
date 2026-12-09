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


public class InventoryPanel extends JPanel {
    private final ArrayList<InventoryItem> items;
    private final JTextArea inventoryArea;

    public InventoryPanel(ArrayList<InventoryItem> items) {
        super(new BorderLayout());
        this.items = items;
        setBackground(Theme.LIGHT_ORANGE);
        setBorder(Theme.titledBorder("Current Inventory"));

        inventoryArea = new JTextArea();
        inventoryArea.setEditable(false);
        inventoryArea.setFont(Theme.BODY_FONT.deriveFont(14f));
        inventoryArea.setBackground(Theme.SURFACE);
        inventoryArea.setForeground(Theme.BLACK);
        inventoryArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        inventoryArea.setLineWrap(true);
        inventoryArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(inventoryArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        add(scrollPane, BorderLayout.CENTER);
    }

    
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
