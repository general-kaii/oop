package farmsupply;

import inventoryitem.InventoryItem;

// Here I used inheritance: FarmSupply gets shared inventory features from InventoryItem.
public class FarmSupply extends InventoryItem {
    private final String purpose;

    public FarmSupply(String name, int quantity, String unit, String purpose) {
        super(name, quantity, unit);
        this.purpose = purpose;
    }

    // Here I used polymorphism: this method replaces the parent class method.
    @Override
    public String getCategory() {
        return "Farm supply";
    }

    @Override
    protected String getDetails() {
        return "Use: " + purpose;
    }

    // Needed for saving to the file.
    @Override
    protected String getDetailValue() {
        return purpose;
    }
}
