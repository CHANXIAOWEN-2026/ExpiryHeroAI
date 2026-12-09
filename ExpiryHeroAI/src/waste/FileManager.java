package waste;

/**
 *
 * @author LI SHAN
 */
import java.io.*;

public class FileManager {

    // Save: turn every record into one text line and write it to the file
    public static void save(WasteTracker tracker, String filename) throws DataFileException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (int i = 0; i < tracker.getCount(); i++) {
                out.println(tracker.getRecord(i).toFileString());
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot save to " + filename);
        }
    }

    // Load: read line by line, split, rebuild each object and put it in the tracker
    public static void load(WasteTracker tracker, String filename) throws DataFileException {
        File file = new File(filename);
        if (!file.exists()) {
            return;   // First run: the file does not exist yet, which is normal
        }

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) {
                    continue;   // skip blank lines
                }
                tracker.addRecord(parseLine(line, lineNo));
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + filename);
        } catch (InvalidRecordException e) {
            throw new DataFileException("Invalid data in file: " + e.getMessage());
        }
    }

    // Turn one text line back into a UsedRecord or WastedRecord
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
            BatchDates dates,
            java.nio.file.Path file) throws DataFileException {
        java.nio.file.Path temp = null;
        try {
            String[] lines = new String[tracker.getCount()];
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
                lines[i]=line;
            }
            file = file.toAbsolutePath();
            java.nio.file.Files.createDirectories(file.getParent());
            temp = java.nio.file.Files.createTempFile(file.getParent(), "waste-", ".tmp");
            try (BufferedWriter out=java.nio.file.Files.newBufferedWriter(temp, java.nio.charset.StandardCharsets.UTF_8)) { for(String line:lines){out.write(line);out.newLine();} }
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
            BatchDates dates,
            java.nio.file.Path file) throws DataFileException {
        if (tracker.getCount() != 0 || !dates.isEmpty()) throw new DataFileException("History must be empty before loading");
        if (java.nio.file.Files.notExists(file)) return;
        WasteTracker checked = new WasteTracker();
        BatchDates checkedDates = new BatchDates();
        int lineNo = 0;
        long total = 0;
        double cost = 0;
        try (BufferedReader in=java.nio.file.Files.newBufferedReader(file, java.nio.charset.StandardCharsets.UTF_8)) {
            String line; while ((line=in.readLine())!=null) {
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
                            || !("EXPIRED".equals(p[6]) || "SPOILED".equals(p[6]) || "LEFTOVER".equals(p[6])))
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
