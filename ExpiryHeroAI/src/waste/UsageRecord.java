/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
public abstract class UsageRecord {
    protected String foodName;
    protected int quantity;
    protected String date;   // 格式：2026-11-23

    public UsageRecord(String foodName, int quantity, String date) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.date = date;
    }

    public abstract String getType();         // 子类必须自己实现
    public abstract String toFileString();    // 子类决定怎么写进文件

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
