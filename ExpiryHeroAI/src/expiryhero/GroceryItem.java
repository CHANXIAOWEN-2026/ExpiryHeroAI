package expiryhero;

import java.time.LocalDate;
import java.util.Locale;

/** Module owner: Erica. One batch has a name, an amount and a date from its packaging. */
public class GroceryItem {
    private final int id;
    private final String name;
    private final String category;
    private int quantity;
    private final String expiryDate;
    private final double price;

    /** User interfaces pass the printed date as YYYY-MM-DD text. */
    public GroceryItem(int id, String name, String category, int quantity,
            String expiryDate, double price) {
        if (id < 1) {
            throw new InvalidInputException("A lot ID must be positive.");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new InvalidInputException("Enter a non-negative price.");
        }
        this.id = id;
        this.name = checkedText(name, "Grocery name");
        this.category = checkedText(category, "Category");
        setQuantity(quantity);
        DateHelper.daysLeft(expiryDate);
        this.expiryDate = expiryDate;
        this.price = price;
    }

    /** Accept the group leader's LocalDate example and reuse the same text constructor. */
    public GroceryItem(int id, String name, String category, int quantity,
            LocalDate expiryDate, double price) {
        this(id, name, category, quantity, expiryDate.toString(), price);
    }

    private static String checkedText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
            throw new InvalidInputException(label + " must fit in one text-file field.");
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

    /** Set the number of units remaining in an active lot. */
    public final void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new InvalidInputException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public int getDaysUntilExpiry() {
        return DateHelper.daysLeft(expiryDate);
    }

    /** Today is day zero. The actual food type supplies its own warning period. */
    public String getExpiryStatus() {
        int days = getDaysUntilExpiry();
        if (days < 0) {
            return "Past Date";
        }
        if (days <= getWarningDays()) {
            return "Expiring Soon";
        }
        return "OK";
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

    /** Rebuild the same food type when reading the seven fields from the inventory. */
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

    static GroceryItem fromFields(String[] fields) {
        int id = Integer.parseInt(fields[0]);
        int units = Integer.parseInt(fields[4]);
        double price = Double.parseDouble(fields[6]);
        return fromType(fields[1], id, fields[2], fields[3], units, fields[5], price);
    }

    String stockRow() {
        return id + "|" + getType() + "|" + name + "|" + category + "|"
                + quantity + "|" + expiryDate + "|" + Double.toString(price);
    }

    /** Display the unit price with two decimal places for ringgit. */
    public String priceText() {
        return String.format(Locale.ROOT, "%.2f", price);
    }

    /** Use the singular label for one food unit and the plural for every other count. */
    static String unitsText(long count) {
        if (count == 1) {
            return "1 unit";
        }
        return count + " units";
    }

    boolean comesBefore(GroceryItem other) {
        int result = expiryDate.compareTo(other.getExpiryDate());
        if (result == 0) {
            return id < other.getId();
        }
        return result < 0;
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
                + " | " + unitsText(quantity) + " at RM " + priceText()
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
}
