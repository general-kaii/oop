package crop;

import inventoryitem.InventoryItem;

// Here I used inheritance: Crop gets shared inventory features from InventoryItem.
public class Crop extends InventoryItem {
    private final String growingSeason;

    public Crop(String name, int quantity, String unit, String growingSeason) {
        super(name, quantity, unit);
        this.growingSeason = growingSeason;
    }

    // Here I used polymorphism: this method replaces the parent class method.
    @Override
    public String getCategory() {
        return "Crop";
    }

    @Override
    protected String getDetails() {
        return "Season: " + growingSeason;
    }
}