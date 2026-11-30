package waste;
import java.time.LocalDate;
import java.util.Arrays;
/** Original expiry dates indexed by record identity, using arrays and a counter. */
public final class BatchDates {
 private UsageRecord[] records=new UsageRecord[8];
 private LocalDate[] dates=new LocalDate[8];
 private int count;
 private int index(UsageRecord r){for(int i=0;i<count;i++)if(records[i]==r)return i;return -1;}
 public LocalDate get(UsageRecord r){int i=index(r);return i<0?null:dates[i];}
 public void put(UsageRecord r,LocalDate d){int i=index(r);if(i<0){if(count==records.length){records=Arrays.copyOf(records,count*2);dates=Arrays.copyOf(dates,count*2);}i=count++;records[i]=r;}dates[i]=d;}
 public void remove(UsageRecord r){int i=index(r);if(i<0)return;System.arraycopy(records,i+1,records,i,count-i-1);System.arraycopy(dates,i+1,dates,i,count-i-1);records[--count]=null;dates[count]=null;}
 public void clear(){while(count>0){records[--count]=null;dates[count]=null;}}
 public int size(){return count;}
 public boolean isEmpty(){return count==0;}
 public void putAll(BatchDates other){for(int i=0;i<other.count;i++)put(other.records[i],other.dates[i]);}
}
