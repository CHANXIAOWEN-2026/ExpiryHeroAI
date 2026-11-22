package expiryhero;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Module owner: Yj. Prepare a food-sharing draft for a group chosen by the student. */
public class ShareMessageFeature extends AIFeature {
    private final InventoryManager inventory;
    private final GroceryItem[] lots = new GroceryItem[3];
    private int count;
    private String audience = "";

    /** Read food from the same kitchen as the console and GUI. */
    public ShareMessageFeature(InventoryManager inventory) {
        this.inventory = inventory;
    }

    /** Turn the student's choice into the audience name used in the message. */
    public void setAudience(int choice) {
        if (choice == 1) {
            audience = "roommates";
        } else if (choice == 2) {
            audience = "community group";
        } else {
            throw new InvalidInputException("Choose 1 for roommates or 2 for the community group.");
        }
    }

    /** Label this feature in the screen output and AI log. */
    @Override
    public String featureName() {
        return "Community share";
    }

    /** Ask for an English draft using only the earliest eligible lots. */
    @Override
    protected String buildPrompt() {
        if (audience.isEmpty()) {
            throw new InvalidInputException("Choose who the sharing message is for.");
        }
        count = inventory.findExpiringLots(lots);
        if (count == 0) {
            return "";
        }
        return "Write one short, friendly English message offering free groceries to my "
                + audience + ". Include the listed names, quantities and printed dates: "
                + offerText() + ". Ask readers to message me to arrange collection. "
                + "Do not invent a location or say the food is safe. "
                + "The app adds a reminder to check the food's condition.";
    }

    /** List each selected lot with its actual quantity and printed date. */
    private String offerText() {
        String text = "";
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                text += "; ";
            }
            GroceryItem lot = lots[i];
            text += lot.getName() + " (" + GroceryItem.unitsText(lot.getQuantity())
                    + ", printed date " + lot.getExpiryDate() + ")";
        }
        return text;
    }

    /** Use the same stock details when the AI is offline. */
    @Override
    protected String offlineAnswer() {
        if (count == 0) {
            return "No in-date lots are expiring soon. No sharing draft was saved.";
        }
        return "Hi " + audience + "! Free groceries: " + offerText()
                + ". Please message me to arrange collection.";
    }

    /** Add a condition check and save one dated row for a real sharing draft. */
    @Override
    protected String finishAnswer(String answer) throws IOException {
        if (count == 0) {
            return answer;
        }
        String message = answer.replace('\r', ' ').replace('\n', ' ').trim()
                + " Please check the food's condition and storage history before accepting it.";
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("share_list.txt", StandardCharsets.UTF_8, true))) {
            writer.write(DateHelper.today() + "|" + message);
            writer.newLine();
        }
        return message;
    }
}
