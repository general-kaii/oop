package farmtrack.model;

import farmtrack.util.Security;

import java.time.LocalDate;

/**
 * ABSTRACTION: Item is an abstract parent for everything stored on the farm.
 * ENCAPSULATION: fields are private, and setters check the values.
 * POLYMORPHISM: children override getCategory(), getLowStockLimit(), getStatus()...
 */
public abstract class Item implements Storable {

    private final String id;
    private String name;
    private int quantity;
    private String unit;
    private double pricePerUnit;
    private final String dateAdded;
    private String detail;

    protected Item(String id, String name, int quantity, String unit, double pricePerUnit,
                   String dateAdded, String detail) {
        this.id = id;
        setName(name);
        setQuantity(quantity);
        setUnit(unit);
        setPricePerUnit(pricePerUnit);
        this.dateAdded = (dateAdded == null || dateAdded.isBlank()) ? LocalDate.now().toString() : dateAdded;
        setDetail(detail);
    }

    // ----- Each child class gives its own answer (POLYMORPHISM) -----
    public abstract String getCategory();
    public abstract String getDetailLabel();
    public abstract int getLowStockLimit();

    /** Default status. A child class can override it (see Supply). */
    public String getStatus() {
        return quantity <= getLowStockLimit() ? "Low stock" : "In stock";
    }

    public double getTotalValue() { return quantity * pricePerUnit; }

    // ----- Getters -----
    public String getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public double getPricePerUnit() { return pricePerUnit; }
    public String getDateAdded() { return dateAdded; }
    public String getDetail() { return detail; }

    // ----- Setters with checking -----
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Item name is required.");
        this.name = Security.clean(name);
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        this.quantity = quantity;
    }

    public void setUnit(String unit) {
        this.unit = (unit == null || unit.isBlank()) ? "pcs" : Security.clean(unit);
    }

    public void setPricePerUnit(double pricePerUnit) {
        if (pricePerUnit < 0) throw new IllegalArgumentException("Price cannot be negative.");
        this.pricePerUnit = pricePerUnit;
    }

    public void setDetail(String detail) {
        this.detail = Security.clean(detail);
    }

    @Override
    public String toFileLine() {
        return String.join("|", getCategory().toUpperCase(), id, name, String.valueOf(quantity),
                unit, String.valueOf(pricePerUnit), dateAdded, detail);
    }
}
