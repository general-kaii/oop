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

// Swing version of the Farmer Inventory.
// The window is split into smaller classes, one for each part of the screen:
//   FormPanel (add an item), InventoryPanel (the list), StockPanel (add/remove stock),
//   SummaryPanel (totals and file buttons). Theme keeps the yellow and black colors.
// This file only builds the window and puts those panels together.
public class Main {
    // An ArrayList can grow, so there is no limit on how many items we can store.
    // All the panels share this same list.
    private static final ArrayList<InventoryItem> items = new ArrayList<>();

    private static InventoryPanel inventoryPanel;
    private static SummaryPanel summaryPanel;
    private static StockPanel stockPanel;

    public static void main(String[] args) {
        // Starts the window the safe way for Swing.
        SwingUtilities.invokeLater(Main::createWindow);
    }

    private static void createWindow() {
        Theme.applyToPopups();

        // JFrame = the main application window.
        JFrame frame = new JFrame("Farmer Inventory");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 620);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Theme.LIGHT_ORANGE);

        // File handling: make sure the file exists, then load the saved items.
        FileManager.createFile();
        items.addAll(FileManager.loadItems());

        // Each part of the window is its own class. Main.refreshAll tells them to redraw.
        inventoryPanel = new InventoryPanel(items);
        summaryPanel = new SummaryPanel(frame, items);
        stockPanel = new StockPanel(frame, items, Main::refreshAll);
        FormPanel formPanel = new FormPanel(frame, items, Main::refreshAll);

        // Main panel: holds three smaller panels (nested panels).
        JPanel mainPanel = Theme.newPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(inventoryPanel, BorderLayout.CENTER);
        mainPanel.add(stockPanel, BorderLayout.SOUTH);

        // BorderLayout: the frame is split into NORTH, WEST, CENTER, and SOUTH.
        frame.setLayout(new BorderLayout());
        frame.add(createHeaderPanel(), BorderLayout.NORTH);
        frame.add(summaryPanel, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(createFooterPanel(), BorderLayout.SOUTH);

        refreshAll();
        frame.setVisible(true);
    }

    // Redraws the list, the summary, and the item drop-down.
    private static void refreshAll() {
        inventoryPanel.refresh();
        summaryPanel.refresh();
        stockPanel.refreshItemBox();
    }

    // Header Panel: system title and subtitle.
    private static JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Theme.ORANGE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel title = new JLabel("Farmer Inventory");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Theme.BLACK);

        JLabel subtitle = new JLabel("Track your crops, livestock, and farm supplies");
        subtitle.setForeground(Color.BLACK);

        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    // Footer Panel
    private static JPanel createFooterPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BLACK);

        JLabel label = new JLabel("Farmer Inventory | Data is saved in data/inventory.txt");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(Theme.ORANGE);
        panel.add(label);
        return panel;
    }
}
