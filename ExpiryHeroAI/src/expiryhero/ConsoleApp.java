package expiryhero;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Module owner: xw (the two user interfaces).
 * NetBeans starts here. One application object is passed to either interface.
 */
public class ConsoleApp {
    private final Scanner input;
    private final ExpiryHeroAI app;
    private boolean running = true;

    private ConsoleApp(Scanner input, ExpiryHeroAI app) {
        this.input = input;
        this.app = app;
    }

    /** Start in the text menu so a judge can test every feature with the keyboard. */
    public static void main(String[] args) {
        try (Scanner keyboard = new Scanner(System.in)) {
            ExpiryHeroAI kitchen = new ExpiryHeroAI();
            ConsoleApp console = new ConsoleApp(keyboard, kitchen);
            console.runMenu();
        } catch (IOException error) {
            System.out.println("Could not load the kitchen: " + error.getMessage());
        } catch (InvalidInputException error) {
            System.out.println("Check the saved kitchen data: " + error.getMessage());
        } catch (NoSuchElementException endOfInput) {
            System.out.println("Input closed. Completed actions have been saved.");
        }
    }

    /** Recover from one bad entry or failed file operation and show the menu again. */
    private void runMenu() {
        System.out.println("Welcome to ExpiryHero AI | Student Kitchen Lab");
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

    private void printMenu() {
        System.out.println("\n1 Add lot         2 View by expiry     3 Search        4 Edit lot");
        System.out.println("5 Delete lot      6 Record eaten       7 Record discarded");
        System.out.println("8 Weekly report   9 AI recipe         10 AI waste advice");
        System.out.println("11 Challenge     12 Learning score    13 Open GUI     14 About");
        System.out.println("0 Exit");
    }

    /** Only the inventory manager changes the array or writes a stock event. */
    private void inventoryAction(int choice) throws IOException {
        switch (choice) {
            case 1:
                GroceryItem added = enterItem(null);
                if (!app.inventory.addItem(added)) {
                    throw new InvalidInputException("Cannot add this lot. Check the ID and 100-lot limit.");
                }
                System.out.println("Added lot #" + added.getId());
                break;
            case 2:
                System.out.println(app.inventory.list(""));
                break;
            case 3:
                System.out.println(app.inventory.list(read("Search by grocery name or category")));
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

    private void otherAction(int choice) throws IOException {
        switch (choice) {
            case 0: running = false; break;
            case 6: record(false); break;
            case 7: record(true); break;
            case 8:
                System.out.println(app.waste.exportReport());
                System.out.println("Saved report.txt");
                break;
            case 9: System.out.println(app.meals.recipe()); break;
            case 10: System.out.println(app.meals.wasteAdvice()); break;
            case 11: practise(); break;
            case 12: System.out.println(app.score()); break;
            case 13:
                ExpiryHeroGUI.open(app);
                running = false;
                break;
            case 14: System.out.println(about()); break;
            default: throw new InvalidInputException("Choose a number from 0 to 14.");
        }
    }

    /** Display the original values while editing. Enter keeps the value shown in brackets. */
    private GroceryItem enterItem(GroceryItem old) {
        boolean editing = old != null;
        int id = editing ? old.getId() : app.inventory.nextId();
        String type = field("Food type (Fresh, Packaged or Frozen)", editing ? old.getType() : "");
        String name = field("Grocery name", editing ? old.getName() : "");
        String category = field("Category", editing ? old.getCategory() : "");
        String units = field("Quantity in whole units", editing ? String.valueOf(old.getQuantity()) : "");
        String date = field("Printed date (YYYY-MM-DD)", editing ? old.getExpiryDate() : "");
        String price = field("RM per unit", editing ? old.priceText() : "");
        return InventoryManager.makeItem(type, id, name, category, integer(units), date, decimal(price));
    }

    private String field(String label, String current) {
        if (current.isEmpty()) {
            return read(label);
        }
        String value = read(label + " [" + current + "]");
        return value.isEmpty() ? current : value;
    }

    private GroceryItem selectItem() {
        int id = integer(read("Lot ID"));
        GroceryItem item = app.inventory.findItem(id);
        if (item == null) {
            throw new InvalidInputException("No lot has ID " + id + ".");
        }
        return item;
    }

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

    private void record(boolean discarded) throws IOException {
        GroceryItem item = selectItem();
        int quantity = integer(read("Units to record (available " + item.getQuantity() + ")"));
        app.waste.record(item.getId(), quantity, discarded);
        System.out.println("Recorded " + quantity + (discarded ? " discarded." : " eaten."));
    }

    private void practise() throws IOException {
        System.out.println(app.newQuestion());
        System.out.println(app.answer(integer(read("Your choice"))));
    }

    private String read(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().trim();
    }

    /** Both interfaces turn invalid numeric text into the same course exception. */
    public static int integer(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException error) {
            throw new InvalidInputException("Enter a whole number.");
        }
    }

    public static double decimal(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException error) {
            throw new InvalidInputException("Enter a price such as 3.50.");
        }
    }

    /** The team studies food decisions; its waste record provides a practical SDG 12 example. */
    public static String about() {
        return "ExpiryHero AI | Student Learning & Education\n"
                + "Practise choosing an eligible lot with the earliest printed date.\n"
                + "SDG 12: Responsible Consumption and Production. Record eaten and discarded food "
                + "to learn where a smaller purchase could reduce waste.";
    }
}
