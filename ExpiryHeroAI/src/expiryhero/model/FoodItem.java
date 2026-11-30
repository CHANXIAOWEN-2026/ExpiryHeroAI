/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.model;

/**
 *
 * @author 404 ERROR
 */
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FoodItem 
{

    private String name;
    private int quantity;
    private LocalDate expiryDate;

    public FoodItem(String name, int quantity, LocalDate expiryDate) {

        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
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
