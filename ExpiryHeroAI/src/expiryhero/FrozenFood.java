package expiryhero;

/** Module owner: Erica. A seven-day planning reminder gives time to schedule a frozen item. */
public class FrozenFood extends GroceryItem {
    /** Pass this lot's six input values to the shared food constructor. */
    public FrozenFood(int id, String name, String category, int quantity,
            String expiryDate, double price) {
        super(id, name, category, quantity, expiryDate, price);
    }

    @Override
    public String getStorageTip() {
        return "Keep frozen and follow the pack's thawing instructions.";
    }

    /** A one-week reminder gives the student time to plan a frozen meal. */
    @Override
    public int getWarningDays() {
        return 7;
    }

    /** This spelling is saved in the text file and read back on startup. */
    @Override
    public String getType() {
        return "Frozen";
    }
}
