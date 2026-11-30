/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
public class UsedRecord extends UsageRecord {

    public UsedRecord(String foodName, int quantity, String date) {
        super(foodName, quantity, date);
    }

    @Override
    public String getType() {
        return "USED";
    }

    @Override
    public String toFileString() {
        return "USED|" + foodName + "|" + quantity + "|" + date;
    }
}
