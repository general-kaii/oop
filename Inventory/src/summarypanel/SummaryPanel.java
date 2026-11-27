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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;


public class SummaryPanel extends JPanel {
    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final JLabel totalLabel;
    private final JLabel cropLabel;
    private final JLabel livestockLabel;
    private final JLabel supplyLabel;

    public SummaryPanel(JFrame frame, ArrayList<InventoryItem> items) {
        super(new GridLayout(8, 1, 0, 8));
        this.frame = frame;
        this.items = items;
        setPreferredSize(new Dimension(190, 0));
        setBackground(Theme.YELLOW);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Summary");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));

        totalLabel = new JLabel();
        cropLabel = new JLabel();
        livestockLabel = new JLabel();
        supplyLabel = new JLabel();

        
        JButton infoButton = new JButton("File Info");
        JButton deleteButton = new JButton("Delete Save File");
        Theme.styleButton(infoButton);
        Theme.styleButton(deleteButton);
        infoButton.addActionListener(e -> showFileInfo());
        deleteButton.addActionListener(e -> deleteSaveFile());

        add(heading);
        add(totalLabel);
        add(cropLabel);
        add(livestockLabel);
        add(supplyLabel);
        add(infoButton);
        add(deleteButton);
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
}
