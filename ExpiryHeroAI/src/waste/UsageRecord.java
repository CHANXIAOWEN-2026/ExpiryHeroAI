package waste;

/**
 *
 * @author LI SHAN
 */
public abstract class UsageRecord {
    protected String foodName;
    protected int quantity;
    protected String date;   // format: 2026-11-23

    public UsageRecord(String foodName, int quantity, String date) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.date = date;
    }

    public abstract String getType();         // each subclass must implement this
    public abstract String toFileString();    // each subclass decides how it is written to the file

    public String getFoodName() { 
        return foodName; 
    }
    public int getQuantity()    {
        return quantity; 
    }
    public String getDate()     {
        return date; 
    }
}
