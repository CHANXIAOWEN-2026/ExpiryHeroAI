package expiryheroai;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import waste.DataFileException;
import waste.FileManager;
import waste.InvalidRecordException;
import waste.UsageRecord;
import waste.WasteTracker;
import waste.WastedRecord;

/** Module owner: Yj. Suggest habits using the last seven days of LS's waste records. */
public class WasteAdviceFeature extends AIFeature {
    private WasteTracker week;
    private final WasteTracker live;
    public WasteAdviceFeature() { this(null); }
    public WasteAdviceFeature(WasteTracker live) { this.live = live; }

    /** Name this feature on screen and in the AI log. */
    @Override
    public String featureName() {
        return "Waste advice";
    }

    /** Reload the file each time so new records appear in the next answer. */
    @Override
    protected String buildPrompt() throws IOException {
        week = readWeek();
        return "Give a student in Malaysia three short food-waste prevention suggestions. "
                + "Use only this seven-day report. Used and wasted items are quantities. "
                + "The waste rate is based on quantity. Total waste cost is in RM. "
                + "Used items have no recorded price. Do not invent costs or savings. "
                + "If there are no records, explain what the student can record.\n"
                + week.generateReport();
    }

    /** Load LS's file once into a fresh tracker and select today and the previous six days. */
    private WasteTracker readWeek() throws IOException {
        WasteTracker all = live == null ? new WasteTracker() : live;
        WasteTracker recent = new WasteTracker();
        try {
            if (live == null) FileManager.loadHistory(all, new waste.BatchDates(), java.nio.file.Paths.get("data", "waste_history.txt"));
            LocalDate today = LocalDate.now();
            LocalDate first = today.minusDays(6);
            for (int i = 0; i < all.getCount(); i++) {
                UsageRecord record = all.getRecord(i);
                LocalDate date = readDate(record);
                checkWastePrice(record);
                if (!date.isBefore(first) && !date.isAfter(today)) {
                    recent.addRecord(record);
                }
            }
        } catch (DataFileException error) {
            throw new IOException("Check data/waste_history.txt: " + error.getMessage(), error);
        } catch (InvalidRecordException error) {
            throw new IOException("Invalid record in data/waste_history.txt: " + error.getMessage(), error);
        } catch (ArrayIndexOutOfBoundsException error) {
            // A row containing only separators has no fields for LS's file reader.
            throw new IOException("Check data/waste_history.txt for a row containing only | separators.", error);
        }
        return recent;
    }

    /** Tell the student which food has an invalid date. */
    private LocalDate readDate(UsageRecord record) throws IOException {
        try {
            return LocalDate.parse(record.getDate());
        } catch (DateTimeParseException error) {
            throw new IOException("Invalid date for " + record.getFoodName()
                    + " in data/waste_history.txt. Use YYYY-MM-DD.", error);
        }
    }

    /** Check the unit price before LS's tracker multiplies it by the wasted quantity. */
    private void checkWastePrice(UsageRecord record) throws IOException {
        if (record instanceof WastedRecord) {
            WastedRecord discarded = (WastedRecord) record;
            double price = discarded.getPrice();
            if (!Double.isFinite(price) || price < 0) {
                throw new IOException("Invalid waste price for " + record.getFoodName()
                        + " in data/waste_history.txt. Use a non-negative RM amount.");
            }
        }
    }

    /** Give three practical suggestions using the same weekly report as the online prompt. */
    @Override
    protected String offlineAnswer() {
        if (week.getCount() == 0) {
            return "No usage or waste records in the last seven days.\n"
                    + "1. Record the quantity and date when you use food.\n"
                    + "2. When discarding food, add its unit price and the reason.\n"
                    + "3. Review the report after logging your next meals.";
        }
        String shopping = "1. Keep buying portions you can finish.";
        if (week.getTotalQuantityByType("WASTED") > 0) {
            shopping = "1. Check your stock before buying the food with the most wasted units: "
                    + week.getMostWastedFood() + ".";
        }
        return "Last seven days (waste cost in RM):\n" + week.generateReport() + shopping
                + "\n2. Plan your next meal around food that will expire soon."
                + "\n3. Compare next week's wasted quantity with this week's total.";
    }
}
