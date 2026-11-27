package main;

import crop.Crop;
import farmsupply.FarmSupply;
import inventoryitem.InventoryItem;
import livestock.Livestock;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class InventoryFile {
    private InventoryFile() {
    }

    static List<InventoryItem> load(Path path) throws IOException {
        List<InventoryItem> items = new ArrayList<>();
        if (Files.notExists(path)) {
            return items;
        }

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int index = 0; index < lines.size(); index++) {
            if (items.size() == 3) {
                throw new IOException("Inventory file contains more than the supported 3 items.");
            }
            try {
                items.add(parseItem(parseCsvLine(lines.get(index))));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid inventory record on line " + (index + 1)
                        + ": " + exception.getMessage(), exception);
            }
        }
        return items;
    }

    static void save(Path path, List<InventoryItem> items) throws IOException {
        List<String> lines = new ArrayList<>();
        for (InventoryItem item : items) {
            if (!(item instanceof Crop)
                    && !(item instanceof Livestock)
                    && !(item instanceof FarmSupply)) {
                throw new IOException("Unsupported inventory item type: " + item.getClass().getName());
            }

            lines.add(toCsvLine(List.of(
                    item.getCategory(),
                    item.getName(),
                    Integer.toString(item.getQuantity()),
                    item.getUnit(),
                    item.getDetailValue()
            )));
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    private static InventoryItem parseItem(List<String> fields) {
        if (fields.size() != 5) {
            throw new IllegalArgumentException("Expected 5 comma-separated values.");
        }

        String category = fields.get(0);
        String name = fields.get(1);
        int quantity;
        try {
            quantity = Integer.parseInt(fields.get(2));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Quantity must be a whole number.", exception);
        }
        String unit = fields.get(3);
        String detail = fields.get(4);
        if (name.isBlank() || unit.isBlank() || detail.isBlank() || quantity <= 0) {
            throw new IllegalArgumentException("Name, unit, and details must be non-empty, and quantity must be positive.");
        }

        return switch (category) {
            case "Crop" -> new Crop(name, quantity, unit, detail);
            case "Livestock" -> new Livestock(name, quantity, unit, detail);
            case "Farm supply" -> new FarmSupply(name, quantity, unit, detail);
            default -> throw new IllegalArgumentException("Unknown item category: " + category);
        };
    }

    private static String toCsvLine(List<String> fields) {
        List<String> escapedFields = new ArrayList<>();
        for (String field : fields) {
            if (field.indexOf(',') >= 0 || field.indexOf('"') >= 0
                    || field.indexOf('\n') >= 0 || field.indexOf('\r') >= 0) {
                escapedFields.add("\"" + field.replace("\"", "\"\"") + "\"");
            } else {
                escapedFields.add(field);
            }
        }
        return String.join(",", escapedFields);
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean quoteClosed = false;

        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (inQuotes) {
                if (character == '"') {
                    if (index + 1 < line.length() && line.charAt(index + 1) == '"') {
                        field.append('"');
                        index++;
                    } else {
                        inQuotes = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(character);
                }
            } else if (quoteClosed) {
                if (character != ',') {
                    throw new IllegalArgumentException("Unexpected character after a quoted value.");
                }
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else if (character == '"' && field.isEmpty()) {
                inQuotes = true;
            } else if (character == '"') {
                throw new IllegalArgumentException("Unexpected quote in an unquoted value.");
            } else {
                field.append(character);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Quoted value was not closed.");
        }
        fields.add(field.toString());
        return fields;
    }
}
