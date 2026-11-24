/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
public class WastedRecord extends UsageRecord {
    private double price;
    private String reason;   // 例如 EXPIRED / SPOILED / LEFTOVER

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
