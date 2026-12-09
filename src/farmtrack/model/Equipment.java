package farmtrack.model;

/** INHERITANCE: Equipment is an Item (tractor, sprayer, tools...). */
public class Equipment extends Item {
    public Equipment(String id, String name, int quantity, String unit, double price, String dateAdded, String detail) {
        super(id, name, quantity, unit, price, dateAdded, detail);
    }
    @Override public String getCategory() { return "Equipment"; }
    @Override public String getDetailLabel() { return "Condition"; }
    @Override public int getLowStockLimit() { return 0; }

    /** POLYMORPHISM: equipment shows repair status. */
    @Override public String getStatus() {
        String d = getDetail().toLowerCase();
        if (d.contains("repair") || d.contains("broken")) return "Needs repair";
        return super.getStatus();
    }
}
