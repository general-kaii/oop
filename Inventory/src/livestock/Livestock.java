package livestock;

import inventoryitem.InventoryItem;

// Here I used inheritance: Livestock gets shared inventory features from InventoryItem.
public class Livestock extends InventoryItem {
    private final String breedOrType;

    public Livestock(String name, int quantity, String unit, String breedOrType) {
        super(name, quantity, unit);
        this.breedOrType = breedOrType;
    }

    // Here I used polymorphism: this method replaces the parent class method.
    @Override
    public String getCategory() {
        return "Livestock";
    }

    @Override
    protected String getDetails() {
        return "Breed/type: " + breedOrType;
    }

    // Needed for saving to the file.
    @Override
    protected String getDetailValue() {
        return breedOrType;
    }
}
