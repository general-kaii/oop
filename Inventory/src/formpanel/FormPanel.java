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

// Form Panel: the "Add an Item" form. (replaces addItem() prompts)
public class FormPanel extends JPanel {
    // The first choice is only a reminder. The user must pick a real one.
    private static final String[] UNITS = {"kg", "bags", "sacks", "tons", "head", "pieces", "boxes", "bottles", "liters", "dozen"};
    private static final String[] MONTHS = {"-- Select month --", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
    private static final String[] SEASONS = {"-- Select season --", "Rainy", "Sunny", "Dry", "Spring", "Summer", "Autumn", "Winter"};

    private final JFrame frame;
    private final ArrayList<InventoryItem> items;
    private final Runnable onChange; // tells Main to redraw the screen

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

        // JRadioButton: choose ONE item type. ButtonGroup makes them exclusive.
        cropRadio = new JRadioButton("Crop", true);
        livestockRadio = new JRadioButton("Livestock");
        supplyRadio = new JRadioButton("Farm supply");
        ButtonGroup typeGroup = new ButtonGroup();

        // Nested panel just for the three radio buttons.
        JPanel typePanel = Theme.newPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JRadioButton[] radios = {cropRadio, livestockRadio, supplyRadio};
        for (JRadioButton radio : radios) {
            radio.setBackground(Theme.LIGHT_ORANGE);
            // Event handling: when a radio button is clicked, change the last label.
            radio.addActionListener(e -> updateDetailLabel());
            typeGroup.add(radio);
            typePanel.add(radio);
        }

        nameField = new JTextField();
        quantityField = new JTextField();

        // JComboBox: pick a unit from a list.
        // setEditable(false) means the user can only choose from the list, not type their own.
        unitBox = new JComboBox<>(UNITS);
        unitBox.setEditable(false);

        detailLabel = new JLabel();
        detailField = new JTextField();

        // For a crop, the growing season is picked with two drop-downs: month and season.
        monthBox = new JComboBox<>(MONTHS);
        seasonBox = new JComboBox<>(SEASONS);
        JPanel cropPanel = Theme.newPanel(new GridLayout(1, 2, 5, 0));
        cropPanel.add(monthBox);
        cropPanel.add(seasonBox);

        // CardLayout shows only ONE panel at a time: the crop drop-downs OR the text field.
        detailCards = new CardLayout();
        detailPanel = Theme.newPanel(detailCards);
        detailPanel.add(cropPanel, "crop");
        detailPanel.add(detailField, "text");
        updateDetailLabel();

        // GridLayout: label on the left, input on the right.
        JPanel fields = Theme.newPanel(new GridLayout(5, 2, 10, 8));
        fields.add(new JLabel("Item type:"));
        fields.add(typePanel);
        fields.add(new JLabel("Item name:"));
        fields.add(nameField);
        fields.add(new JLabel("Quantity:"));
        fields.add(quantityField);
        fields.add(new JLabel("Unit:"));
        fields.add(unitBox);
        fields.add(detailLabel);
        fields.add(detailPanel);

        // Button Panel
        JButton addButton = new JButton("Add Item");
        JButton clearButton = new JButton("Clear");
        Theme.styleButton(addButton);
        Theme.styleButton(clearButton);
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

        // A crop uses the month and season drop-downs. The other types use the text field.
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

        // Same inheritance/polymorphism idea: any of the three can be stored as an InventoryItem.
        InventoryItem item;
        if (cropRadio.isSelected()) {
            item = new Crop(name, quantity, unit, detail);
        } else if (livestockRadio.isSelected()) {
            item = new Livestock(name, quantity, unit, detail);
        } else {
            item = new FarmSupply(name, quantity, unit, detail);
        }
        items.add(item);

        // Append mode keeps the old lines. If the file was deleted, save everything again instead.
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

    // The last form label changes depending on the selected item type.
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
