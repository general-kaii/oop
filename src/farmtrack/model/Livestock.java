package farmtrack.model;

/** INHERITANCE: Livestock is an Item (chickens, pigs, goats...). */
public class Livestock extends Item {
    public Livestock(String id, String name, int quantity, String unit, double price, String dateAdded, String detail) {
        super(id, name, quantity, unit, price, dateAdded, detail);
    }
    @Override public String getCategory() { return "Livestock"; }
    @Override public String getDetailLabel() { return "Health"; }
    @Override public int getLowStockLimit() { return 5; }

    /** POLYMORPHISM: livestock shows a health warning too. */
    @Override public String getStatus() {
        String d = getDetail().toLowerCase();
        if (d.contains("sick") || d.contains("injured")) return "Needs care";
        return super.getStatus();
    }
}
