package inventoryitem;

public abstract class InventoryItem {
    // Here I used encapsulation: these fields are private and can only be changed through methods.
    private final String name;
    private final String unit;
    private int quantity;

    protected InventoryItem(String name, int quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Here I used abstraction: each child class must provide these methods.
    public abstract String getCategory();

    protected abstract String getDetails();

    // Added for file handling: the plain detail value (no label) so it can be saved to a file.
    protected abstract String getDetailValue();

    // Needed so the Update Stock drop-down can show the item names.
    public String getName() {
        return name;
    }

    public void addStock(int amount) {
        quantity += amount;
    }

    public boolean removeStock(int amount) {
        if (amount > quantity) {
            return false;
        }
        quantity -= amount;
        return true;
    }

    // Added for file handling: one line of text for the save file, parts are separated by |
    public String toFileLine() {
        return getCategory() + "|" + clean(name) + "|" + quantity + "|" + clean(unit) + "|" + clean(getDetailValue());
    }

    // A | inside a name would break the line when we read it back, so change it to /
    private String clean(String text) {
        return text.replace("|", "/");
    }

    @Override
    public String toString() {
        return getCategory() + " | " + name + " | " + quantity + " " + unit + " | " + getDetails();
    }
}