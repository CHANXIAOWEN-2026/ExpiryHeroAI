package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Module owner: Erica. A shelf has up to 100 lots, stored in the first itemCount slots. */
public class InventoryManager {
    public static final String FILE_NAME = "groceries.txt";
    private GroceryItem[] items = new GroceryItem[100];
    private int itemCount;

    /** Load saved lots even when a caller constructs the manager outside the menu. */
    public InventoryManager() {
        try {
            load();
        }
        catch (IOException error) {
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
        }
        catch (IllegalArgumentException | InvalidInputException error) {
            throw new IOException("Invalid grocery: " + error.getMessage(), error);
        }
    }

    /** Finish the new text file before replacing the current one. */
    private void saveChange(int index, GroceryItem replacement) throws IOException {
        File stock = new File(FILE_NAME);
        File draft = File.createTempFile("groceries-", ".tmp", new File("."));
        try {
            writeRows(draft, index, replacement);
            Files.move(draft.toPath(), stock.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        }
        finally {
            Files.deleteIfExists(draft.toPath());
        }
    }

    /** Copy the shelf with one changed row. A null replacement means remove that row. */
    private void writeRows(File file, int index, GroceryItem replacement) throws IOException {
        int rowCount = itemCount;
        if (index == itemCount) {
            rowCount++;
        }
        try (BufferedWriter output = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            for (int i = 0; i < rowCount; i++) {
                GroceryItem row = items[i];
                if (i == index) {
                    row = replacement;
                }
                if (row != null) {
                    output.write(row.stockRow());
                    output.newLine();
                }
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

    /** Scan for the first free slot. Save successfully before placing the item in it. */
    public boolean addItem(GroceryItem item) {
        if (item == null || findItem(item.getId()) != null) {
            return false;
        }
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                try {
                    saveChange(i, item);
                }
                catch (IOException error) {
                    throw new InvalidInputException("Could not save groceries.txt: "
                            + error.getMessage());
                }
                items[i] = item;
                itemCount++;
                return true;
            }
        }
        return false;
    }

    public void editItem(GroceryItem item) throws IOException {
        if (item == null) {
            throw new InvalidInputException("Select a lot to edit.");
        }
        int index = requiredIndex(item.getId());
        saveChange(index, item);
        items[index] = item;
    }

    /** Remove the saved row, then shift the later entries one position to the left. */
    public void deleteItem(int id) throws IOException {
        int index = requiredIndex(id);
        saveChange(index, null);
        for (int i = index; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        itemCount--;
        items[itemCount] = null;
    }

    /** Deduct used or discarded units. WasteTracker writes the separate activity log. */
    public void record(int id, int units, boolean wasted) throws IOException {
        int index = requiredIndex(id);
        GroceryItem item = items[index];
        item.checkMovement(units, wasted, DateHelper.today());
        int remaining = item.getQuantity() - units;
        if (remaining == 0) {
            deleteItem(id);
        }
        else {
            GroceryItem updated = makeItem(item.getType(), id, item.getName(),
                    item.getCategory(), remaining, item.getExpiryDate(), item.getPrice());
            editItem(updated);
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

    public static GroceryItem makeItem(String type, int id, String name, String category,
            int quantity, String expiry, double price) {
        return GroceryItem.fromType(type, id, name, category, quantity, expiry, price);
    }

    public boolean matches(GroceryItem item, String search) {
        return item != null && item.matches(search);
    }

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
