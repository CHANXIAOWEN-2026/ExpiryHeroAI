package expiryhero;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Module owner: ls (waste tracking).
 * A used or discarded unit is valued at the price it had on the day of the action.
 */
public class WasteTracker {
    private final InventoryManager inventory;
    private long usedUnits;
    private long wastedUnits;
    private double usedRM;
    private double wastedRM;

    /** Keep the already loaded inventory so one movement changes the same kitchen. */
    public WasteTracker(InventoryManager inventory) {
        this.inventory = inventory;
    }

    /** Use the same stock check and event for both the console and the GUI. */
    public void record(int itemId, int quantity, boolean discarded) throws IOException {
        inventory.record(itemId, quantity, discarded);
    }

    /** Start from zero each time, so viewing the report twice cannot count a meal twice. */
    private void readWeek() throws IOException {
        usedUnits = 0;
        wastedUnits = 0;
        usedRM = 0.0;
        wastedRM = 0.0;
        File journal = new File(InventoryManager.FILE_NAME);
        if (!journal.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(journal, StandardCharsets.UTF_8))) {
            String row = reader.readLine();
            while (row != null) {
                if (row.startsWith("U|") || row.startsWith("W|")) {
                    countEvent(row);
                }
                row = reader.readLine();
            }
        }
    }

    /** U and W rows contain date, lot ID, name, quantity and historical unit price. */
    private void countEvent(String row) throws IOException {
        String[] fields = row.split("\\|", -1);
        int fieldCount = fields.length;
        if (fieldCount != 6) {
            throw new IOException("Invalid movement row in " + InventoryManager.FILE_NAME);
        }
        try {
            // Transaction dates in the past give negative daysLeft values. Negate to get age.
            int age = -DateHelper.daysLeft(fields[1]);
            if (age < 0 || age > 6) {
                return;
            }
            int quantity = Integer.parseInt(fields[4]);
            double price = Double.parseDouble(fields[5]);
            if (quantity < 1 || !Double.isFinite(price) || price < 0) {
                throw new InvalidInputException("Invalid quantity or price in a movement.");
            }
            if (fields[0].equals("W")) {
                wastedUnits += quantity;
                wastedRM += quantity * price;
            } else {
                usedUnits += quantity;
                usedRM += quantity * price;
            }
        } catch (RuntimeException invalidRow) {
            throw new IOException("Check the saved date, quantity and price in " + InventoryManager.FILE_NAME);
        }
    }

    /** Both percentages use logged actions; untouched stock is outside the denominator. */
    public String weeklyReport() throws IOException {
        readWeek();
        long totalUnits = usedUnits + wastedUnits;
        double totalRM = usedRM + wastedRM;
        String unitRate = percent(wastedUnits, totalUnits);
        String costRate = percent(wastedRM, totalRM);
        return "Weekly kitchen report | 7 days ending " + DateHelper.today()
                + "\nUsed: " + usedUnits + " units | RM " + money(usedRM)
                + "\nDiscarded: " + wastedUnits + " units | RM " + money(wastedRM)
                + "\nWaste rate by units: " + unitRate
                + "\nWaste rate by purchase value: " + costRate;
    }

    /** Display money consistently on systems using different decimal separators. */
    private String money(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** With no movements yet, there is no denominator for a meaningful rate. */
    private String percent(double part, double total) {
        if (total == 0) {
            return "N/A (no recorded total)";
        }
        return String.format(Locale.ROOT, "%.2f%%", part * 100.0 / total);
    }

    /** The AI feature reads the same totals just calculated by weeklyReport(). */
    public double weeklyUsed() {
        return usedRM;
    }

    public double weeklyWasted() {
        return wastedRM;
    }

    /** Write one readable report. A later export replaces the previous report. */
    public String exportReport() throws IOException {
        String report = weeklyReport();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("report.txt", StandardCharsets.UTF_8))) {
            writer.write(report);
            writer.newLine();
        }
        return report;
    }
}
