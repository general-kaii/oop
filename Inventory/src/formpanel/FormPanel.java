package formpanel;

import crop.Crop;
import farmsupply.FarmSupply;
import filemanager.FileManager;
import guihelper.GuiHelper;
import inventoryitem.InventoryItem;
import livestock.Livestock;
import theme.Theme;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;


public class FormPanel extends JPanel {
    
    private static final String[] UNITS = {"kg", "bags", "sacks", "tons", "head", "pieces", "boxes", "bottles", "liters", "dozen"};
    private static final String[] MONTHS = {"-- Select month --", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
    private static final String[] SEASONS = {"-- Select season --", "Rainy", "Sunny", "Dry", "Spring", "Summer", "Autumn", "Winter"};

    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final Runnable onChange; 

    private final JRadioButton cropRadio;
    private final JRadioButton livestockRadio;
    private final JRadioButton supplyRadio;
    private final JTextField nameField;
    private final JTextField quantityField;
    private final JComboBox<String> unitBox;
    private final JLabel detailLabel;
    private final JTextField detailField;
    private final JComboBox<String> monthBox;
    private final JComboBox<String> seasonBox;
    private final JPanel detailPanel;
    private final CardLayout detailCards;

    public FormPanel(JFrame frame, ArrayList<InventoryItem> items, Runnable onChange) {
        super(new BorderLayout(5, 5));
        this.frame = frame;
        this.items = items;
        this.onChange = onChange;
        setBackground(Theme.LIGHT_ORANGE);
        setBorder(Theme.titledBorder("Add an Item"));

        
        cropRadio = new JRadioButton("Crop", true);
        livestockRadio = new JRadioButton("Livestock");
        supplyRadio = new JRadioButton("Farm supply");
        ButtonGroup typeGroup = new ButtonGroup();

        
        JPanel typePanel = Theme.newPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JRadioButton[] radios = {cropRadio, livestockRadio, supplyRadio};
        for (JRadioButton radio : radios) {
            Theme.styleRadio(radio);
            
            radio.addActionListener(e -> updateDetailLabel());
            typeGroup.add(radio);
            typePanel.add(radio);
        }

        nameField = new JTextField();
        quantityField = new JTextField();
        Theme.styleTextField(nameField);
        Theme.styleTextField(quantityField);

        
        
        unitBox = new JComboBox<>(UNITS);
        unitBox.setEditable(false);
        Theme.styleComboBox(unitBox);

        detailLabel = new JLabel();
        detailField = new JTextField();
        Theme.styleTextField(detailField);

        
        monthBox = new JComboBox<>(MONTHS);
        seasonBox = new JComboBox<>(SEASONS);
        Theme.styleComboBox(monthBox);
        Theme.styleComboBox(seasonBox);
        JPanel cropPanel = Theme.newPanel(new GridLayout(1, 2, 5, 0));
        cropPanel.add(monthBox);
        cropPanel.add(seasonBox);

        
        detailCards = new CardLayout();
        detailPanel = Theme.newPanel(detailCards);
        detailPanel.add(cropPanel, "crop");
        detailPanel.add(detailField, "text");
        updateDetailLabel();

        
        JPanel fields = Theme.newPanel(new GridLayout(5, 2, 10, 8));
        fields.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 2, 4, 2));
        JLabel itemTypeLabel = new JLabel("Item type:");
        JLabel itemNameLabel = new JLabel("Item name:");
        JLabel quantityLabel = new JLabel("Quantity:");
        JLabel unitLabel = new JLabel("Unit:");
        Theme.styleLabel(itemTypeLabel);
        Theme.styleLabel(itemNameLabel);
        Theme.styleLabel(quantityLabel);
        Theme.styleLabel(unitLabel);
        Theme.styleLabel(detailLabel);
        fields.add(itemTypeLabel);
        fields.add(typePanel);
        fields.add(itemNameLabel);
        fields.add(nameField);
        fields.add(quantityLabel);
        fields.add(quantityField);
        fields.add(unitLabel);
        fields.add(unitBox);
        fields.add(detailLabel);
        fields.add(detailPanel);

        
        JButton addButton = new JButton("Add Item");
        JButton clearButton = new JButton("Clear");
        Theme.styleButton(addButton);
        Theme.styleSecondaryButton(clearButton);
        addButton.addActionListener(e -> addItem());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = Theme.newPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(clearButton);
        buttons.add(addButton);

        add(fields, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addItem() {
        String name = nameField.getText().trim();
        String unit = String.valueOf(unitBox.getSelectedItem()).trim();

        if (name.isEmpty() || unit.isEmpty()) {
            GuiHelper.showError(frame, "Missing Information", "Please fill in every field.");
            return;
        }

        
        String detail;
        if (cropRadio.isSelected()) {
            if (monthBox.getSelectedIndex() == 0 || seasonBox.getSelectedIndex() == 0) {
                GuiHelper.showError(frame, "Missing Information", "Please choose both a month and a season for the crop.");
                return;
            }
            detail = monthBox.getSelectedItem() + " (" + seasonBox.getSelectedItem() + " season)";
        } else {
            detail = detailField.getText().trim();
            if (detail.isEmpty()) {
                GuiHelper.showError(frame, "Missing Information", "Please fill in every field.");
                return;
            }
        }

        int quantity = GuiHelper.readNumber(quantityField);
        if (quantity <= 0) {
            GuiHelper.showError(frame, "Invalid Quantity", "Enter a whole number greater than zero for the quantity.");
            return;
        }

        
        InventoryItem item;
        if (cropRadio.isSelected()) {
            item = new Crop(name, quantity, unit, detail);
        } else if (livestockRadio.isSelected()) {
            item = new Livestock(name, quantity, unit, detail);
        } else {
            item = new FarmSupply(name, quantity, unit, detail);
        }
        items.add(item);

        
        if (FileManager.fileExists()) {
            FileManager.appendItem(item);
        } else {
            FileManager.saveAll(items);
        }

        onChange.run();
        clearForm();
        GuiHelper.showInfo(frame, "Item Added", "Added: " + item);
    }

    private void clearForm() {
        nameField.setText("");
        quantityField.setText("");
        detailField.setText("");
        unitBox.setSelectedIndex(0);
        monthBox.setSelectedIndex(0);
        seasonBox.setSelectedIndex(0);
        cropRadio.setSelected(true);
        updateDetailLabel();
    }

    
    private void updateDetailLabel() {
        if (cropRadio.isSelected()) {
            detailLabel.setText("Growing season:");
            detailCards.show(detailPanel, "crop");
        } else if (livestockRadio.isSelected()) {
            detailLabel.setText("Breed or animal type:");
            detailCards.show(detailPanel, "text");
        } else {
            detailLabel.setText("What is it used for?");
            detailCards.show(detailPanel, "text");
        }
    }
}
