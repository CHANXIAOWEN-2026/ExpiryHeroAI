package expiryheroai;
import java.time.LocalDate;
import waste.*;
public class WasteAnalysisTest {
 public static void main(String[] args)throws Exception{
 LocalDate d=LocalDate.of(2026,11,27); WasteTracker t=new WasteTracker();
 t.addRecord(new UsedRecord("Rice",12,d.toString()));
 t.addRecord(new WastedRecord("Milk",2,d.minusDays(6).toString(),7,"EXPIRED"));
 t.addRecord(new WastedRecord("Bread",3,d.toString(),3,"SPOILED"));
 t.addRecord(new WastedRecord("Apple",1,d.toString(),2,"LEFTOVER"));
 t.addRecord(new WastedRecord("Milk",1,d.minusDays(7).toString(),7,"EXPIRED"));
 t.addRecord(new UsedRecord("Future",9,d.plusDays(1).toString()));
 WasteAnalysis a=WasteAnalysis.recent(t,7,d);
 if(a.used!=12||a.wasted!=6||a.loss.doubleValue()!=25||Math.abs(a.rate()-33.333333)>0.0001||a.lossByFood.get("Milk").doubleValue()!=14||a.wastedByReason.get("SPOILED")!=3)throw new AssertionError("Recent totals");
 if(WasteAnalysis.previous(t,7,d).wasted!=1||WasteAnalysis.analyse(t,null,d).wasted!=7||WasteAnalysis.recent(new WasteTracker(),7,d).rate()!=0)throw new AssertionError("Period boundaries");
 System.out.println("Waste analysis tests passed");
 }
}
