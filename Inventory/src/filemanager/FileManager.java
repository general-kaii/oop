package filemanager;

import crop.Crop;
import farmsupply.FarmSupply;
import inventoryitem.InventoryItem;
import livestock.Livestock;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// Lesson 4 (File Handling): all the file work is in this class,
// so Main and MainConsole don't need to repeat the same try...catch blocks.
public class FileManager {
    private static final String FOLDER_NAME = "data";
    private static final String FILE_NAME = "data/inventory.txt";

    // ----- CREATE -----
    // Makes the data folder and inventory.txt if they are not there yet.
    public static void createFile() {
        File folder = new File(FOLDER_NAME);
        if (!folder.exists()) {
            folder.mkdir();
        }

        try {
            File myFile = new File(FILE_NAME);
            // createNewFile() gives true if it made the file, false if it already exists
            if (myFile.createNewFile()) {
                System.out.println("File created: " + myFile.getName());
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    public static boolean fileExists() {
        File myFile = new File(FILE_NAME);
        return myFile.exists();
    }

    // ----- WRITE -----
    // Saves every item. FileWriter without "true" overwrites the old content,
    // which is what we want here because the quantities may have changed.
    // try-with-resources closes the writer by itself, even if there is an error.
    public static void saveAll(ArrayList<InventoryItem> items) {
        new File(FOLDER_NAME).mkdir(); // in case the folder was deleted

        try (FileWriter myWriter = new FileWriter(FILE_NAME)) {
            for (InventoryItem item : items) {
                myWriter.write(item.toFileLine() + "\n");
            }
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    // ----- APPEND -----
    // The "true" in the constructor is append mode, so the old lines are kept
    // and the new item is added at the end.
    public static void appendItem(InventoryItem item) {
        new File(FOLDER_NAME).mkdir();

        try (FileWriter myWriter = new FileWriter(FILE_NAME, true)) {
            myWriter.write(item.toFileLine() + "\n");
            System.out.println("Successfully added the item to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    // ----- READ -----
    // Reads the file line by line with Scanner and turns each line back into an item.
    // An ArrayList is used so the inventory can hold as many items as we want.
    public static ArrayList<InventoryItem> loadItems() {
        ArrayList<InventoryItem> items = new ArrayList<>();
        File myFile = new File(FILE_NAME);
        if (!myFile.exists()) {
            return items;
        }

        try (Scanner myReader = new Scanner(myFile)) {
            while (myReader.hasNextLine()) {
                String line = myReader.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                InventoryItem item = makeItem(line);
                if (item != null) {
                    items.add(item);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return items;
    }

    // Line format: category|name|quantity|unit|detail
    // Returns null if the line is damaged, so the program does not crash.
    private static InventoryItem makeItem(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) {
            return null;
        }

        String category = parts[0];
        String name = parts[1];
        String unit = parts[3];
        String detail = parts[4];
        int quantity;
        try {
            quantity = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            return null;
        }

        if (category.equals("Crop")) {
            return new Crop(name, quantity, unit, detail);
        } else if (category.equals("Livestock")) {
            return new Livestock(name, quantity, unit, detail);
        } else if (category.equals("Farm supply")) {
            return new FarmSupply(name, quantity, unit, detail);
        }
        return null;
    }

    // ----- FILE INFORMATION -----
    public static String getFileInfo() {
        File myFile = new File(FILE_NAME);
        if (!myFile.exists()) {
            return "The save file does not exist yet.";
        }

        String info = "File name: " + myFile.getName();
        info += "\nAbsolute path: " + myFile.getAbsolutePath();
        info += "\nReadable: " + myFile.canRead();
        info += "\nWritable: " + myFile.canWrite();
        info += "\nFile size in bytes: " + myFile.length();

        // list() gives the names of the files inside the folder
        String[] names = new File(FOLDER_NAME).list();
        if (names != null) {
            info += "\nFiles in the " + FOLDER_NAME + " folder: " + names.length;
        }
        return info;
    }

    // ----- DELETE -----
    // Deletes inventory.txt, then tries to delete the data folder too.
    // A folder can only be deleted when it is empty, so delete() gives false if something is still inside.
    public static String deleteSaveFile() {
        File myFile = new File(FILE_NAME);
        if (!myFile.exists()) {
            return "There is no save file to delete.";
        }

        if (myFile.delete()) {
            String message = "Deleted the file: " + myFile.getName();
            File folder = new File(FOLDER_NAME);
            if (folder.delete()) {
                message += "\nDeleted the folder: " + folder.getName();
            }
            return message;
        }
        return "Failed to delete the file.";
    }
}
