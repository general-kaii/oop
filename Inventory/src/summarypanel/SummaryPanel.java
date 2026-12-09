package summarypanel;

import filemanager.FileManager;
import guihelper.GuiHelper;
import inventoryitem.InventoryItem;
import theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JFileChooser;
import java.io.File;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.util.ArrayList;


public class SummaryPanel extends JPanel {
    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final JLabel totalLabel;
    private final JLabel cropLabel;
    private final JLabel livestockLabel;
    private final JLabel supplyLabel;
    private final Runnable onChange;

    public SummaryPanel(JFrame frame, ArrayList<InventoryItem> items, String role, Runnable onChange) {
        super(new BorderLayout());
        this.frame = frame;
        this.items = items;
        this.onChange = onChange;
        setPreferredSize(new Dimension(220, 0));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JLabel heading = new JLabel("Summary");
        heading.setFont(Theme.HEADING_FONT);
        heading.setForeground(Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(18, 18, 12, 18));

        totalLabel = new JLabel();
        cropLabel = new JLabel();
        livestockLabel = new JLabel();
        supplyLabel = new JLabel();
        JLabel[] stats = {totalLabel, cropLabel, livestockLabel, supplyLabel};
        for (JLabel label : stats) {
            label.setFont(Theme.BODY_FONT);
            label.setForeground(Theme.TEXT);
            label.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        }

        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 0, 6));
        statsPanel.setBackground(Theme.SURFACE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        statsPanel.add(totalLabel);
        statsPanel.add(cropLabel);
        statsPanel.add(livestockLabel);
        statsPanel.add(supplyLabel);

        
        JButton infoButton = new JButton("File Info");
        JButton deleteButton = new JButton("Delete Save File");
        JButton importButton = new JButton("Import Save File");
        Theme.styleButton(infoButton);
        Theme.styleSecondaryButton(deleteButton);
        Theme.styleSecondaryButton(importButton);
        infoButton.addActionListener(e -> showFileInfo());
        deleteButton.addActionListener(e -> deleteSaveFile());
        importButton.addActionListener(e -> importSaveFile());

        int actionCount = "ADMIN".equalsIgnoreCase(role) ? 3 : 0;
        JPanel actions = new JPanel(new GridLayout(actionCount, 1, 0, 8));
        actions.setBackground(Theme.SURFACE);
        actions.setBorder(BorderFactory.createEmptyBorder(10, 18, 18, 18));
        if ("ADMIN".equalsIgnoreCase(role)) {
            actions.add(infoButton);
            actions.add(importButton);
            actions.add(deleteButton);
        }

        add(heading, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    
    public void refresh() {
        int crops = 0;
        int livestock = 0;
        int supplies = 0;

        for (InventoryItem item : items) {
            
            String category = item.getCategory();
            if (category.equals("Crop")) {
                crops++;
            } else if (category.equals("Livestock")) {
                livestock++;
            } else {
                supplies++;
            }
        }

        totalLabel.setText("Total items: " + items.size());
        cropLabel.setText("Crops: " + crops);
        livestockLabel.setText("Livestock: " + livestock);
        supplyLabel.setText("Farm supplies: " + supplies);
    }

    
    private void showFileInfo() {
        GuiHelper.showInfo(frame, "File Information", FileManager.getFileInfo());
    }

    
    private void deleteSaveFile() {
        int answer = JOptionPane.showConfirmDialog(frame,
                "Delete the save file? The items on screen will stay until you close the program.",
                "Delete File", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        GuiHelper.showInfo(frame, "Delete File", FileManager.deleteSaveFile());
    }

    private void importSaveFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import Inventory File");
        chooser.setApproveButtonText("Import");
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        String result = FileManager.importItems(selectedFile);
        GuiHelper.showInfo(frame, "Import Inventory", result);
        if (result.startsWith("Imported ")) {
            items.clear();
            items.addAll(FileManager.loadItems());
            onChange.run();
        }
    }
}
