package expiryhero;

/** Module owner: Erica. Every food type supplies its own storage tip and reminder period. */
public abstract class FoodItem extends GroceryItem {
    /** Keep one copy of the shared lot fields in GroceryItem. */
    protected FoodItem(int id, String name, String category, int quantity, String expiryDate, double price) {
        super(id, name, category, quantity, expiryDate, price);
    }

    /** Each food type provides the storage instruction shown to the student. */
    @Override
    public abstract String getStorageTip();

    /** Each food type chooses how early the reminder should appear. */
    @Override
    public abstract int getWarningDays();
}
