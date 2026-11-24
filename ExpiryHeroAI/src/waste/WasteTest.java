/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package waste;

/**
 *
 * @author LI SHAN
 */
public class WasteTest {
    public static void main(String[] args) {
        WasteTracker tracker = new WasteTracker();

        try {
            tracker.addRecord(new UsedRecord("Milk", 1, "2026-11-20"));
            tracker.addRecord(new UsedRecord("Egg", 6, "2026-11-21"));
            tracker.addRecord(new WastedRecord("Bread", 2, "2026-11-22", 4.00, "EXPIRED"));
            tracker.addRecord(new WastedRecord("Apple", 2, "2026-11-23", 1.50, "SPOILED"));
            tracker.addRecord(new WastedRecord("bread", 1, "2026-11-23", 4.00, "EXPIRED"));

            FileManager.save(tracker, "waste.txt");
            System.out.println(tracker.generateReport());
        } catch (InvalidRecordException | DataFileException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

