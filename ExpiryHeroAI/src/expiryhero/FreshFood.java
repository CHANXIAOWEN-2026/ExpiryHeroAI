package expiryhero;

/** Module owner: Erica. Fresh food gets a short, two-day use-first reminder. */
public class FreshFood extends GroceryItem {
    /** Pass this lot's six input values to the shared food constructor. */
    public FreshFood(int id, String name, String category, int quantity,
            String expiryDate, double price) {
        super(id, name, category, quantity, expiryDate, price);
    }

    @Override
    public String getStorageTip() {
        return "Follow the label's refrigeration instructions for fresh items.";
    }

    /** A date two days away already appears in the use-first list. */
    @Override
    public int getWarningDays() {
        return 2;
    }

    /** This spelling is saved in the text file and read back on startup. */
    @Override
    public String getType() {
        return "Fresh";
    }
}
