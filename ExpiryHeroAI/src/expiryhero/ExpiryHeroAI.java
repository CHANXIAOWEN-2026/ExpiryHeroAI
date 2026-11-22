package expiryhero;

/** Module owner: ls. Connect the features to one student's kitchen. */
public class ExpiryHeroAI {
    public final InventoryManager inventory;
    public final WasteTracker waste;
    public final LearningChallenge learning;
    public final AIFeature recipe;
    public final AIFeature wasteAdvice;

    /** Both interfaces receive this object and share its inventory and features. */
    public ExpiryHeroAI() {
        inventory = new InventoryManager();
        waste = new WasteTracker(inventory);
        learning = new LearningChallenge(inventory);
        recipe = new RecipeFeature(inventory);
        wasteAdvice = new WasteAdviceFeature(waste);
    }

    /** Keep the original launcher usable. NetBeans F6 starts ConsoleApp directly. */
    public static void main(String[] args) {
        ConsoleApp.main(args);
    }
}
