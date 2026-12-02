/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
public class WasteTracker {
    private UsageRecord[] records = new UsageRecord[2];  // 故意设很小，方便测试扩容
    private int count = 0;

    // 添加记录：先检查数据，再放进数组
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

    // 数组满了：造一个两倍大的新数组，把旧数据抄过去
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

    // 统计：某种类型有几条记录
    public int countByType(String type) {
        int result = 0;
        for (int i = 0; i < count; i++) {
            if (records[i].getType().equals(type)) {
                result++;
            }
        }
        return result;
    }

    // 统计：浪费的总金额（单价 × 数量）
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
        // 某种类型（USED / WASTED）的物品总数量
    public int getTotalQuantityByType(String type) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (records[i].getType().equals(type)) {
                total += records[i].getQuantity();
            }
        }
        return total;
    }

    // 浪费率 = 浪费数量 / (用掉 + 浪费) × 100
    public double getWasteRate() {
        int used = getTotalQuantityByType("USED");
        int wasted = getTotalQuantityByType("WASTED");
        if (used + wasted == 0) {
            return 0;   // 没有数据，避免除以 0
        }
        return wasted * 100.0 / (used + wasted);
    }

    // 某个原因（EXPIRED / SPOILED / LEFTOVER）的浪费数量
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

    // 浪费最多的食物，返回例如 "Bread (3)"
    public String getMostWastedFood() {
        String[] names = new String[count];   // 平行数组：名字
        int[] totals = new int[count];        // 平行数组：对应的浪费数量
        int n = 0;                            // 目前出现过几种食物

        for (int i = 0; i < count; i++) {
            if (records[i] instanceof WastedRecord) {
                // 先找这个食物名是否已经出现过
                int pos = -1;
                for (int j = 0; j < n; j++) {
                    if (names[j].equalsIgnoreCase(records[i].getFoodName())) {
                        pos = j;
                        break;
                    }
                }
                // 没出现过就新增一格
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

    // 整份报告，返回一段文字，由 GUI 决定怎么显示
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
