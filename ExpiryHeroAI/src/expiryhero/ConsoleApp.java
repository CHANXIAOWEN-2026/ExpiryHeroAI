package expiryhero;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Module owner: xw. The Scanner menu and the Swing window share one kitchen. */
public class ConsoleApp {
    private final Scanner input;
    private final ExpiryHeroAI app;
    private boolean running = true;

    /** Keep the keyboard and the kitchen supplied at startup. */
    private ConsoleApp(Scanner input, ExpiryHeroAI app) {
        this.input = input;
        this.app = app;
    }

    /** F6 starts the text menu. A single Scanner reads all keyboard input. */
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        try {
            ExpiryHeroAI kitchen = new ExpiryHeroAI();
            ConsoleApp console = new ConsoleApp(keyboard, kitchen);
            console.runMenu();
        } catch (InvalidInputException error) {
            System.out.println("Check the saved kitchen data: " + error.getMessage());
        } catch (NoSuchElementException endOfInput) {
            System.out.println("Input closed. Completed actions have been saved.");
        } finally {
            keyboard.close();
        }
    }

    /** A failed action shows an explanation, then returns to the menu. */
    private void runMenu() {
        System.out.println("Welcome to ExpiryHero AI | Use food in time. Share what you can.");
        while (running) {
            printMenu();
            try {
                int choice = integer(read("Choose an option"));
                if (choice >= 1 && choice <= 5) {
                    inventoryAction(choice);
                } else {
                    otherAction(choice);
                }
            } catch (InvalidInputException error) {
                System.out.println("Check your input: " + error.getMessage());
            } catch (IOException error) {
                System.out.println("File error: " + error.getMessage());
            }
        }
    }

    /** Menu numbers correspond to the cases in inventoryAction and otherAction. */
    private void printMenu() {
        System.out.println();
        System.out.println(kitchenSummary(app.inventory));
        System.out.println("1 Add lot         2 View by expiry     3 Search        4 Edit lot");
        System.out.println("5 Delete lot      6 Record eaten       7 Record discarded");
        System.out.println("8 Weekly report   9 AI recipe         10 AI waste advice");
        System.out.println("11 Challenge     12 Learning score    13 Open GUI     14 About");
        // Menu 16 prepares a draft for the student to share.
        System.out.println("15 Load demo kitchen   16 Share food with community    0 Exit");
    }

    /** Count date statuses across all lots for both the text menu and the dashboard. */
    static String kitchenSummary(InventoryManager inventory) {
        int lots = inventory.getItemCount();
        int soon = 0;
        int past = 0;
        for (int i = 0; i < lots; i++) {
            String status = inventory.getItem(i).getExpiryStatus();
            if (status.equals("Expiring Soon")) {
                soon++;
            } else if (status.equals("Past Date")) {
                past++;
            }
        }
        return "Kitchen: " + lots + " lots | " + soon + " expiring soon | " + past + " past date";
    }

    /** Choices 1 to 5 add, list, search, change or remove an inventory lot. */
    private void inventoryAction(int choice) throws IOException {
        switch (choice) {
            case 1:
                GroceryItem added = enterItem(null);
                if (!app.inventory.addItem(added)) {
                    throw new InvalidInputException("Cannot add lot. Check its ID and capacity.");
                }
                System.out.println("Added lot #" + added.getId());
                break;
            case 2:
                System.out.println(app.inventory.list(""));
                break;
            case 3:
                String search = read("Search by grocery name or category");
                System.out.println(app.inventory.list(search));
                break;
            case 4:
                GroceryItem edited = enterItem(selectItem());
                app.inventory.editItem(edited);
                System.out.println("Updated lot #" + edited.getId());
                break;
            case 5:
                deleteLot();
                break;
            default:
                throw new InvalidInputException("Choose an inventory action from 1 to 5.");
        }
    }

    /** Other choices record movements, run an assistant or open a learning activity. */
    private void otherAction(int choice) throws IOException {
        switch (choice) {
            case 0:
                running = false;
                break;
            case 6:
                record(false);
                break;
            case 7:
                record(true);
                break;
            case 8:
                System.out.println(app.waste.exportReport());
                System.out.println("Saved report.txt");
                break;
            case 9:
                System.out.println(app.recipe.run());
                break;
            case 10:
                System.out.println(app.wasteAdvice.run());
                break;
            case 11:
                practise();
                break;
            case 12:
                System.out.println(app.learning.score());
                break;
            case 13:
                ExpiryHeroGUI.open(app);
                running = false;
                break;
            case 14:
                System.out.println(about());
                break;
            case 15:
                System.out.println(app.loadDemoKitchen());
                break;
            case 16:
                shareFood();
                break;
            default:
                throw new InvalidInputException("Choose a number from 0 to 16.");
        }
    }

    /** Add starts with empty fields. Edit offers the selected lot's existing values. */
    private GroceryItem enterItem(GroceryItem old) {
        String[] prompts = {"Food type (Fresh, Packaged or Frozen)", "Grocery name", "Category",
                "Quantity in whole units", "Printed date (YYYY-MM-DD)", "RM per unit"};
        int fieldCount = prompts.length;
        String[] values = {"", "", "", "", "", ""};
        int id;
        if (old == null) {
            id = app.inventory.nextId();
        } else {
            id = old.getId();
            values[0] = old.getType();
            values[1] = old.getName();
            values[2] = old.getCategory();
            values[3] = Integer.toString(old.getQuantity());
            values[4] = old.getExpiryDate();
            values[5] = old.priceText();
        }
        for (int i = 0; i < fieldCount; i++) {
            values[i] = field(prompts[i], values[i]);
        }
        int quantity = integer(values[3]);
        double price = decimal(values[5]);
        return InventoryManager.makeItem(values[0], id, values[1], values[2], quantity,
                values[4], price);
    }

    /** Pressing Enter while editing keeps the value printed in brackets. */
    private String field(String label, String current) {
        if (current.isEmpty()) {
            return read(label);
        }
        String value = read(label + " [" + current + "]");
        if (value.isEmpty()) {
            return current;
        }
        return value;
    }

    /** Look up the permanent lot ID before showing or changing a stored lot. */
    private GroceryItem selectItem() {
        int id = integer(read("Lot ID"));
        GroceryItem item = app.inventory.findItem(id);
        if (item == null) {
            throw new InvalidInputException("No lot has ID " + id + ".");
        }
        return item;
    }

    /** A confirmed correction removes the lot. Food discarded belongs in choice 7. */
    private void deleteLot() throws IOException {
        GroceryItem item = selectItem();
        String confirm = read("Delete " + item.getName() + " as a correction? (y/n)");
        if (confirm.equalsIgnoreCase("y")) {
            app.inventory.deleteItem(item.getId());
            System.out.println("Deleted lot #" + item.getId());
        } else if (confirm.equalsIgnoreCase("n")) {
            System.out.println("Delete cancelled.");
        } else {
            throw new InvalidInputException("Type y or n.");
        }
    }

    /** Choices 6 and 7 share the same quantity prompt and stock check. */
    private void record(boolean discarded) throws IOException {
        GroceryItem item = selectItem();
        String prompt = "Units to record (" + GroceryItem.unitsText(item.getQuantity())
                + " available)";
        int quantity = integer(read(prompt));
        app.waste.record(item.getId(), quantity, discarded);
        if (discarded) {
            System.out.println("Recorded " + GroceryItem.unitsText(quantity) + " discarded.");
        } else {
            System.out.println("Recorded " + GroceryItem.unitsText(quantity) + " eaten.");
        }
    }

    /** Ask who should receive a draft. Cancel before creating or saving anything. */
    private void shareFood() throws IOException {
        int choice = integer(read("Draft for 1 Roommates, 2 Community group, or 0 Cancel"));
        if (choice == 0) {
            System.out.println("Sharing cancelled.");
            return;
        }
        app.share.setAudience(choice);
        System.out.println(app.share.run());
    }

    /** Ask the learning module for one question, then submit one numbered answer. */
    private void practise() throws IOException {
        System.out.println(app.learning.newQuestion());
        int choice = integer(read("Your choice"));
        System.out.println(app.learning.answer(choice));
    }

    private String read(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().trim();
    }

    /** Both interfaces use the same whole-number input error. */
    public static int integer(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException error) {
            throw new InvalidInputException("Enter a whole number.");
        }
    }

    /** Parse an RM price. The grocery constructor checks the allowed amount. */
    public static double decimal(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException error) {
            throw new InvalidInputException("Enter a price such as 3.50.");
        }
    }

    /** Both interfaces show the same competition track and reason for tracking food waste. */
    public static String about() {
        return "ExpiryHero AI | Track 7: Community & Social Impact\n"
                + "SDG 12: Responsible Consumption and Production. Plan meals and offer "
                + "surplus groceries before they are wasted.\n"
                + "SDG 2: Zero Hunger. Share a food offer with roommates or a community "
                + "group so more people can use the available food.";
    }
}
