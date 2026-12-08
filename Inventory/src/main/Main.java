package main;

import filemanager.FileManager;
import formpanel.FormPanel;
import inventoryitem.InventoryItem;
import inventorypanel.InventoryPanel;
import stockpanel.StockPanel;
import summarypanel.SummaryPanel;
import theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;






public class Main {
    
    
    private static final ArrayList<InventoryItem> items = new ArrayList<>();

    private static InventoryPanel inventoryPanel;
    private static SummaryPanel summaryPanel;
    private static StockPanel stockPanel;

    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void createWindow() {
        Theme.applyToPopups();

        
        JFrame frame = new JFrame("Farmer Inventory");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 620);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Theme.LIGHT_YELLOW);

        
        FileManager.createFile();
        items.addAll(FileManager.loadItems());

        
        inventoryPanel = new InventoryPanel(items);
        summaryPanel = new SummaryPanel(frame, items);
        stockPanel = new StockPanel(frame, items, Main::refreshAll);
        FormPanel formPanel = new FormPanel(frame, items, Main::refreshAll);

        
        JPanel mainPanel = Theme.newPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(inventoryPanel, BorderLayout.CENTER);
        mainPanel.add(stockPanel, BorderLayout.SOUTH);

        
        frame.setLayout(new BorderLayout());
        frame.add(createHeaderPanel(), BorderLayout.NORTH);
        frame.add(summaryPanel, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(createFooterPanel(), BorderLayout.SOUTH);

        refreshAll();
        frame.setVisible(true);
    }

    
    private static void refreshAll() {
        inventoryPanel.refresh();
        summaryPanel.refresh();
        stockPanel.refreshItemBox();
    }

    
    private static JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Theme.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel title = new JLabel("Farmer Inventory");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Theme.YELLOW);

        JLabel subtitle = new JLabel("Track your crops, livestock, and farm supplies");
        subtitle.setForeground(Color.WHITE);

        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    
    private static JPanel createFooterPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BLACK);

        JLabel label = new JLabel("Farmer Inventory | Data is saved in src/filemanager/inventory.txt");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(Theme.YELLOW);
        panel.add(label);
        return panel;
    }
}
