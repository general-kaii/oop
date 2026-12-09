package main;

import crop.Crop;
import farmsupply.FarmSupply;
import filemanager.FileManager;
import inventoryitem.InventoryItem;
import livestock.Livestock;
import java.util.ArrayList;
import java.util.Scanner;

// Lesson 4 update: items are saved to data/inventory.txt and loaded again when the program starts.
public class MainConsole {
    // An ArrayList can grow, so there is no limit on how many items we can store.
    private static ArrayList<InventoryItem> items = new ArrayList<>();
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        // File handling: create the file if needed, then load the saved items.
        FileManager.createFile();
        loadSavedItems();

        while (running) {
            System.out.println("\n=== Farmer Inventory ===");
            System.out.println("1. Add an item");
            System.out.println("2. View inventory");
            System.out.println("3. Update stock");
            System.out.println("4. File information");
            System.out.println("5. Delete save file");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1":
                    addItem();
                    break;
                case "2":
                    showInventory();
                    break;
                case "3":
                    updateStock();
                    break;
                case "4":
                    System.out.println("\n" + FileManager.getFileInfo());
                    break;
                case "5":
                    deleteSaveFile();
                    break;
                case "6":
                    running = false;
                    break;
                default:
                    System.out.println("Please choose 1, 2, 3, 4, 5, or 6.");
                    break;
            }
        }

        System.out.println("Inventory closed.");
    }

    private static void addItem() {
        System.out.println("\nItem type: 1. Crop  2. Livestock  3. Farm supply");
        System.out.print("Choose a type: ");
        String type = input.nextLine().trim();
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")) {
            System.out.println("Please choose a valid item type.");
            return;
        }

        String name = readText("Item name: ");
        int quantity = readPositiveInteger("Quantity: ");
        String unit = readText("Unit (kg, bags, head, etc.): ");

        InventoryItem item;
        if (type.equals("1")) {
            item = new Crop(name, quantity, unit, readText("Growing season: "));
        } else if (type.equals("2")) {
            item = new Livestock(name, quantity, unit, readText("Breed or animal type: "));
        } else {
            item = new FarmSupply(name, quantity, unit, readText("What is it used for? "));
        }

        items.add(item);

        // Append mode keeps the old lines. If the file was deleted, save everything again instead.
        if (FileManager.fileExists()) {
            FileManager.appendItem(item);
        } else {
            FileManager.saveAll(items);
        }
        System.out.println("Added: " + item);
    }

    private static void showInventory() {
        if (items.isEmpty()) {
            System.out.println("Your inventory is empty.");
            return;
        }

        System.out.println("\n--- Current Inventory ---");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }
    }

    private static void updateStock() {
        if (items.isEmpty()) {
            System.out.println("Add an item before updating stock.");
            return;
        }

        showInventory();
        int itemNumber;
        while (true) {
            itemNumber = readPositiveInteger("Item number to update: ");
            if (itemNumber <= items.size()) {
                break;
            }
            System.out.println("Choose an item number from the list.");
        }

        // One InventoryItem reference can point to a Crop, Livestock, or FarmSupply.
        // This is polymorphism: Java calls the correct child class methods.
        InventoryItem item = items.get(itemNumber - 1);
        System.out.println("1. Add stock  2. Remove stock");
        System.out.print("Choose an action: ");
        String action = input.nextLine().trim();
        int amount = readPositiveInteger("Amount: ");

        if (action.equals("1")) {
            item.addStock(amount);
            FileManager.saveAll(items);
            System.out.println("Updated: " + item);
        } else if (action.equals("2")) {
            if (item.removeStock(amount)) {
                FileManager.saveAll(items);
                System.out.println("Updated: " + item);
            } else {
                System.out.println("There is not enough stock to remove that amount.");
            }
        } else {
            System.out.println("Please choose 1 or 2. No stock was changed.");
        }
    }

    // Reads the saved items from the file when the program starts.
    private static void loadSavedItems() {
        items = FileManager.loadItems();
        if (!items.isEmpty()) {
            System.out.println("Loaded " + items.size() + " saved item(s) from the file.");
        }
    }

    private static void deleteSaveFile() {
        System.out.print("Delete the save file? (y/n): ");
        String answer = input.nextLine().trim();
        if (answer.equalsIgnoreCase("y")) {
            System.out.println(FileManager.deleteSaveFile());
        } else {
            System.out.println("The file was not deleted.");
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    private static int readPositiveInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a whole number greater than zero.");
                continue;
            }
            System.out.println("Enter a whole number greater than zero.");
        }
    }
}