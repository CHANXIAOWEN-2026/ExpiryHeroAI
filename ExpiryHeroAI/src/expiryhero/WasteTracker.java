package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Module owner: ls. Record meals and waste, then measure the last seven days. */
public class WasteTracker {
    private static final String LOG_FILE = "waste_log.txt";
    private final InventoryManager inventory;
    private long usedUnits;
    private long wastedUnits;
    private double usedRM;
    private double wastedRM;

    public WasteTracker(InventoryManager inventory) {
        this.inventory = inventory;
    }

    /** One movement produces a line in the log and a new quantity in the inventory. */
    public void record(int itemId, int quantity, boolean discarded) throws IOException {
        GroceryItem item = inventory.findItem(itemId);
        if (item == null) {
            throw new InvalidInputException("Choose an existing lot ID.");
        }
        String date = DateHelper.today();
        item.checkMovement(quantity, discarded, date);
        String action = "USED";
        if (discarded) {
            action = "WASTED";
        }
        String row = date + "|" + itemId + "|" + item.getName() + "|" + action
                + "|" + quantity + "|" + item.getPrice();
        saveMovement(itemId, quantity, discarded, row);
    }

    /** Remember the old end so a failed inventory save can undo this one appended line. */
    private void saveMovement(int itemId, int quantity, boolean discarded, String row)
            throws IOException {
        try (RandomAccessFile log = new RandomAccessFile(LOG_FILE, "rw")) {
            long oldEnd = log.length();
            try {
                if (oldEnd > 0) {
                    log.seek(oldEnd - 1);
                    // A manually entered last row may still need its line break.
                    if (log.readByte() != '\n') {
                        log.writeByte('\n');
                    }
                }
                log.write((row + "\n").getBytes(StandardCharsets.UTF_8));
                inventory.record(itemId, quantity, discarded);
            }
            catch (IOException | InvalidInputException writeError) {
                log.setLength(oldEnd);
                throw writeError;
            }
        }
    }

    /** Recalculate totals from the movement log each time the student asks for a report. */
    private void readWeek() throws IOException {
        usedUnits = 0;
        wastedUnits = 0;
        usedRM = 0.0;
        wastedRM = 0.0;
        File file = new File(LOG_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String row = reader.readLine();
            while (row != null) {
                countEvent(row);
                row = reader.readLine();
            }
        }
    }

    /** A saved row is date, ID, name, USED or WASTED, quantity and original unit price. */
    private void countEvent(String row) throws IOException {
        String[] fields = row.split("\\|", -1);
        int fieldCount = fields.length;
        if (fieldCount != 6) {
            throw new IOException("A waste_log.txt row must have six fields.");
        }
        try {
            int days = DateHelper.daysLeft(fields[0]);
            if (days < -6 || days > 0) {
                return;
            }
            int quantity = Integer.parseInt(fields[4]);
            double price = Double.parseDouble(fields[5]);
            if (quantity < 1 || !Double.isFinite(price) || price < 0) {
                throw new IOException("Check the quantity and price in waste_log.txt.");
            }
            addToTotals(fields[3], quantity, price);
        }
        catch (NumberFormatException invalidNumber) {
            throw new IOException("Check the quantity and price in waste_log.txt.");
        }
        catch (InvalidInputException invalidDate) {
            throw new IOException("Check the date in waste_log.txt.");
        }
    }

    /** Use the unit price recorded on the day of the movement. */
    private void addToTotals(String action, int quantity, double price) throws IOException {
        if (action.equals("USED")) {
            usedUnits += quantity;
            usedRM += quantity * price;
        }
        else if (action.equals("WASTED")) {
            wastedUnits += quantity;
            wastedRM += quantity * price;
        }
        else {
            throw new IOException("A waste_log.txt action must be USED or WASTED.");
        }
    }

    /** The report shows costs and two rates. Untouched stock is outside the totals. */
    public String weeklyReport() throws IOException {
        readWeek();
        long totalUnits = usedUnits + wastedUnits;
        double totalRM = usedRM + wastedRM;
        return "Weekly kitchen report | 7 days ending " + DateHelper.today()
                + "\nUsed: " + usedUnits + " units | RM " + money(usedRM)
                + "\nDiscarded: " + wastedUnits + " units | RM " + money(wastedRM)
                + "\nWaste rate by units: " + percent(wastedUnits, totalUnits)
                + "\nWaste rate by purchase value: " + percent(wastedRM, totalRM);
    }

    private String money(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** A percentage needs a nonzero total. */
    private String percent(double part, double total) {
        if (total == 0) {
            return "N/A (no recorded total)";
        }
        return String.format(Locale.ROOT, "%.2f%%", part * 100.0 / total);
    }

    /** The advice feature uses the totals from its call to weeklyReport(). */
    public double weeklyUsed() {
        return usedRM;
    }

    public double weeklyWasted() {
        return wastedRM;
    }

    /** Overwrite the last export with the same report text displayed in the menu. */
    public String exportReport() throws IOException {
        String report = weeklyReport();
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("report.txt", StandardCharsets.UTF_8))) {
            writer.write(report);
            writer.newLine();
        }
        return report;
    }
}
