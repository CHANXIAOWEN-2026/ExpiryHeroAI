package waste;
import java.nio.file.*;
import java.time.*;
import java.util.*;
public class DonationHistoryTest {
 public static void main(String[] args) throws Exception {
  Path f=Files.createTempFile("donation-test", ".txt");
  try {
   WasteTracker t=new WasteTracker(); Map<UsageRecord,LocalDate> dates=new IdentityHashMap<>();
   UsageRecord a=new UsedRecord("Rice",2,"2026-11-29");
   String id=UUID.randomUUID().toString();
   UsageRecord b=new DonationRecord("Apple",3,"2026-11-29","Charity | A",id,true);
   for(UsageRecord r:new UsageRecord[]{a,b}){t.addRecord(r);dates.put(r,LocalDate.of(2026,11,30));}
   FileManager.saveHistory(t,dates,f); WasteTracker restored=new WasteTracker(); Map<UsageRecord,LocalDate> rd=new IdentityHashMap<>(); FileManager.loadHistory(restored,rd,f);
   DonationRecord d=(DonationRecord)restored.getRecord(1);
   if(restored.getTotalQuantityByType("USED")!=5||!d.recipient.equals("Charity | A")||!d.donationId.equals(id)||!d.nearExpiry||restored.getRecord(0) instanceof DonationRecord||rd.size()!=2)throw new AssertionError();
   System.out.println("Donation history tests passed");
  }finally{Files.deleteIfExists(f);}
 }
}
