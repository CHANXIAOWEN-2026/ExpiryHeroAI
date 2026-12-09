package waste;

/**
 *
 * @author LI SHAN
 */
public class WastedRecord extends UsageRecord {
    private double price;
    private String reason;   // e.g. EXPIRED / SPOILED / LEFTOVER

    public WastedRecord(String foodName, int quantity, String date,
                        double price, String reason) {
        super(foodName, quantity, date);
        this.price = price;
        this.reason = reason;
    }

    public double getPrice()  { return price; }
    public String getReason() { return reason; }

    @Override
    public String getType() {
        return "WASTED";
    }

    @Override
    public String toFileString() {
        return "WASTED|" + foodName + "|" + quantity + "|" + date
               + "|" + price + "|" + reason;
    }
}
