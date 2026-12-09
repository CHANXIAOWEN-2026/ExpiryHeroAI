package expiryhero.model;

/**
 *
 * @author Chan Xiao Wen - 404 ERROR
 */
import expiryhero.exception.InvalidFoodException;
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

        // Business rules enforced by the backend (custom exception)
        InventoryManager rules = new InventoryManager();
        LocalDate soon = LocalDate.now().plusDays(2);
        try {
            rules.addFood("", 1, soon);
            System.out.println("FAIL: empty name accepted");
        } catch (InvalidFoodException e) {
            System.out.println("PASS empty name -> " + e.getMessage());
        }
        try {
            rules.addFood("Milk", 0, soon);
            System.out.println("FAIL: quantity 0 accepted");
        } catch (InvalidFoodException e) {
            System.out.println("PASS quantity 0 -> " + e.getMessage());
        }
        try {
            rules.addFood("Milk", 2, soon);
            rules.addFood("MILK", 3, soon);   // same name (case-insensitive) + date merges
            System.out.println("PASS merge -> count " + rules.getCount()
                    + ", quantity " + rules.getFoodAt(0).getQuantity());
            rules.addFood("Milk", Integer.MAX_VALUE, soon);
            System.out.println("FAIL: overflow accepted");
        } catch (InvalidFoodException e) {
            System.out.println("PASS overflow -> " + e.getMessage());
        }

    }
}
