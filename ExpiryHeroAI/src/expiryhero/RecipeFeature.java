package expiryhero;

import java.util.Locale;

/** Module owner: Yj. Selects up to three use-first batches and offers a meal. */
public class RecipeFeature extends AIFeature {
    private final InventoryManager inventory;
    private final GroceryItem[] lots = new GroceryItem[3];
    private int count;

    /** Use the inventory that the student already has open. */
    public RecipeFeature(InventoryManager inventory) {
        this.inventory = inventory;
    }

    /** Label recipe results in the display and log. */
    @Override
    public String featureName() {
        return "Recipe";
    }

    /** Prepare the eligible lots before trying either the online or the local recipe. */
    @Override
    protected String buildPrompt() {
        selectSoon();
        if (count == 0) {
            return "";
        }
        return "Suggest one simple student meal using only these groceries, earliest first. "
                + "Water and oil are optional. Give a dish, steps and a waste-prevention tip. "
                + "Use the listed quantities. Do not judge food safety by the date alone.\n"
                + describeLots();
    }

    /** Keep existing date order and apply each food type's own warning period. */
    private void selectSoon() {
        GroceryItem[] sorted = inventory.sortedItems();
        int itemCount = inventory.getItemCount();
        count = 0;
        for (int i = 0; i < itemCount && count < lots.length; i++) {
            GroceryItem item = sorted[i];
            long days = item.getDaysUntilExpiry();
            if (item.getQuantity() > 0 && days >= 0 && days <= item.getWarningDays()) {
                lots[count] = item;
                count++;
            }
        }
    }

    private String describeLots() {
        String result = "";
        for (int i = 0; i < count; i++) {
            GroceryItem item = lots[i];
            result += "- " + item.getName() + ", " + GroceryItem.unitsText(item.getQuantity())
                    + ", printed date in " + item.getDaysUntilExpiry() + " day(s).\n";
        }
        return result.trim();
    }

    /** Base a local recipe on the first batch and include the actual candidates. */
    @Override
    protected String offlineAnswer() {
        if (count == 0) {
            return "No in-stock item is within its warning period "
                    + "and still within its printed date.";
        }
        return dish() + "\nCheck the package and storage history first. "
                + "Prepare only the amount you intend to eat.\n\nUse-first batches:\n"
                + describeLots();
    }

    private String dish() {
        String first = lots[0].getName();
        String eggs = find("|egg|eggs|telur|");
        String bread = find("|bread|white bread|wholemeal bread|");
        String tofu = find("|tofu|firm tofu|tauhu|");
        String greens = find("|spinach|kangkung|sawi|bok choy|");
        String fruit = find("|banana|bananas|apple|apples|");
        if (!eggs.isEmpty() && !bread.isEmpty() && (first.equals(eggs) || first.equals(bread))) {
            return "Egg toast\nToast a slice of " + bread + ". Scramble " + eggs
                    + " until fully cooked and serve on the toast.";
        }
        if (!tofu.isEmpty() && !greens.isEmpty() && (first.equals(tofu) || first.equals(greens))) {
            return "Tofu and greens soup\nSimmer cubed " + tofu
                    + " in water following its pack instructions. Add washed, chopped "
                    + greens + " and cook until tender.";
        }
        if (first.equals(eggs)) {
            return "Simple scramble\nBeat a portion of " + eggs
                    + " in a bowl. Stir in a lightly oiled pan until fully cooked.";
        }
        if (first.equals(fruit)) {
            return "Fruit bowl\nWash or peel " + fruit
                    + " as appropriate, remove inedible parts and slice one serving into a bowl.";
        }
        return singleItemMeal(first, tofu, greens, bread);
    }

    private String singleItemMeal(String first, String tofu, String greens, String bread) {
        if (first.equals(tofu)) {
            return "Pan-warmed tofu\nPat a portion of " + tofu + " dry and cut it into cubes. "
                    + "Warm the cubes in a lightly oiled pan and follow the pack directions.";
        }
        if (first.equals(greens)) {
            return "Simple cooked greens\nWash one portion of " + greens
                    + ", cut it into small pieces and cook in a little water until tender.";
        }
        if (first.equals(bread)) {
            return "Toast fingers\nToast a slice of " + bread + ", then cut it into strips.";
        }
        return "Use-first meal plan\nBuild your next meal around " + first
                + ". Follow its storage and preparation instructions, including required cooking.";
    }

    /** The bars mark the ends of complete names so egg cannot match eggplant. */
    private String find(String names) {
        for (int i = 0; i < count; i++) {
            String original = lots[i].getName();
            String exact = "|" + original.trim().toLowerCase(Locale.ROOT) + "|";
            if (names.contains(exact)) {
                return original;
            }
        }
        return "";
    }
}
