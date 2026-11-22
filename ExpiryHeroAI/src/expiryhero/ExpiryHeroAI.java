package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Module owner: ls (application setup and learning challenge).
 * A student compares printed dates from the same kitchen used by the stock and waste menus.
 */
public class ExpiryHeroAI {
    public final InventoryManager inventory;
    public final WasteTracker waste;
    public final MealPlanner meals;
    private final GroceryItem[] choices = new GroceryItem[3];
    private int choiceCount;
    private boolean waitingForAnswer;

    /** Load one inventory and give a reference to that inventory to both features. */
    public ExpiryHeroAI() throws IOException {
        inventory = new InventoryManager();
        inventory.load();
        waste = new WasteTracker(inventory);
        meals = new MealPlanner(inventory, waste);
    }

    /** Keep the team leader's launcher name. F6 starts the Scanner menu directly. */
    public static void main(String[] args) {
        ConsoleApp.main(args);
    }

    /** Always include the earliest eligible lot; pick the other options from the same stock. */
    public String newQuestion() {
        waitingForAnswer = false;
        choiceCount = 0;
        GroceryItem first = earliestLot();
        int itemCount = inventory.getItemCount();
        if (first == null || itemCount < 2) {
            throw new InvalidInputException("Add two different lots, including one within its printed date.");
        }
        choices[choiceCount++] = first;
        // Begin at a different shelf position each round. Wrap to position zero at the end.
        int start = (int) (Math.random() * itemCount);
        for (int offset = 0; offset < itemCount && choiceCount < choices.length; offset++) {
            int index = (start + offset) % itemCount;
            GroceryItem other = inventory.getItem(index);
            if (other.getId() != first.getId()) {
                choices[choiceCount++] = other;
            }
        }
        shuffleChoices();
        waitingForAnswer = true;
        return questionText();
    }

    /** Skip past dates. ISO dates sort correctly as text because all have the same format. */
    private GroceryItem earliestLot() {
        GroceryItem first = null;
        for (int i = 0; i < inventory.getItemCount(); i++) {
            GroceryItem item = inventory.getItem(i);
            if (item.getDaysUntilExpiry() >= 0) {
                if (first == null || item.getExpiryDate().compareTo(first.getExpiryDate()) < 0) {
                    first = item;
                }
            }
        }
        return first;
    }

    /** Swap each option with a random option to vary the answer order. */
    private void shuffleChoices() {
        for (int i = choiceCount - 1; i > 0; i--) {
            int other = (int) (Math.random() * (i + 1));
            GroceryItem saved = choices[i];
            choices[i] = choices[other];
            choices[other] = saved;
        }
    }

    private String questionText() {
        String question = "Which lot should you use first? Assume storage and condition were checked.";
        for (int i = 0; i < choiceCount; i++) {
            GroceryItem item = choices[i];
            question += "\n" + (i + 1) + ". " + item.getName() + " (#" + item.getId()
                    + ") | printed date " + item.getExpiryDate();
        }
        return question;
    }

    /** A choice number starts at one. Tied earliest dates are equally valid answers. */
    public String answer(int choice) throws IOException {
        if (!waitingForAnswer || choice < 1 || choice > choiceCount) {
            throw new InvalidInputException("Start a question and choose one of its option numbers.");
        }
        GroceryItem selected = choices[choice - 1];
        GroceryItem best = earliestLot();
        if (best == null) {
            waitingForAnswer = false;
            throw new InvalidInputException("No lot is within its printed date now. Start a new question.");
        }
        // Compare the dates because different lots can share the best answer.
        boolean correct = selected.getExpiryDate().equals(best.getExpiryDate());
        saveResult(correct);
        waitingForAnswer = false;
        if (correct) {
            return "Correct. " + selected.getName() + " has the earliest eligible date ("
                    + best.getExpiryDate() + "). Tied dates also count.\n" + score();
        }
        String why = " is dated later.";
        if (selected.getDaysUntilExpiry() < 0) {
            why = " is past its printed date.";
        }
        return "Try again next round. " + selected.getName() + " (" + selected.getExpiryDate() + ")" + why
                + " Use " + best.getName() + " first (" + best.getExpiryDate() + ").\n" + score();
    }

    /** Record only a completed attempt. Merely opening a question does not change the score. */
    private void saveResult(boolean correct) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("progress.txt", StandardCharsets.UTF_8, true))) {
            if (correct) {
                writer.write("1");
            } else {
                writer.write("0");
            }
            writer.newLine();
        }
    }

    /** Count saved answers so the score survives a restart. */
    public String score() throws IOException {
        int correct = 0;
        int attempts = 0;
        File file = new File("progress.txt");
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
                String row = reader.readLine();
                while (row != null) {
                    if (row.equals("1")) {
                        correct++;
                    } else if (!row.equals("0")) {
                        throw new IOException("progress.txt must contain 1 or 0 on each line.");
                    }
                    attempts++;
                    row = reader.readLine();
                }
            }
        }
        return "Learning score: " + correct + " correct / " + attempts + " attempts";
    }
}
