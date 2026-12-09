package farmtrack.model;

import java.time.LocalDate;

/** INHERITANCE: Supply is an Item (fertilizer, seeds, feeds, pesticide...). */
public class Supply extends Item {
    public Supply(String id, String name, int quantity, String unit, double price, String dateAdded, String detail) {
        super(id, name, quantity, unit, price, dateAdded, detail);
    }
    @Override public String getCategory() { return "Supply"; }
    @Override public String getDetailLabel() { return "Expiry date"; }
    @Override public int getLowStockLimit() { return 20; }

    /** POLYMORPHISM: supplies can expire. */
    @Override public String getStatus() {
        try {
            if (!getDetail().isBlank() && LocalDate.parse(getDetail()).isBefore(LocalDate.now())) return "Expired";
        } catch (Exception ignored) { /* detail is not a date, so skip */ }
        return super.getStatus();
    }
}
