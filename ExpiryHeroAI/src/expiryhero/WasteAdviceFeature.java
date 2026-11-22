package expiryhero;

import java.io.IOException;
import java.util.Locale;

/** Module owner: Yj. Gives three suggestions based on the last seven days of waste records. */
public class WasteAdviceFeature extends AIFeature {
    private final WasteTracker waste;

    /** Use the kitchen's waste tracker to read the current weekly totals. */
    public WasteAdviceFeature(WasteTracker waste) {
        this.waste = waste;
    }

    /** Label waste advice in the display and log. */
    @Override
    public String featureName() {
        return "Waste advice";
    }

    /** Reading the weekly report also refreshes the used and wasted RM totals. */
    @Override
    protected String buildPrompt() throws IOException {
        String report = waste.weeklyReport();
        return "Give a student in Malaysia three short food-waste prevention suggestions. "
                + "Use only these seven-day figures and mention the actual RM totals. "
                + "If data is missing, suggest what to record. Do not invent savings.\n" + report;
    }

    /** Describe one shopping decision, one kitchen habit and one follow-up comparison. */
    @Override
    protected String offlineAnswer() {
        double used = waste.weeklyUsed();
        double wasted = waste.weeklyWasted();
        String facts = String.format(Locale.ROOT,
                "Recorded this week: RM %.2f used, RM %.2f wasted.\n", used, wasted);
        if (used + wasted == 0) {
            return facts + "1. Record the quantity and price the next time you use a batch.\n"
                    + "2. Log any discarded quantity and its unit price the same day.\n"
                    + "3. Review the next seven-day report once it includes purchase values.";
        }
        String shopping = "Keep buying portions you can finish.";
        if (wasted > used) {
            shopping = "Try a smaller pack on the next shopping trip.";
        } else if (wasted > 0) {
            shopping = "Check existing quantities before buying another pack.";
        }
        String cooking = "Plan the next meal around the earliest in-date item in your kitchen.";
        if (used == 0) {
            cooking = "Record the next portion you actually use so the totals include consumption.";
        }
        String review = "Keep recording discarded portions as well as consumption.";
        if (wasted > 0) {
            review = String.format(Locale.ROOT,
                    "Compare next week's discarded value with this week's RM %.2f.", wasted);
        }
        return facts + "1. " + shopping + "\n2. " + cooking + "\n3. " + review;
    }
}
