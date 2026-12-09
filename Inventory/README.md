# Farmer Inventory

A small Swing (GUI) inventory tracker for farm goods. It can record crops, livestock, and farm supplies, list current stock, and add or remove quantities.

## Inheritance

`InventoryItem` is the abstract parent class. `Crop`, `Livestock`, and `FarmSupply` inherit its shared name, quantity, unit, and stock operations. Each child overrides category and detail methods, so the inventory list can display different item types through the same `InventoryItem` collection.

Each Java source file is in its own folder under `src`, named for its class. For example, `Main.java` is in `src/main`.

## Swing GUI

`Main.java` now opens a Java Swing window instead of a console menu. The window is built from a `JFrame` using `BorderLayout`, with separate `JPanel`s for the header, summary sidebar, add-item form, inventory list, stock buttons, and footer. The inventory classes (`InventoryItem`, `Crop`, `Livestock`, `FarmSupply`) were only changed a little for file handling (see below). The original console program is kept as `MainConsole.java`.

## Run

Requires JDK 17 or newer. From the `Inventory` folder, compile and run:

```powershell
javac -d bin --source-path src src/main/Main.java
java -cp bin main.Main
```

To run the old console version instead: `javac -d bin --source-path src src/main/MainConsole.java` then `java -cp bin main.MainConsole`.

OR just download the zip folder, then unzip it to your laptop

## File Handling

The inventory is now saved to `data/inventory.txt`, so the items are still there the next time you open the program. All the file code is in `FileManager.java` (folder `src/filemanager`), and both `Main` and `MainConsole` use it.

- **Create** - `createNewFile()` makes the `data` folder and `inventory.txt` when the program starts if they are missing.
- **Read** - `Scanner` reads the file line by line when the program starts and turns each line back into a `Crop`, `Livestock`, or `FarmSupply`.
- **Append** - adding a new item uses `FileWriter` in append mode, so the old lines stay.
- **Write** - adding or removing stock overwrites the file with the new quantities (using try-with-resources).
- **File info** - shows the name, absolute path, size, and if the file can be read or written.
- **Delete** - deletes `inventory.txt`, then the `data` folder if it is empty.

Each line in the file looks like this: `Crop|Corn|60|kg|Summer`

Only a small change was made to the inventory classes: `InventoryItem` got `toFileLine()`, `getName()`, and an abstract `getDetailValue()`, and `Crop`, `Livestock`, and `FarmSupply` each implement `getDetailValue()`.

## Latest changes

- **Unlimited items:** the three item variables were replaced with an `ArrayList`, so the inventory can hold as many items as you want.
- **Unit drop-down:** it can only be chosen from the list now. Typing inside it is not allowed.
- **Growing season for crops:** the text box was replaced with two drop-downs, one for the month (January to December) and one for the season (Rainy, Sunny, Dry, Spring, Summer, Autumn, Winter). The two must be chosen before a crop can be added.
- **Update Stock list:** shows the item number and name, like `1. Corn`.
- **Split into smaller classes:** `Main.java` only builds the window now. Each part of the screen has its own class: `FormPanel` (add an item), `InventoryPanel` (the list), `StockPanel` (add or remove stock), and `SummaryPanel` (totals and file buttons). `GuiHelper` has the popup and number-reading helpers that the panels share.
- **Modern green and cream theme:** shared colors and component styles are in `Theme.java`, including styled text fields, drop-downs, buttons, cards, the header, and the summary sidebar.
