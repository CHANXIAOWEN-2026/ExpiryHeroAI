package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Module owner: Erica. The first itemCount slots hold the active lots in one kitchen. */
public class InventoryManager {
    public static final String FILE_NAME = "groceries.txt";
    private final GroceryItem[] items = new GroceryItem[100];
    private int itemCount;
    private int highestId;

    /** Reapply every operation in order, including actions on lots that are now gone. */
    public void load() throws IOException {
        while (itemCount > 0) items[--itemCount] = null;
        highestId = 0;
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (BufferedReader input = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            int lineNumber = 0;
            String line;
            while ((line = input.readLine()) != null) {
                lineNumber++;
                try {
                    if (lineNumber == 1 && line.startsWith("\uFEFF")) line = line.substring(1);
                    if (!line.isEmpty()) replay(line);
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid " + FILE_NAME + " line " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }
    }

    private void replay(String line) {
        String[] fields = line.split("\\|", -1);
        int fieldCount = fields.length;
        String event = fields[0];
        if ((event.equals("A") || event.equals("E")) && fieldCount == 8) {
            GroceryItem lot = GroceryItem.fromFields(fields);
            if (event.equals("A")) {
                if (!canAdd(lot)) throw new InvalidInputException("Lot ID is not new, or inventory is full.");
                insert(lot);
            } else {
                items[requiredIndex(lot.getId())] = lot;
            }
        } else if (event.equals("D") && fieldCount == 2) {
            removeAt(requiredIndex(Integer.parseInt(fields[1])));
        } else if ((event.equals("U") || event.equals("W")) && fieldCount == 6) {
            int index = requiredIndex(Integer.parseInt(fields[2]));
            deduct(index, items[index].recordedUnits(fields));
        } else {
            throw new InvalidInputException("Unknown action or incorrect field count.");
        }
    }

    /** Append to the text file before changing the corresponding shelf position. */
    private void append(String line) throws IOException {
        try (BufferedWriter output = new BufferedWriter(new FileWriter(FILE_NAME, StandardCharsets.UTF_8, true))) {
            output.write(line);
            output.newLine();
        }
    }

    public int getItemCount() {
        return itemCount;
    }

    public int nextId() {
        if (highestId == Integer.MAX_VALUE) throw new InvalidInputException("No more lot numbers are available.");
        return highestId + 1;
    }

    public GroceryItem getItem(int index) {
        if (index < 0 || index >= itemCount) return null;
        return items[index];
    }

    private int indexOf(int id) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId() == id) return i;
        }
        return -1;
    }

    public GroceryItem findItem(int id) {
        return getItem(indexOf(id));
    }

    private int requiredIndex(int id) {
        int index = indexOf(id);
        if (index < 0) throw new InvalidInputException("This lot ID is not in the inventory.");
        return index;
    }

    private boolean canAdd(GroceryItem item) {
        return item != null && itemCount < items.length && item.getId() > highestId;
    }

    private void insert(GroceryItem item) {
        // Active lots stay together. The first empty position extends the active part by one.
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                items[i] = item;
                itemCount++;
                highestId = item.getId();
                return;
            }
        }
    }

    public boolean addItem(GroceryItem item) throws IOException {
        if (!canAdd(item)) return false;
        append(item.stockRow("A"));
        insert(item);
        return true;
    }

    public void editItem(GroceryItem item) throws IOException {
        if (item == null) throw new InvalidInputException("Select a lot to edit.");
        int index = requiredIndex(item.getId());
        append(item.stockRow("E"));
        items[index] = item;
    }

    public void deleteItem(int id) throws IOException {
        int index = requiredIndex(id);
        append("D|" + id);
        removeAt(index);
    }

    /** Shift later lots left and clear the last occupied slot. */
    private void removeAt(int index) {
        for (int i = index; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        itemCount--;
        items[itemCount] = null;
    }

    public void record(int id, int units, boolean wasted) throws IOException {
        int index = requiredIndex(id);
        GroceryItem item = items[index];
        String actionDate = DateHelper.today();
        item.checkMovement(units, wasted, actionDate);
        append(item.movementRow(wasted ? "W" : "U", actionDate, units));
        deduct(index, units);
    }

    private void deduct(int index, int units) {
        int remaining = items[index].getQuantity() - units;
        if (remaining == 0) removeAt(index);
        else items[index].setQuantity(remaining);
    }

    /** Selection sort rearranges only the separate display array. */
    public GroceryItem[] sortedItems() {
        GroceryItem[] sorted = new GroceryItem[itemCount];
        for (int i = 0; i < itemCount; i++) sorted[i] = items[i];
        for (int i = 0; i < itemCount - 1; i++) {
            int first = i;
            for (int j = i + 1; j < itemCount; j++) {
                if (sorted[j].comesBefore(sorted[first])) first = j;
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
        if (itemCount == 0) return "Your grocery inventory is empty.";
        GroceryItem[] sorted = sortedItems();
        int sortedCount = sorted.length;
        String result = "";
        for (int i = 0; i < sortedCount; i++) {
            if (matches(sorted[i], search)) result += sorted[i].description() + "\n";
        }
        return result.isEmpty() ? "No matching grocery lots." : result.trim();
    }
}
