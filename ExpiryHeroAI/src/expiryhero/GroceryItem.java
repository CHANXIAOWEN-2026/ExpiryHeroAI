package expiryhero;

import java.util.Locale;

/** Module owner: Erica. One stock batch has one printed date and one price per unit in RM. */
public class GroceryItem {
    private final int id;
    private final String name;
    private final String category;
    private int quantity;
    private final String expiryDate;
    private final double price;

    /** The original six-argument contract stays usable for an ordinary grocery. */
    public GroceryItem(int id, String name, String category, int quantity, String expiryDate, double price) {
        if (id < 1) {
            throw new InvalidInputException("A lot ID must be positive.");
        }
        if (!Double.isFinite(price) || price < 0 || price != Math.round(price * 100) / 100.0) {
            throw new InvalidInputException("Use a non-negative price with at most two decimal places.");
        }
        this.id = id;
        this.name = checkedText(name, "Grocery name");
        this.category = checkedText(category, "Category");
        setQuantity(quantity);
        DateHelper.daysLeft(expiryDate);
        this.expiryDate = expiryDate;
        this.price = price;
    }

    /** The vertical bar separates fields in the journal, so a name or category cannot contain it. */
    private static String checkedText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        for (int i = 0; i < value.length(); i++) {
            char letter = value.charAt(i);
            if (letter == '|' || Character.isISOControl(letter)) {
                throw new InvalidInputException(label + " cannot contain a vertical bar or a line break.");
            }
        }
        return value.trim();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public double getPrice() {
        return price;
    }

    /** A zero remaining quantity means that the manager removes this lot. */
    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new InvalidInputException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public long getDaysUntilExpiry() {
        return DateHelper.daysLeft(expiryDate);
    }

    /** Subclasses can start their reminder earlier or later. All past dates share one status. */
    public String getExpiryStatus() {
        long days = getDaysUntilExpiry();
        if (days < 0) {
            return "Past Date";
        }
        if (days <= getWarningDays()) {
            return "Expiring Soon";
        }
        return "Fresh";
    }

    public String getStorageTip() {
        return "Check the storage instructions on the package.";
    }

    public int getWarningDays() {
        return 3;
    }

    public String getType() {
        return "Grocery";
    }

    /** Choose the real food class when the user or a saved row supplies a type name. */
    static GroceryItem fromType(String type, int id, String name, String category,
                                int quantity, String expiry, double price) {
        if ("Fresh".equalsIgnoreCase(type)) {
            return new FreshFood(id, name, category, quantity, expiry, price);
        }
        if ("Packaged".equalsIgnoreCase(type)) {
            return new PackagedFood(id, name, category, quantity, expiry, price);
        }
        if ("Frozen".equalsIgnoreCase(type)) {
            return new FrozenFood(id, name, category, quantity, expiry, price);
        }
        if ("Grocery".equalsIgnoreCase(type)) {
            return new GroceryItem(id, name, category, quantity, expiry, price);
        }
        throw new InvalidInputException("Choose Fresh, Packaged or Frozen.");
    }

    /** A and E have the same seven item fields. The manager already checked the count. */
    static GroceryItem fromFields(String[] fields) {
        int id = Integer.parseInt(fields[1]);
        int units = Integer.parseInt(fields[5]);
        double price = Double.parseDouble(fields[7]);
        return fromType(fields[2], id, fields[3], fields[4], units, fields[6], price);
    }

    String stockRow(String action) {
        return action + "|" + id + "|" + getType() + "|" + name + "|" + category + "|"
                + quantity + "|" + expiryDate + "|" + priceText();
    }

    String movementRow(String action, String date, int units) {
        return action + "|" + date + "|" + id + "|" + name + "|" + units + "|" + priceText();
    }

    public String priceText() {
        return String.format(Locale.ROOT, "%.2f", price);
    }

    /** Use ISO dates to compare dates first, then break a tie with the permanent lot ID. */
    boolean comesBefore(GroceryItem other) {
        int result = expiryDate.compareTo(other.expiryDate);
        return result < 0 || (result == 0 && id < other.id);
    }

    boolean matches(String search) {
        if (search == null || search.trim().isEmpty()) {
            return true;
        }
        String words = "#" + id + " " + name + " " + category + " " + getType()
                + " " + expiryDate + " " + getExpiryStatus();
        return words.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
    }

    String description() {
        return "#" + id + "  " + name + " | " + getType() + " / " + category
                + " | " + quantity + " units at RM " + priceText()
                + " | " + expiryDate + " | " + getExpiryStatus();
    }

    void checkMovement(int units, boolean wasted, String actionDate) {
        if (units < 1 || units > quantity) {
            throw new InvalidInputException("Enter a quantity from 1 to " + quantity + ".");
        }
        if (!wasted && actionDate.compareTo(expiryDate) > 0) {
            throw new InvalidInputException("A past-date lot cannot be recorded as used.");
        }
    }

    /** Replaying yesterday's receipt uses yesterday's date and price. */
    int recordedUnits(String[] fields) {
        DateHelper.daysLeft(fields[1]);
        if (!name.equals(fields[3]) || price != Double.parseDouble(fields[5])) {
            throw new InvalidInputException("The recorded name or price does not match this lot.");
        }
        int units = Integer.parseInt(fields[4]);
        checkMovement(units, fields[0].equals("W"), fields[1]);
        return units;
    }
}
