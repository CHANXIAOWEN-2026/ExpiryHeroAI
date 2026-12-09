package expiryheroai;
import expiryheroai.RecipeArrays.*;

import expiryhero.model.FoodItem;
import java.util.Locale;
import java.math.BigDecimal;

/** Module owner: Yj. Selects up to three use-first batches and offers a meal. */
public class RecipeFeature extends AIFeature {
    private final FoodItem[] inventory;
    private FoodItem[] lots;
    public enum Mode { ALL, SOON, FRESH, LANGUAGE }
    private final Mode mode;
    private final boolean useAll;
    private final RecipePreferences preferences;
    protected String askRecipe(String prompt) throws AIServiceException { return new AIHelper().ask(prompt); }
    private static String key(String name) { return name.trim().toLowerCase(Locale.ROOT); }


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

    /** Keeps only the batches the user ticked as preferred ingredients (plain loop). */
    private FoodItem[] onlyPreferred(FoodItem[] source) {
        FoodItem[] kept = new FoodItem[source.length];
        int n = 0;
        for (FoodItem x : source) {
            if (preferences.preferred().contains(x.getName().trim().toLowerCase(Locale.ROOT))) {
                kept[n++] = x;
            }
        }
        return java.util.Arrays.copyOf(kept, n);
    }

    /** Prepare the eligible lots before trying either the online or the local recipe. */
    @Override
    protected String buildPrompt() {
        // Both recipe and sharing follow the expiry status used by the inventory.
        lots = eligibleLots(inventory, mode, ingredientLanguage());
        if (preferences.pantry == RecipePreferences.Pantry.SELECTED && !preferences.preferred().isEmpty()) lots = onlyPreferred(lots);
        Unique<String> eligible=new Unique<>(); for(FoodItem f:lots)eligible.add(f.getName().trim().toLowerCase(Locale.ROOT));
        if(!eligible.containsAll(preferences.preferred()))throw new IllegalArgumentException("Preferred ingredients are no longer available. Review your selection.");
        if (lots.length == 0) {
            return "";
        }
        String policy = preferences.pantry == RecipePreferences.Pantry.STRICT ? "Only listed inventory foods. Water for washing does not need an ITEM line." : (preferences.pantry == RecipePreferences.Pantry.COMMON || preferences.pantry == RecipePreferences.Pantry.SELECTED) ? "Only inventory foods and basic seasonings (salt, sugar, oil, pepper, spices, sauces, water)." : preferences.pantry == RecipePreferences.Pantry.AI ? "Choose the best coherent combination yourself; prioritize eligible inventory and minimize purchases. Basic seasonings and extra groceries allowed." : "Inventory foods, basic seasonings and extra groceries allowed.";
        if (requiresGroceries()) policy += " PURCHASE MODE: Prefer 1 to 3 useful complementary meal ingredients (not basic seasonings) not already in inventory, with positive estimated RM prices and actual use in cooking steps. If no useful affordable grocery is available, an inventory-based recipe is acceptable. Choose affordable quantities within the budget; do not spend the entire budget unnecessarily. If no feasible purchase exists, do not invent prices.";
        return preferences.prompt() + policy + (useAll ? " Include every eligible food if compatible; use side dishes if useful." : " Choose suitable foods.")
            + " Prioritize earliest expiry. Use only eligible inventory foods; never use excluded or expired foods. Every ingredient used in any STEP should have its own ITEM line, including sugar, salt, oil, spices and sauces, even tiny or optional amounts. Before returning, cross-check every STEP against ITEM lines. Never say add sugar or season to taste unless the specific seasoning and amount are listed. If a seasoning is not permitted, omit it from both ingredients and steps. Do not invent ham, eggs or other foods unless allowed and listed. Return plain text, one field per line. Java classifies ingredients, so do NOT use PANTRY, EXTRA or SKIP fields. For inventory food use ITEM: exact food name, whole stock units needed, cooking amount (e.g. ITEM: Milk,1,3 tbsp). Stock units are estimated packages, not grams or millilitres. For unlisted foods use ITEM: name,0,cooking amount. This is mandatory even when cooking quantity is positive. Example in Chinese mode: ITEM: Oil,0,1 汤匙 followed by NAME: Oil,油. Never use ITEM: 油,1,1 汤匙 unless 油 is the exact eligible inventory name. Each ITEM has exactly two commas. The middle field must contain digits only, never the word unit or units. Examples: ITEM: Salt,0,1 tsp; ITEM: Garlic,0,2 cloves; ITEM: Milk,1,3 tbsp (only if Milk is eligible). Never add a fourth field or a category flag. For each extra grocery (not inventory or common seasoning), add exactly one PRICE: exact ingredient name,estimated total RM cost for the quantity required (numeric, e.g. PRICE: Cooking cream,5.50). Do not add PRICE for inventory or assumed seasonings. Basic seasonings are assumed available and must not be priced unless the user explicitly requests to buy that seasoning. Use these canonical English pantry names (translated aliases are accepted by Java): " + RecipePlan.seasoningPrompt() + ". All other non-inventory ITEM names require a positive PRICE. Estimate the cost of the required quantity in Malaysian ringgit yourself; do not ask the user for prices. Use a realistic positive estimate rounded to two decimal places, without currency symbols. Sum all additional estimates before answering and choose cheaper groceries if needed. These are approximate ingredient-quantity costs, not verified retail pack prices. Copy the exact ITEM name into PRICE, never the translated NAME. Example for an extra grocery: ITEM: Chicken,0,200 g followed by PRICE: Chicken,5.00. Place all PRICE lines before END. Estimate realistic Malaysian prices, not verified prices. Respect any shopping budget or ingredient preferences in special requests; never use expired or discarded food. Put each ITEM on its own line. Do not exceed stock or requested servings. If fewer servings explain why. Format:\nTITLE: dish\nDESCRIPTION: description\nMINUTES: integer\nSERVINGS: integer\nDIFFICULTY: Easy\nITEM: name,stock units,cooking amount\nSTEP: instruction (repeat)\nTIP: advice\nEND\nEligible inventory:\n" + describeLots();
    }

