/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.model;

/**
 *
 * @author Chan Xiao Wen = 404 ERROR
 */
import java.time.LocalDate;
public class InventoryManager {
    private FoodItem[] items;
    private int count;

    public InventoryManager() {
        items = new FoodItem[100];
        count = 0;
    }

    // Add food
    public boolean addFood(FoodItem item) {

        for (int i = 0; i < count; i++) {

            if (items[i].getName().equalsIgnoreCase(item.getName())
                    && items[i].getExpiryDate().equals(item.getExpiryDate())) {

                int newQuantity = items[i].getQuantity()
                        + item.getQuantity();

                items[i].setQuantity(newQuantity);

                return true;
            }
        }

        if (count >= items.length) {
            return false;
        }

        items[count] = item;
        count++;

        return true;
    }

    // Display food
    public void displayFood() {

        for (int i = 0; i < count; i++) {

            System.out.println("Name: " + items[i].getName());
            System.out.println("Quantity: " + items[i].getQuantity());
            System.out.println("Expiry Date: " + items[i].getExpiryDate());
            System.out.println("Status: " + items[i].getStatus());
            System.out.println("-------------------");
        }
    }

    // Search food by name and expiry date
    public FoodItem searchFood(String name, LocalDate expiryDate) {

        for (int i = 0; i < count; i++) {

            if (items[i].getName().equalsIgnoreCase(name)
                    && items[i].getExpiryDate().equals(expiryDate)) {

                return items[i];
            }
        }

        return null;
    }

    // Delete food by name and expiry date
    public boolean deleteFood(String name, LocalDate expiryDate) {

        for (int i = 0; i < count; i++) {

            if (items[i].getName().equalsIgnoreCase(name)
                    && items[i].getExpiryDate().equals(expiryDate)) {

                for (int j = i; j < count - 1; j++) {
                    items[j] = items[j + 1];
                }

                items[count - 1] = null;
                count--;

                return true;
            }
        }

        return false;
    }

    // Update quantity by name and expiry date
    public boolean updateQuantity(String name, LocalDate expiryDate,
            int newQuantity) {

        for (int i = 0; i < count; i++) {

            if (items[i].getName().equalsIgnoreCase(name)
                    && items[i].getExpiryDate().equals(expiryDate)) {

                items[i].setQuantity(newQuantity);

                return true;
            }
        }

        return false;
    }

    // Change the date of one batch; merge only when the caller allows it.
    public boolean updateExpiryDate(String name, LocalDate oldDate,
            LocalDate newDate, boolean allowMerge) {
        if (newDate == null) return false;
        FoodItem source = searchFood(name, oldDate);
        if (source == null) return false;
        if (oldDate.equals(newDate)) return true;
        FoodItem target = searchFood(name, newDate);
        if (target != null) {
            long total = (long) target.getQuantity() + source.getQuantity();
            if (!allowMerge || total > Integer.MAX_VALUE) return false;
            if (!deleteFood(name, oldDate)) return false;
            target.setQuantity((int) total);
            return true;
        }
        for (int i = 0; i < count; i++) {
            if (items[i] == source) {
                items[i] = new FoodItem(source.getName(), source.getQuantity(), newDate);
                return true;
            }
        }
        return false;
    }

    // Get total number of food
    public int getCount() {
        return count;
    }

    // Get food by index
    public FoodItem getFoodAt(int index) {

        if (index >= 0 && index < count) {
            return items[index];
        }

        return null;
    }
}
