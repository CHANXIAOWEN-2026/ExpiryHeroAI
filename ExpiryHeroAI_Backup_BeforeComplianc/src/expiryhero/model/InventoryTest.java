/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.model;

/**
 *
 * @author Chan Xiao Wen - 404 ERROR
 */
import java.time.LocalDate;
public class InventoryTest {
    public static void main(String[] args) {

        InventoryManager inventory = new InventoryManager();

        // Add 100 different food items
        for (int i = 1; i <= 100; i++) {

            FoodItem food = new FoodItem(
                "Food" + i,
                1,
                LocalDate.now().plusDays(5)
            );

            inventory.addFood(food);
        }

        System.out.println("Total food items: " + inventory.getCount());

        // Try to add the 101st food item
        FoodItem extraFood = new FoodItem(
            "Food101",
            1,
            LocalDate.now().plusDays(5)
        );

        boolean result = inventory.addFood(extraFood);

        System.out.println("Can add 101st food: " + result);
        System.out.println("Final food count: " + inventory.getCount());

    }
}

