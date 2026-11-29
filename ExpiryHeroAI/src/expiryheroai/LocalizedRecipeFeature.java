package expiryheroai;
import expiryhero.model.FoodItem;
/** Adds display-language instructions without changing recipe validation. */
public final class LocalizedRecipeFeature extends RecipeFeature {
    private final String language;
    public LocalizedRecipeFeature(FoodItem[] inventory, Mode mode, RecipePreferences preferences, boolean useAll, String language) {
        super(inventory, mode, preferences, useAll);
        this.language = language;
    }
    @Override protected String buildPrompt() {
        String base = super.buildPrompt();
        if (base == null || base.trim().isEmpty()) return base;
        return base + "\nWrite TITLE, DESCRIPTION, STEP and TIP values and human-readable cooking amounts in " + language
            + ". Keep all field keys, END, separators, numeric stock quantities, prices and difficulty codes exactly as required above. Keep every ITEM ingredient name unchanged from inventory; for unlisted ingredients use English names for classification. Use ASCII commas only as field separators; do not add commas inside cooking amounts. Never translate the structured field keys. Follow the original stock, budget, food safety and preference constraints. Use a specific dish title only if its defining ingredients are listed. Before returning, check every ingredient mentioned in every STEP against the ITEM list (except permitted water). List every sauce, oil, spice and garnish as an ITEM if used and permitted; otherwise choose a simpler dish. Never refer to unspecified remaining ingredients or unspecified sauce. Give each STEP a short action title followed by precise ingredient names, cooking quantities, heat level, approximate duration and observable doneness where relevant. Keep quantities consistent with ITEM cooking amounts. Use localized measurement words in cooking amounts and steps; never translate the exact ITEM name. Do not invent package sizes. If a requested cuisine cannot be made within the stock and budget, explain the limitation and choose a feasible dish. Use only the selected language for human-readable prose, except exact inventory names where necessary.";
    }
}