    protected String ingredientLanguage() { return "en"; }
    public static FoodItem[] eligibleLots(FoodItem[] inventory, Mode mode) {
        return eligibleLots(inventory, mode, "en");
    }
    public static boolean matchesLanguage(String name, String language) {
        boolean found = false;
        for (int cp : name.codePoints().toArray()) {
            if (!Character.isLetter(cp)) continue;
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);
            Character.UnicodeScript expected = "zh".equals(language) ? Character.UnicodeScript.HAN : "ta".equals(language) ? Character.UnicodeScript.TAMIL : Character.UnicodeScript.LATIN;
            if (script != expected) return false;
            found = true;
        }
        return found;
    }
    public static FoodItem[] eligibleLots(FoodItem[] inventory, Mode mode, String language) {
        FoodItem[] sorted = new FoodItem[inventory.length];
        int count = 0;
        for (FoodItem f : inventory) {
            if (f == null || f.getQuantity() <= 0 || f.getDaysUntilExpiry() < 0) continue;
            if (mode == Mode.LANGUAGE && !matchesLanguage(f.getName(), language)) continue;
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

    private boolean requiresGroceries() {
        return preferences.pantry == RecipePreferences.Pantry.EXTRA && (preferences.budget == null || preferences.budget.signum() > 0);
    }

    private Unique<String> requestedSeasoningPurchases() {
        Unique<String> result = new Unique<>();
        if (preferences.pantry != RecipePreferences.Pantry.EXTRA && preferences.pantry != RecipePreferences.Pantry.AI) return result;
        // Explicit syntax avoids interpreting "do not buy salt" as a purchase.
        for (String part : preferences.request.split("[;\\n]")) {
            String value = part.trim().toLowerCase(Locale.ROOT);
            if (!value.startsWith("buy:") && !value.startsWith("purchase:")) continue;
            for (String name : value.substring(value.indexOf(':')+1).split(",")) {
                String canonical = RecipePlan.canonicalSeasoning(name.trim());
                if (canonical != null) result.add(canonical);
            }
        }
        return result;
    }

    public RecipePlan parsePlan(String response) {
        RecipePlan p = RecipePlan.parse(response, lots, inventory, preferences.pantry == RecipePreferences.Pantry.EXTRA && preferences.budget != null && preferences.budget.signum() == 0 ? RecipePreferences.Pantry.COMMON : preferences.pantry, requestedSeasoningPurchases());
        if(p.servings > preferences.servings) throw new IllegalArgumentException("Too many servings requested by AI");
        Unique<String> used=new Unique<>(); for(RecipePlan.Usage u:p.usage)if(u.used>0)used.add(u.food.getName().trim().toLowerCase(Locale.ROOT));
        if(preferences.pantry == RecipePreferences.Pantry.SELECTED && !preferences.preferred().isEmpty() && !preferences.preferred().containsAll(used)) throw new IllegalArgumentException("Unselected inventory ingredient");
        if(!used.containsAll(preferences.preferred()))throw new IllegalArgumentException("Missing mandatory preferred ingredients: "+preferences.preferred());
        if(preferences.budget!=null && p.additionalCost().compareTo(preferences.budget)>0)throw new IllegalArgumentException("Estimated additional cost exceeds RM "+preferences.budget);
        if(preferences.budget!=null && preferences.budget.signum()==0 && !p.extra.isEmpty())throw new IllegalArgumentException("No additional purchases permitted");
        
        return p;
    }

    @Override
    public String run() throws java.io.IOException {

        
        String first = super.run();
        if (!first.startsWith("ILMU online | Recipe\n")) return first;
        try { parsePlan(first.substring(first.indexOf('\n') + 1)); return first; }
        catch (IllegalArgumentException invalid) {
            String reason = invalid.getMessage() == null ? "Invalid structured format" : invalid.getMessage();
            return "Recipe validation failed: " + reason;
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
        Unique<String> eligible=new Unique<>(); for(FoodItem f:lots)eligible.add(f.getName().trim().toLowerCase(Locale.ROOT));
        if(!eligible.containsAll(preferences.preferred()))throw new IllegalArgumentException("Preferred ingredients are no longer available. Review your selection.");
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
