package waste;

/**
 *
 * @author LI SHAN
 */
public class WasteTracker {
    private UsageRecord[] records = new UsageRecord[2];  // deliberately small so growth is easy to test
    private int count = 0;

    // Add a record: validate first, then store it in the array
    public void addRecord(UsageRecord r) throws InvalidRecordException {
        if (r == null) {
            throw new InvalidRecordException("Record cannot be null");
        }
        if (r.getFoodName() == null || r.getFoodName().trim().isEmpty()) {
            throw new InvalidRecordException("Food name cannot be empty");
        }
        if (r.getQuantity() <= 0) {
            throw new InvalidRecordException("Quantity must be greater than 0");
        }

        if (count == records.length) {
            grow();
        }
        records[count++] = r;
    }

    // Array full: make a new array twice as big and copy the old data over
    private void grow() {
        UsageRecord[] bigger = new UsageRecord[records.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = records[i];
        }
        records = bigger;
    }

    public boolean removeRecord(int index) {
        if (index < 0 || index >= count) return false;
        for (int i = index; i < count - 1; i++) records[i] = records[i + 1];
        records[--count] = null;
        return true;
    }

    public void replaceRecord(int index, UsageRecord record) throws InvalidRecordException {
        if(index<0 || index>=count || record==null || record.getFoodName()==null || record.getFoodName().trim().isEmpty() || record.getQuantity()<=0)
            throw new InvalidRecordException("Invalid replacement record");
        records[index]=record;
    }

    public int getCount() {
        return count;
    }

    public UsageRecord getRecord(int index) {
        return records[index];
    }

    // Statistics: number of records of one type
    public int countByType(String type) {
        int result = 0;
        for (int i = 0; i < count; i++) {
            if (records[i].getType().equals(type)) {
                result++;
            }
        }
        return result;
    }

    // Statistics: total waste cost (unit price x quantity)
    public double getTotalWasteCost() {
        double total = 0;
        for (int i = 0; i < count; i++) {
            if (records[i] instanceof WastedRecord) {
                WastedRecord w = (WastedRecord) records[i];
                total += w.getPrice() * w.getQuantity();
            }
        }
        return total;
    }
        // Total quantity of one type (USED / WASTED)
    public int getTotalQuantityByType(String type) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (records[i].getType().equals(type)) {
                total += records[i].getQuantity();
            }
        }
        return total;
    }

    // Waste rate = wasted / (used + wasted) x 100
    public double getWasteRate() {
        int used = getTotalQuantityByType("USED");
        int wasted = getTotalQuantityByType("WASTED");
        if (used + wasted == 0) {
            return 0;   // no data: avoid dividing by 0
        }
        return wasted * 100.0 / (used + wasted);
    }

    // Wasted quantity for one reason (EXPIRED / SPOILED / LEFTOVER)
    public int getWasteQuantityByReason(String reason) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (records[i] instanceof WastedRecord) {
                WastedRecord w = (WastedRecord) records[i];
                if (w.getReason().equalsIgnoreCase(reason)) {
                    total += w.getQuantity();
                }
            }
        }
        return total;
    }

    // Most wasted food, returns e.g. "Bread (3)"
    public String getMostWastedFood() {
        String[] names = new String[count];   // parallel array: names
        int[] totals = new int[count];        // parallel array: matching wasted totals
        int n = 0;                            // how many different foods seen so far

        for (int i = 0; i < count; i++) {
            if (records[i] instanceof WastedRecord) {
                // first check whether this food name was already seen
                int pos = -1;
                for (int j = 0; j < n; j++) {
                    if (names[j].equalsIgnoreCase(records[i].getFoodName())) {
                        pos = j;
                        break;
                    }
                }
                // not seen before: add a new slot
                if (pos == -1) {
                    names[n] = records[i].getFoodName();
                    pos = n;
                    n++;
                }
                totals[pos] += records[i].getQuantity();
            }
        }

        if (n == 0) {
            return "None";
        }
        int best = 0;
        for (int j = 1; j < n; j++) {
            if (totals[j] > totals[best]) {
                best = j;
            }
        }
        return names[best] + " (" + totals[best] + ")";
    }

    // Whole report as text; the GUI decides how to display it
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== Waste Report =====\n");
        sb.append("Records: ").append(count).append("\n");
        sb.append("Used items: ").append(getTotalQuantityByType("USED")).append("\n");
        sb.append("Wasted items: ").append(getTotalQuantityByType("WASTED")).append("\n");
        sb.append("Waste rate: ").append(String.format("%.1f", getWasteRate())).append("%\n");
        sb.append("Total waste cost: ").append(String.format("%.2f", getTotalWasteCost())).append("\n");
        sb.append("Most wasted food: ").append(getMostWastedFood()).append("\n");
        sb.append("Waste by reason:\n");
        sb.append("  EXPIRED: ").append(getWasteQuantityByReason("EXPIRED")).append("\n");
        sb.append("  SPOILED: ").append(getWasteQuantityByReason("SPOILED")).append("\n");
        sb.append("  LEFTOVER: ").append(getWasteQuantityByReason("LEFTOVER")).append("\n");
        return sb.toString();
    }
}
