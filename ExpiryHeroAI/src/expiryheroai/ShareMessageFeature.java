package expiryheroai;

import expiryhero.model.FoodItem;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Module owner: Yj. Prepare a food-sharing draft for a group chosen by the student. */
public class ShareMessageFeature extends AIFeature {
    private final FoodItem[] inventory;
    private FoodItem[] lots;
    private boolean explicitSelection;
    private String audience = "";
    private String location="";
    public void setLocation(String state,String district){location=state.trim()+(district.trim().isEmpty()?"":", "+district.trim());}
    private boolean organisation(){return audience.equals("food banks")||audience.equals("charitable organisations");}

    /** Read the food that the student currently sees on the dashboard. */
    public ShareMessageFeature(FoodItem[] inventory) {
        this.inventory = inventory;
    }

    public ShareMessageFeature(FoodItem[] inventory, boolean explicitSelection) {
        this.inventory=inventory; this.explicitSelection=explicitSelection;
    }

    /** Turn the student's choice into the audience name used in the message. */
    public void setAudience(int choice) {
        String[] audiences={"roommates","community group","friends","neighbours","university community","food banks","charitable organisations"};
        if(choice<1||choice>audiences.length)throw new IllegalArgumentException("Choose a valid sharing audience.");
        audience=audiences[choice-1];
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
            throw new IllegalArgumentException("Choose who the sharing message is for.");
        }
        lots = explicitSelection ? java.util.Arrays.stream(inventory).filter(f -> f.getQuantity()>0 && f.getDaysUntilExpiry()>=0).toArray(FoodItem[]::new) : expiringLots(inventory);
        if (lots.length == 0) {
            return "";
        }
        if(organisation())return "Write a short English donation enquiry to an organisation in "+location+". Ask whether it accepts these groceries: "+offerText()+". Ask about acceptance rules and delivery arrangements. Do not name or invent organisations, addresses, contacts or websites. Do not claim food is safe.";
        return "Write one short, friendly English message offering free groceries to my "
                + audience + ". Include the listed names, quantities and printed dates: "
                + offerText() + ". Ask readers to message me to arrange collection. "
                + "Do not invent a location or say the food is safe. "
                + "The app adds a reminder to check the food's condition.";
    }

    /** List each selected lot with its actual quantity and printed date. */
    private String offerText() {
        String text = "";
        for (int i = 0; i < lots.length; i++) {
            if (i > 0) {
                text += "; ";
            }
            FoodItem lot = lots[i];
            text += lot.getName() + " (" + unitsText(lot.getQuantity())
                    + ", printed date " + lot.getExpiryDate() + ")";
        }
        return text;
    }

    /** Use the same stock details when the AI is offline. */
    @Override
    protected String offlineAnswer() {
        if (lots.length == 0) {
            return "No eligible food selected. No sharing draft was saved.";
        }
        if(organisation())return "Hello, I would like to enquire about donating groceries in "+location+": "+offerText()+". Could you confirm whether you accept these items and advise on delivery arrangements?";
        return "Hi " + audience + "! Free groceries: " + offerText()
                + ". Please message me to arrange collection.";
    }

    /** Add a condition check and save one dated row for a real sharing draft. */
    @Override
    protected String finishAnswer(String answer) throws IOException {
        if (lots.length == 0) {
            return answer;
        }
        String message = (explicitSelection ? "Selected offer (inventory verified): " + offerText() + ".\n\n" + answer : answer).replace('\r', ' ').replace('\n', ' ').trim()
                + " Please check the food's condition and storage history before accepting it.";
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("share_list.txt", StandardCharsets.UTF_8, true))) {
            writer.write(LocalDate.now() + "|" + message);
            writer.newLine();
        }
        return message;
    }
}
