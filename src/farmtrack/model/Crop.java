package farmtrack.model;

/** INHERITANCE: Crop is an Item (rice, corn, vegetables...). */
public class Crop extends Item {
    public Crop(String id, String name, int quantity, String unit, double price, String dateAdded, String detail) {
        super(id, name, quantity, unit, price, dateAdded, detail);
    }
    @Override public String getCategory() { return "Crop"; }
    @Override public String getDetailLabel() { return "Harvest date"; }
    @Override public int getLowStockLimit() { return 50; }
}
