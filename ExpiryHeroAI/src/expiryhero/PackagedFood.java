package expiryhero;

/** Module owner: Erica. A three-day reminder helps the kitchen plan a packaged-food meal. */
public class PackagedFood extends GroceryItem {
    /** Pass this lot's six input values to the shared food constructor. */
    public PackagedFood(int id, String name, String category, int quantity,
            String expiryDate, double price) {
        super(id, name, category, quantity, expiryDate, price);
    }

    @Override
    public String getStorageTip() {
        return "Read the package instructions for storage after opening.";
    }

    /** Keep the three-day reminder used by the original project. */
    @Override
    public int getWarningDays() {
        return 3;
    }

    /** This spelling is saved in the text file and read back on startup. */
    @Override
    public String getType() {
        return "Packaged";
    }
}
