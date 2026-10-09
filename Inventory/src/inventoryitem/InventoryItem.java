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

    @Override
    public String toString() {
        return getCategory() + " | " + name + " | " + quantity + " " + unit + " | " + getDetails();
    }
}