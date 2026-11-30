/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
import java.io.*;

public class FileManager {

    // 保存：把每条记录变成一行文字，写进文件
    public static void save(WasteTracker tracker, String filename) throws DataFileException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (int i = 0; i < tracker.getCount(); i++) {
                out.println(tracker.getRecord(i).toFileString());
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot save to " + filename);
        }
    }

    // 读取：一行一行读，拆开，变回对象，放进 tracker
    public static void load(WasteTracker tracker, String filename) throws DataFileException {
        File file = new File(filename);
        if (!file.exists()) {
            return;   // 第一次运行还没有文件，这是正常的
        }

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) {
                    continue;   // 跳过空行
                }
                tracker.addRecord(parseLine(line, lineNo));
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + filename);
        } catch (InvalidRecordException e) {
            throw new DataFileException("Invalid data in file: " + e.getMessage());
        }
    }

    // 把一行文字变回 UsedRecord 或 WastedRecord
    private static UsageRecord parseLine(String line, int lineNo) throws DataFileException {
        String[] p = line.split("\\|");
        try {
            if (p[0].equals("USED") && p.length == 4) {
                return new UsedRecord(p[1], Integer.parseInt(p[2]), p[3]);
            }
            if (p[0].equals("WASTED") && p.length == 6) {
                return new WastedRecord(p[1], Integer.parseInt(p[2]), p[3],
                                        Double.parseDouble(p[4]), p[5]);
            }
        } catch (NumberFormatException e) {
            throw new DataFileException("Line " + lineNo + ": invalid number");
        }
        throw new DataFileException("Line " + lineNo + ": wrong format");
    }

    // GUI history format includes the original inventory batch expiry date.
    public static void saveHistory(WasteTracker tracker,
            java.util.Map<UsageRecord, java.time.LocalDate> dates,
            java.nio.file.Path file) throws DataFileException {
        java.nio.file.Path temp = null;
        try {
            java.util.List<String> lines = new java.util.ArrayList<>();
            for (int i = 0; i < tracker.getCount(); i++) {
                UsageRecord r = tracker.getRecord(i);
                java.time.LocalDate expiry = dates.get(r);
                if (expiry == null) throw new IOException("Missing original expiry date");
                String name = java.util.Base64.getEncoder().encodeToString(
                        r.getFoodName().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                String line = r.getType()+"|"+name+"|"+r.getQuantity()+"|"+r.getDate()+"|"+expiry;
                if (r instanceof DonationRecord) {
                    DonationRecord d=(DonationRecord)r;
                    line += "|"+java.util.Base64.getEncoder().encodeToString(d.recipient.getBytes(java.nio.charset.StandardCharsets.UTF_8))+"|"+d.donationId+"|"+d.nearExpiry;
                }
                if (r instanceof WastedRecord) {
                    WastedRecord w = (WastedRecord) r;
                    line += "|"+w.getPrice()+"|"+w.getReason();
                }
                lines.add(line);
            }
            file = file.toAbsolutePath();
            java.nio.file.Files.createDirectories(file.getParent());
            temp = java.nio.file.Files.createTempFile(file.getParent(), "waste-", ".tmp");
            java.nio.file.Files.write(temp, lines, java.nio.charset.StandardCharsets.UTF_8);
            try {
                java.nio.file.Files.move(temp, file, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                java.nio.file.Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot save waste history: " + e.getMessage());
        } finally {
            if (temp != null) try { java.nio.file.Files.deleteIfExists(temp); } catch (IOException ignored) { }
        }
    }

    public static void loadHistory(WasteTracker tracker,
            java.util.Map<UsageRecord, java.time.LocalDate> dates,
            java.nio.file.Path file) throws DataFileException {
        if (tracker.getCount() != 0 || !dates.isEmpty()) throw new DataFileException("History must be empty before loading");
        if (java.nio.file.Files.notExists(file)) return;
        WasteTracker checked = new WasteTracker();
        java.util.IdentityHashMap<UsageRecord, java.time.LocalDate> checkedDates = new java.util.IdentityHashMap<>();
        int lineNo = 0;
        long total = 0;
        double cost = 0;
        try {
            for (String line : java.nio.file.Files.readAllLines(file, java.nio.charset.StandardCharsets.UTF_8)) {
                lineNo++;
                String[] p = line.split("\\|", -1);
                boolean donated = p.length == 8 && "USED".equals(p[0]);
                boolean used = (p.length == 5 && "USED".equals(p[0])) || donated;
                boolean wasted = p.length == 7 && "WASTED".equals(p[0]);
                if (!used && !wasted) throw new IllegalArgumentException("Wrong format");
                String name = new String(java.util.Base64.getDecoder().decode(p[1]), java.nio.charset.StandardCharsets.UTF_8);
                int quantity = Integer.parseInt(p[2]);
                java.time.LocalDate.parse(p[3]);
                java.time.LocalDate expiry = java.time.LocalDate.parse(p[4]);
                if (quantity <= 0 || (total += quantity) > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid total quantity");
                UsageRecord r;
                if (donated) {
                    java.util.UUID.fromString(p[6]);
                    if (!p[7].equals("true") && !p[7].equals("false")) throw new IllegalArgumentException("Invalid donation flag");
                    r = new DonationRecord(name,quantity,p[3],new String(java.util.Base64.getDecoder().decode(p[5]),java.nio.charset.StandardCharsets.UTF_8),p[6],Boolean.parseBoolean(p[7]));
                } else if (used) r = new UsedRecord(name, quantity, p[3]);
                else {
                    double price = Double.parseDouble(p[5]);
                    if (!Double.isFinite(price) || price < 0 || !Double.isFinite(cost += price * quantity)
                            || !java.util.Arrays.asList("EXPIRED", "SPOILED", "LEFTOVER").contains(p[6]))
                        throw new IllegalArgumentException("Invalid waste details");
                    r = new WastedRecord(name, quantity, p[3], price, p[6]);
                }
                checked.addRecord(r);
                checkedDates.put(r, expiry);
            }
            for (int i = 0; i < checked.getCount(); i++) tracker.addRecord(checked.getRecord(i));
            dates.putAll(checkedDates);
        } catch (IOException | InvalidRecordException | RuntimeException e) {
            throw new DataFileException("Cannot load waste history (line " + lineNo + "): " + e.getMessage());
        }
    }
}
