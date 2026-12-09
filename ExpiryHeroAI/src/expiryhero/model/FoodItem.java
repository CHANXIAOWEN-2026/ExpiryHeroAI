package expiryhero.model;

/**
 *
 * @author 404 ERROR
 */
import expiryhero.exception.InvalidFoodException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FoodItem 
{

    private String name;
    private int quantity;
    private LocalDate expiryDate;

    public FoodItem(String name, int quantity, LocalDate expiryDate) {

        // Zero is allowed only for a display snapshot of an exhausted batch.
        if (name == null || name.trim().isEmpty() || expiryDate == null || quantity < 0)
            throw new IllegalArgumentException("Invalid food batch.");
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    /** Business rules for a food batch. Throws InvalidFoodException when a rule is broken. */
    public static void validate(String name, int quantity, LocalDate expiryDate) throws InvalidFoodException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidFoodException("Food name cannot be empty.");
        }
        if (quantity <= 0) {
            throw new InvalidFoodException("Quantity must be greater than zero.");
        }
        if (expiryDate == null) {
            throw new InvalidFoodException("Please use YYYY-MM-DD for expiry date.");
        }
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    // Update quantity
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        this.quantity = quantity;
    }

    public long getDaysUntilExpiry() {

        return ChronoUnit.DAYS.between(
                LocalDate.now(), expiryDate);
    }

    public String getStatus() {

        long days = getDaysUntilExpiry();

        if (days < 0) {
            return "Expired";
        } else if (days <= expiryhero.settings.ExpiryPreferences.getAlertDays()) {
            return "Expiring Soon";
        } else {
            return "Fresh";
        }
    }
}
