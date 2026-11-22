package expiryhero;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Module owner: Yj. Shared online request, offline fallback and logging for both features. */
public abstract class AIFeature {
    private final AIHelper ai = new AIHelper();

    /** Name this feature in the display and log. */
    public abstract String featureName();
    protected abstract String buildPrompt() throws IOException;
    protected abstract String offlineAnswer();

    /** Ask ILMU, fall back to a local answer if needed, and log what the user sees. */
    public String run() throws IOException {
        String prompt = buildPrompt();
        String source;
        String answer;
        try {
            answer = ai.ask(prompt);
            source = "ILMU online";
        } catch (AIServiceException error) {
            source = "Offline rules";
            if (prompt.isEmpty()) {
                source = "Local inventory check";
            }
            answer = error.getMessage() + "\n\n" + offlineAnswer();
        }
        String shown = source + " | " + featureName() + "\n" + answer;
        saveLog(shown);
        return shown;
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
