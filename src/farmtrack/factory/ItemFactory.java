package farmtrack.factory;

import farmtrack.model.Crop;
import farmtrack.model.Equipment;
import farmtrack.model.Item;
import farmtrack.model.Livestock;
import farmtrack.model.Supply;

import java.util.List;

/** Creates the correct Item child class from a category name. */
public final class ItemFactory {
    private ItemFactory() {}

    public static final List<String> CATEGORIES = List.of("Crop", "Livestock", "Equipment", "Supply");

    public static Item create(String category, String id, String name, int qty, String unit,
                              double price, String dateAdded, String detail) {
        switch (category.toLowerCase()) {
            case "crop":      return new Crop(id, name, qty, unit, price, dateAdded, detail);
            case "livestock": return new Livestock(id, name, qty, unit, price, dateAdded, detail);
            case "equipment": return new Equipment(id, name, qty, unit, price, dateAdded, detail);
            case "supply":    return new Supply(id, name, qty, unit, price, dateAdded, detail);
            default: throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    public static String defaultUnit(String category) {
        switch (category.toLowerCase()) {
            case "crop": return "kg";
            case "livestock": return "heads";
            case "equipment": return "units";
            default: return "sacks";
        }
    }

    public static String hint(String category) {
        switch (category.toLowerCase()) {
            case "crop": return "e.g. 2026-12-01";
            case "livestock": return "e.g. Healthy";
            case "equipment": return "e.g. Good / Needs repair";
            default: return "e.g. 2027-06-30";
        }
    }
}
