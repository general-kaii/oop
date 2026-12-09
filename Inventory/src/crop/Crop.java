package crop;

import inventoryitem.InventoryItem;

/*
 * CLASS: Crop  (a CHILD class, also called a "subclass")
 *
 * WHAT IT DOES: Represents plants the farmer grows, like corn or rice.
 * WHY WE USE IT: A crop has one special thing that other items don't: a growing season.
 * HOW IT WORKS: "extends InventoryItem" means Crop is a kind of InventoryItem.
 *   It automatically gets name, unit, quantity, getName(), addStock(), removeStock(),
 *   toFileLine() and toString() for free. We only write what is NEW or DIFFERENT.
 */
// Here I used inheritance: Crop gets shared inventory features from InventoryItem.
public class Crop extends InventoryItem {
    private final String growingSeason;

      /*
     * CONSTRUCTOR: Crop(name, quantity, unit, growingSeason)
     * WHAT IT DOES: Builds a new Crop object.
     * WHY IT IS USED: So the program can create crops with all their information.
     * HOW IT WORKS: "super(...)" calls the PARENT constructor to store name, quantity
     *   and unit. Then this class stores its own extra value, growingSeason.
     */
    public Crop(String name, int quantity, String unit, String growingSeason) {
        super(name, quantity, unit);
        this.growingSeason = growingSeason;
    }

    // Here I used polymorphism: this method replaces the parent class method.
    /*
     * METHOD: getCategory()
     * WHAT / WHY / HOW: The parent only promised this method (it is abstract).
     *   Here the Crop class keeps the promise and says "my category is Crop".
     *   The screen and the file use this word to know what kind of item it is.
     */
    @Override
    public String getCategory() {
        return "Crop";
    }

    @Override
    protected String getDetails() {
        return "Season: " + growingSeason;
    }

    // Needed for saving to the file.
    @Override
    protected String getDetailValue() {
        return growingSeason;
    }
}
