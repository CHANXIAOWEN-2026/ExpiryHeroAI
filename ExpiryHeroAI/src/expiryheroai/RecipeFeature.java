package expiryheroai;

import expiryhero.model.FoodItem;
import java.util.Locale;

/** Module owner: Yj. Selects up to three use-first batches and offers a meal. */
public class RecipeFeature extends AIFeature {
    private final FoodItem[] inventory;
    private FoodItem[] lots;
    public enum Mode { ALL, SOON, FRESH }
    private final Mode mode;
    private final boolean useAll;
    private final RecipePreferences preferences;

    /** Use the inventory that the student already has open. */
    public RecipeFeature(FoodItem[] inventory) {
        this(inventory, Mode.ALL);
    }

    public RecipeFeature(FoodItem[] inventory, Mode mode) {
        this(inventory, mode, RecipePreferences.defaults());
    }

    public RecipeFeature(FoodItem[] inventory, Mode mode, RecipePreferences preferences) {
        this(inventory, mode, preferences, true);
    }

    public RecipeFeature(FoodItem[] inventory, Mode mode, RecipePreferences preferences, boolean useAll) {
        this.useAll = useAll;
        this.preferences = preferences;
        this.inventory = inventory;
        this.mode = mode;
    }

    /** Label recipe results in the display and log. */
    @Override
    public String featureName() {
        return "Recipe";
    }

    /** Prepare the eligible lots before trying either the online or the local recipe. */
    @Override
    protected String buildPrompt() {
        // Both recipe and sharing follow the expiry status used by the inventory.
        lots = eligibleLots(inventory, mode);
        if (lots.length == 0) {
            return "";
        }
        String policy = preferences.pantry == RecipePreferences.Pantry.STRICT ? "Only listed inventory foods. Water for washing does not need an ITEM line." : preferences.pantry == RecipePreferences.Pantry.COMMON ? "Only inventory foods and basic seasonings (salt, sugar, oil, pepper, spices, sauces, water)." : "Inventory foods, basic seasonings and extra groceries allowed.";
        return preferences.prompt() + policy + (useAll ? " Include every eligible food if compatible; use side dishes if useful." : " Choose suitable foods.")
            + " Prioritize earliest expiry. Use only eligible inventory foods; never use excluded or expired foods. Every food used in instructions must be listed. Do not invent ham, eggs or other foods unless allowed and listed. Return plain text, one field per line. Java classifies ingredients, so do NOT use PANTRY, EXTRA or SKIP fields. For inventory food use ITEM: exact food name, whole stock units needed, cooking amount (e.g. ITEM: Milk,1,3 tbsp). Stock units are estimated packages, not grams or millilitres. For unlisted foods use ITEM: name,0,cooking amount. Each ITEM has exactly two commas. The middle field must contain digits only, never the word unit or units. Examples: ITEM: Salt,0,1 tsp; ITEM: Garlic,0,2 cloves; ITEM: Milk,1,3 tbsp (only if Milk is eligible). Never add a fourth field or a category flag. Put each ITEM on its own line. Do not exceed stock or requested servings. If fewer servings explain why. Format:\nTITLE: dish\nDESCRIPTION: description\nMINUTES: integer\nSERVINGS: integer\nDIFFICULTY: Easy\nITEM: name,stock units,cooking amount\nSTEP: instruction (repeat)\nTIP: advice\nEND\nEligible inventory:\n" + describeLots();
    }

    public static FoodItem[] eligibleLots(FoodItem[] inventory, Mode mode) {
        FoodItem[] sorted = new FoodItem[inventory.length];
        int count = 0;
        for (FoodItem f : inventory) {
            if (f == null || f.getQuantity() <= 0 || f.getDaysUntilExpiry() < 0) continue;
            boolean soon = "Expiring Soon".equals(f.getStatus());
            boolean fresh = "Fresh".equals(f.getStatus());
            if (!(soon && mode != Mode.FRESH || fresh && mode != Mode.SOON)) continue;
            int p = count;
            while (p > 0 && f.getExpiryDate().isBefore(sorted[p-1].getExpiryDate())) {
                sorted[p] = sorted[p-1]; p--;
            }
            sorted[p] = f; count++;
        }
        return java.util.Arrays.copyOf(sorted, count);
    }

    public RecipePlan parsePlan(String response) {
        RecipePlan p = RecipePlan.parse(response, lots, inventory, preferences.pantry);
        if(p.servings > preferences.servings) throw new IllegalArgumentException("Too many servings requested by AI");
        return p;
    }

    @Override
    public String run() throws java.io.IOException {
        String first = super.run();
        if (!first.startsWith("ILMU online | Recipe\n")) return first;
        try { parsePlan(first.substring(first.indexOf('\n') + 1)); return first; }
        catch (IllegalArgumentException invalid) {
            String reason = invalid.getMessage() == null ? "Invalid structured format" : invalid.getMessage();
            try {
                String repaired = new AIHelper().ask(buildPrompt() + "\nPrevious attempt failed validation: " + reason
                    + "\nGenerate a new complete recipe using ITEM lines only. Include every ingredient used in steps. End with END.");
                parsePlan(repaired);
                return "ILMU online | Recipe\n" + repaired;
            } catch (AIServiceException | IllegalArgumentException unavailable) { return first; }
        }
    }

    private void checkUnlisted(String entry) {
        String name=entry.split(",",2)[0].trim();
        for(FoodItem f:inventory) if(f!=null && f.getName().trim().equalsIgnoreCase(name))
            throw new IllegalArgumentException("Inventory ingredient must use its eligible ID: "+name);
    }

    /** Describe the selected lots for the prompt and the local recipe. */
    private String describeLots() {
        String result = "";
        for (int i = 0; i < lots.length; i++) {
            FoodItem item = lots[i];
            result += (i+1) + ": " + item.getName() + ", " + unitsText(item.getQuantity())
                    + ", " + item.getStatus() + ", printed date in " + item.getDaysUntilExpiry() + " day(s).\n";
        }
        return result.trim();
    }

    /** Base a local recipe on the first batch and include the actual candidates. */
    @Override
    protected String offlineAnswer() {
        if (lots.length == 0) {
            return "No eligible in-date ingredients for the selected mode.";
        }
        return "Offline idea only: personalised preferences require an online response.\n" + dish() + "\nCheck the package and storage history first. "
                + "Prepare only the amount you intend to eat.\n\nEligible ingredients (earliest first):\n"
                + describeLots();
    }

    /** Choose a dish that uses the earliest eligible item. */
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

    /** Give a simple meal idea when the earliest batch has no matching partner. */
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
        for (int i = 0; i < lots.length; i++) {
            String original = lots[i].getName();
            String exact = "|" + original.trim().toLowerCase(Locale.ROOT) + "|";
            if (names.contains(exact)) {
                return original;
            }
        }
        return "";
    }
}
