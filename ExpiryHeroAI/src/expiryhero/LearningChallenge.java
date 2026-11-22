package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Module owner: ls. Ask which grocery lot the student should use first. */
public class LearningChallenge {
    private final InventoryManager inventory;
    private final GroceryItem[] choices = new GroceryItem[3];
    private int choiceCount;
    private GroceryItem firstToUse;
    private boolean waitingForAnswer;

    /** Read possible answers from the same inventory that the student can see. */
    public LearningChallenge(InventoryManager inventory) {
        this.inventory = inventory;
    }

    /** Find the first in-date lot, add up to two other lots, then show the question. */
    public String newQuestion() {
        waitingForAnswer = false;
        firstToUse = findFirstToUse();
        if (inventory.getItemCount() < 2 || firstToUse == null) {
            throw new InvalidInputException(
                    "Add two different lots, including one within its printed date.");
        }

        choices[0] = firstToUse;
        choiceCount = 1;
        for (int i = 0; i < inventory.getItemCount() && choiceCount < choices.length; i++) {
            GroceryItem lot = inventory.getItem(i);
            if (lot.getId() != firstToUse.getId()) {
                choices[choiceCount] = lot;
                choiceCount++;
            }
        }

        moveFirstChoice();
        waitingForAnswer = true;
        return questionText();
    }

    /** The inventory already knows how to sort by date. Skip past-date lots. */
    private GroceryItem findFirstToUse() {
        GroceryItem[] ordered = inventory.sortedItems();
        int lotCount = ordered.length;
        for (int i = 0; i < lotCount; i++) {
            if (ordered[i].getDaysUntilExpiry() >= 0) {
                return ordered[i];
            }
        }
        return null;
    }

    /** Swap the first option with a random position so its number can change. */
    private void moveFirstChoice() {
        int position = (int) (Math.random() * choiceCount);
        GroceryItem other = choices[position];
        choices[position] = choices[0];
        choices[0] = other;
    }

    /** Number the visible options from 1, while Java array positions start at 0. */
    private String questionText() {
        String question = "Which lot should you use first?";
        question += " Assume storage and condition were checked.";
        for (int i = 0; i < choiceCount; i++) {
            GroceryItem item = choices[i];
            question += "\n" + (i + 1) + ". " + item.getName();
            question += " (#" + item.getId() + ") | printed date " + item.getExpiryDate();
        }
        return question;
    }

    /** Grade the dates shown in this round. Two equally early dates are both correct. */
    public String answer(int choice) throws IOException {
        if (!waitingForAnswer || choice < 1 || choice > choiceCount) {
            throw new InvalidInputException(
                    "Start a question and choose one of its option numbers.");
        }

        GroceryItem selected = choices[choice - 1];
        boolean correct = selected.getExpiryDate().equals(firstToUse.getExpiryDate());
        saveResult(correct);
        waitingForAnswer = false;

        GroceryItem correctLot = firstToUse;
        String feedback;
        if (correct) {
            correctLot = selected;
            feedback = "Correct. " + selected.getName() + " has the earliest eligible date ("
                    + selected.getExpiryDate() + "). Tied dates also count.";
        } else {
            String reason = " is dated later.";
            if (selected.getDaysUntilExpiry() < 0) {
                reason = " is past its printed date.";
            }
            feedback = "Try again next round. " + selected.getName() + reason + " Use "
                    + firstToUse.getName() + " first (" + firstToUse.getExpiryDate() + ").";
        }
        // Polymorphism: each food type supplies its own storage tip through the same method.
        return feedback + "\nStorage tip (" + correctLot.getType() + "): "
                + correctLot.getStorageTip() + "\n" + score();
    }

    /** Append one mark for a completed answer. Cancelling does not change the score. */
    private void saveResult(boolean correct) throws IOException {
        File file = new File("progress.txt");
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8, true))) {
            if (correct) {
                writer.write("1");
            } else {
                writer.write("0");
            }
            writer.newLine();
        }
    }

    /** A saved 1 adds a correct answer. Either 1 or 0 adds one attempt. */
    public String score() throws IOException {
        File file = new File("progress.txt");
        int correct = 0;
        int attempts = 0;
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(
                    new FileReader(file, StandardCharsets.UTF_8))) {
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
