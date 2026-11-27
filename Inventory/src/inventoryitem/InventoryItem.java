package inventoryitem;

public abstract class InventoryItem {
    
    private final String name;
    private final String unit;
    private int quantity;

    protected InventoryItem(String name, int quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    
    public abstract String getCategory();

    protected abstract String getDetails();

    
    public abstract String getDetailValue();

    
    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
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

    
    public String toFileLine() {
        return getCategory() + "|" + clean(name) + "|" + quantity + "|" + clean(unit) + "|" + clean(getDetailValue());
    }

    
    private String clean(String text) {
        return text.replace("|", "/");
    }

    @Override
    public String toString() {
        return getCategory() + " | " + name + " | " + quantity + " " + unit + " | " + getDetails();
    }
}