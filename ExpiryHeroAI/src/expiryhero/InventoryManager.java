package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Module owner: Erica. A shelf has up to 100 lots, stored in the first itemCount slots. */
public final class InventoryManager {
    public static final String FILE_NAME = "groceries.txt";
    private GroceryItem[] items = new GroceryItem[100];
    private int itemCount;

    /** Load saved lots even when a caller constructs the manager outside the menu. */
    public InventoryManager() {
        try {
            load();
        } catch (IOException error) {
            throw new InvalidInputException("Could not load groceries.txt: " + error.getMessage());
        }
    }

    /** Read one row per current lot. A new kitchen starts with an empty shelf. */
    public void load() throws IOException {
        File stock = new File(FILE_NAME);
        items = new GroceryItem[100];
        itemCount = 0;
        if (!stock.exists()) {
            return;
        }
        try (BufferedReader input = new BufferedReader(
                new FileReader(stock, StandardCharsets.UTF_8))) {
            String row = input.readLine();
            while (row != null) {
                loadRow(row);
                row = input.readLine();
            }
        }
    }

    private void loadRow(String row) throws IOException {
        String[] fields = row.split("\\|", -1);
        int fieldCount = fields.length;
        if (fieldCount != 7) {
            throw new IOException("A groceries.txt row must contain seven fields.");
        }
        try {
            GroceryItem item = GroceryItem.fromFields(fields);
            if (itemCount == items.length || findItem(item.getId()) != null) {
                throw new IOException("Too many lots or a repeated ID in groceries.txt.");
            }
            items[itemCount] = item;
            itemCount++;
        } catch (NumberFormatException error) {
            throw new IOException("A grocery ID, quantity or price is not a number.", error);
        } catch (InvalidInputException error) {
            throw new IOException("Invalid grocery: " + error.getMessage(), error);
        }
    }

    /** Rewrite the current grocery file, one occupied array slot per line. */
    private void saveAll() throws IOException {
        try (BufferedWriter output = new BufferedWriter(
                new FileWriter(FILE_NAME, StandardCharsets.UTF_8))) {
            for (int i = 0; i < itemCount; i++) {
                output.write(items[i].stockRow());
                output.newLine();
            }
        }
    }

    public int getItemCount() {
        return itemCount;
    }

    /** The next ID is one more than the largest ID currently on the shelf. */
    public int nextId() {
        int largest = 0;
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId() > largest) {
                largest = items[i].getId();
            }
        }
        return largest + 1;
    }

    public GroceryItem getItem(int index) {
        if (index < 0 || index >= itemCount) {
            return null;
        }
        return items[index];
    }

    private int indexOf(int id) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId() == id) {
                return i;
            }
        }
        return -1;
    }

    /** Look for the active lot with this ID. */
    public GroceryItem findItem(int id) {
        return getItem(indexOf(id));
    }

    private int requiredIndex(int id) {
        int index = indexOf(id);
        if (index < 0) {
            throw new InvalidInputException("This lot ID is not in the inventory.");
        }
        return index;
    }

    /** Add a lot at the end of the shelf and report whether it was saved. */
    public boolean addItem(GroceryItem item) {
        if (item == null || itemCount == items.length || findItem(item.getId()) != null) {
            return false;
        }
        items[itemCount] = item;
        itemCount++;
        try {
            saveAll();
            return true;
        } catch (IOException error) {
            itemCount--;
            items[itemCount] = null;
            return false;
        }
    }

    /** Replace the lot with the same ID and write the edited shelf. */
    public void editItem(GroceryItem item) throws IOException {
        if (item == null) {
            throw new InvalidInputException("Select a lot to edit.");
        }
        int index = requiredIndex(item.getId());
        GroceryItem previous = items[index];
        items[index] = item;
        try {
            saveAll();
        } catch (IOException error) {
            items[index] = previous;
            throw error;
        }
    }

    /** Close the gap left by the deleted lot before saving the shelf. */
    public void deleteItem(int id) throws IOException {
        int index = requiredIndex(id);
        GroceryItem previous = items[index];
        for (int i = index; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        itemCount--;
        items[itemCount] = null;
        try {
            saveAll();
        } catch (IOException error) {
            for (int i = itemCount; i > index; i--) {
                items[i] = items[i - 1];
            }
            items[index] = previous;
            itemCount++;
            throw error;
        }
    }

    /** Deduct a quantity in place, or remove the lot when no units remain. */
    public void record(int id, int units, boolean wasted) throws IOException {
        GroceryItem item = items[requiredIndex(id)];
        item.checkMovement(units, wasted, DateHelper.today());
        int previous = item.getQuantity();
        if (units == previous) {
            deleteItem(id);
            return;
        }
        item.setQuantity(previous - units);
        try {
            saveAll();
        } catch (IOException error) {
            item.setQuantity(previous);
            throw error;
        }
    }

    /** Selection sort rearranges a second array for display, keeping the shelf order. */
    public GroceryItem[] sortedItems() {
        GroceryItem[] sorted = new GroceryItem[itemCount];
        for (int i = 0; i < itemCount; i++) {
            sorted[i] = items[i];
        }
        for (int i = 0; i < itemCount - 1; i++) {
            int first = i;
            for (int j = i + 1; j < itemCount; j++) {
                if (sorted[j].comesBefore(sorted[first])) {
                    first = j;
                }
            }
            GroceryItem swap = sorted[i];
            sorted[i] = sorted[first];
            sorted[first] = swap;
        }
        return sorted;
    }

    /** Create the food subtype selected in the menu or form. */
    public static GroceryItem makeItem(String type, int id, String name, String category,
            int quantity, String expiry, double price) {
        return GroceryItem.fromType(type, id, name, category, quantity, expiry, price);
    }

    /** Check whether the selected lot contains the search text. */
    public boolean matches(GroceryItem item, String search) {
        return item != null && item.matches(search);
    }

    /** Build the console inventory in printed-date order. */
    public String list(String search) {
        if (itemCount == 0) {
            return "Your grocery inventory is empty.";
        }
        GroceryItem[] sorted = sortedItems();
        int sortedCount = sorted.length;
        String result = "";
        for (int i = 0; i < sortedCount; i++) {
            if (matches(sorted[i], search)) {
                result += sorted[i].description() + "\n";
            }
        }
        if (result.isEmpty()) {
            return "No matching grocery lots.";
        }
        return result.trim();
    }
}
