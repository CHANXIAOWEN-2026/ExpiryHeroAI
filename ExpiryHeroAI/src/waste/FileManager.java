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
}
