package expiryhero.ai;

import expiryhero.model.FoodItem;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Module owner: Yj. Share the online request, offline fallback and log across all AI features. */
public abstract class AIFeature {
    private final AIHelper ai = new AIHelper();

    /** Name this feature in the display and log. */
    public abstract String featureName();
    /** Build a request from the current kitchen data. */
    protected abstract String buildPrompt() throws IOException;
    /** Give a local answer when the online service is unavailable. */
    protected abstract String offlineAnswer();

    /** Ask ILMU, fall back to a local answer if needed, and log what the user sees. */
    public String run() throws IOException {
        String prompt = buildPrompt();
        String source;
        String answer;
        // Empty input has its own local explanation and does not need a network request.
        String notice = "";
        if (prompt.isEmpty()) {
            source = "Local data check";
            answer = offlineAnswer();
        } else {
            try {
                answer = ai.ask(prompt);
                source = "ILMU online";
            } catch (AIServiceException error) {
                source = "Offline rules";
                notice = error.getMessage() + "\n\n";
                answer = offlineAnswer();
            }
        }
        answer = finishAnswer(answer);
        String shown = source + " | " + featureName() + "\n" + notice + answer;
        saveLog(shown);
        return shown;
    }

    /** Most answers are ready to show. The sharing feature also saves its finished draft. */
    protected String finishAnswer(String answer) throws IOException {
        return answer;
    }

    /** Keep the first three in-date lots by expiry date, using the team's warning rule. */
    protected static FoodItem[] expiringLots(FoodItem[] foods) {
        FoodItem[] sorted = new FoodItem[foods.length];
        int count = 0;
        for (FoodItem food : foods) {
            if (food.getQuantity() > 0 && "Expiring Soon".equals(food.getStatus())) {
                int position = count;
                while (position > 0 && food.getExpiryDate().isBefore(
                        sorted[position - 1].getExpiryDate())) {
                    sorted[position] = sorted[position - 1];
                    position--;
                }
                sorted[position] = food;
                count++;
            }
        }
        FoodItem[] result = new FoodItem[Math.min(count, 3)];
        for (int i = 0; i < result.length; i++) {
            result[i] = sorted[i];
        }
        return result;
    }

    /** Show a singular or plural quantity in the recipe and sharing text. */
    protected static String unitsText(int units) {
        if (units == 1) {
            return "1 unit";
        }
        return units + " units";
    }

    /** Append the full displayed response, including its feature and source. */
    private void saveLog(String shown) throws IOException {
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        FileWriter file = new FileWriter("ai_log.txt", StandardCharsets.UTF_8, true);
        try (BufferedWriter out = new BufferedWriter(file)) {
            out.write("[" + stamp + "] " + shown);
            out.newLine();
            out.newLine();
        }
    }
}
