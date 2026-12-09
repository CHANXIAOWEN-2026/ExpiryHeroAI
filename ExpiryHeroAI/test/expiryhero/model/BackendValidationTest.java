package expiryhero.model;
import expiryhero.exception.InvalidFoodException;
import java.time.LocalDate;
import expiryhero.storage.InventoryFileManager;
import java.nio.file.Files;
import waste.WasteTracker;
import waste.BatchDates;
import waste.UsageRecord;
import waste.WastedRecord;
import waste.WasteRecordEditor;
import waste.FileManager;
import expiryheroai.WasteAdviceFeature;
public class BackendValidationTest {
    private static void check(boolean ok) { if (!ok) throw new AssertionError("Validation failed"); }
    public static void main(String[] args) throws Exception {
        LocalDate d = LocalDate.now(); InventoryManager m = new InventoryManager();
        check(!m.addFood((FoodItem)null));
        check(!m.addFood(new FoodItem("Milk",0,d)));
        try { new FoodItem(" ",1,d); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
        try { new FoodItem("Milk",-1,d); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
        try { new FoodItem("Milk",1,null); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
        check(m.addFood("Milk",Integer.MAX_VALUE,d));
        check(!m.addFood(new FoodItem("milk",1,d)));
        try { m.addFood("Milk",1,d); throw new AssertionError(); } catch (InvalidFoodException expected) {}
        check(!m.updateQuantity("Milk",d,-1)); check(!m.updateQuantity("Milk",d,0));
        try { m.getFoodAt(0).setQuantity(-1); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
        check(m.getFoodAt(0).getQuantity()==Integer.MAX_VALUE);
        check(m.updateQuantity("Milk",d,3));
        WasteTracker w=new WasteTracker(); BatchDates dates=new BatchDates();
        UsageRecord r=new WastedRecord("Milk",2,d.toString(),5,"EXPIRED"); w.addRecord(r); dates.put(r,d);
        WasteRecordEditor.update(m,w,dates,0,3,6,"SPOILED");
        check(m.getFoodAt(0).getQuantity()==2 && w.getTotalWasteCost()==18);
        var dir=Files.createTempDirectory("expiry-test"); var f=new InventoryFileManager(dir.resolve("inventory.txt")); f.save(m);
        InventoryManager loaded=new InventoryManager(); check(f.load(loaded)); check(loaded.getFoodAt(0).getQuantity()==2);
        FileManager.saveHistory(w,dates,dir.resolve("history.txt")); WasteTracker restored=new WasteTracker(); FileManager.loadHistory(restored,new BatchDates(),dir.resolve("history.txt")); check(restored.getTotalWasteCost()==18);
        check(new WasteAdviceFeature().run().contains("Offline rules"));
        System.out.println("PASS backend validation, overflow, record editing, persistence and offline waste advice");
    }
}
