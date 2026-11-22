package expiryhero;

import java.io.IOException;
import java.time.LocalDate;

/** Module owner: ls. Connect the features to one student's kitchen. */
public class ExpiryHeroAI {
    public final InventoryManager inventory;
    public final WasteTracker waste;
    public final LearningChallenge learning;
    public final AIFeature recipe;
    public final AIFeature wasteAdvice;
    // This feature also lets the student choose the audience before calling run().
    public final ShareMessageFeature share;

    /** Both interfaces receive this object and share its inventory and features. */
    public ExpiryHeroAI() {
        inventory = new InventoryManager();
        waste = new WasteTracker(inventory);
        learning = new LearningChallenge(inventory);
        recipe = new RecipeFeature(inventory);
        wasteAdvice = new WasteAdviceFeature(waste);
        share = new ShareMessageFeature(inventory);
    }

    /** Load five dated lots and record two sample movements for an empty kitchen. */
    public String loadDemoKitchen() throws IOException {
        if (inventory.getItemCount() != 0) {
            throw new InvalidInputException(
                    "Load the demo kitchen only when the inventory is empty.");
        }
        LocalDate today = LocalDate.now();
        GroceryItem[] demo = {
            new FreshFood(1, "Spinach", "Vegetable", 2, today.minusDays(1).toString(), 1.50),
            new FreshFood(2, "Tofu", "Protein", 3, today.plusDays(1).toString(), 3.50),
            new PackagedFood(3, "Bread", "Grain", 2, today.plusDays(2).toString(), 2.80),
            new FrozenFood(4, "Peas", "Vegetable", 2, today.plusDays(8).toString(), 4.00),
            new PackagedFood(5, "Rice", "Grain", 1, today.plusDays(10).toString(), 6.50)
        };
        int demoCount = demo.length;
        for (int i = 0; i < demoCount; i++) {
            if (!inventory.addItem(demo[i])) {
                throw new InvalidInputException("Could not add demo lot: " + demo[i].getName());
            }
        }
        waste.record(2, 1, false);
        waste.record(1, 1, true);
        return "Demo kitchen loaded: 5 lots. Tofu used: " + GroceryItem.unitsText(1)
                + ". Spinach discarded: " + GroceryItem.unitsText(1) + ".";
    }

    /** Keep the original launcher usable. NetBeans F6 starts ConsoleApp directly. */
    public static void main(String[] args) {
        ConsoleApp.main(args);
    }
}
