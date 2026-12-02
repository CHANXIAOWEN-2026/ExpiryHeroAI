package waste;

import expiryhero.model.FoodItem;
import expiryhero.model.InventoryManager;
import java.time.LocalDate;

/** Corrects a history record and reconciles its original inventory batch. */
public final class WasteRecordEditor {
    private WasteRecordEditor() {}
    public static UsageRecord update(InventoryManager inventory, WasteTracker tracker,
            BatchDates dates, int index, int amount, double price, String reason) throws InvalidRecordException {
        if(index<0 || index>=tracker.getCount() || amount<=0) throw new InvalidRecordException("Quantity must be greater than 0");
        UsageRecord old=tracker.getRecord(index);
        LocalDate expiry=dates.get(old);
        if(expiry==null || old instanceof DonationRecord) throw new InvalidRecordException("Original batch date is unavailable.");
        boolean wasted=old instanceof WastedRecord;
        if(wasted && (!Double.isFinite(price)||price<0||!("EXPIRED".equals(reason)||"SPOILED".equals(reason)||"LEFTOVER".equals(reason))))
            throw new InvalidRecordException("Enter a valid non-negative unit price.");
        long total=amount;
        double cost=wasted?price*amount:0;
        for(int i=0;i<tracker.getCount();i++) if(i!=index){
            UsageRecord r=tracker.getRecord(i); total+=r.getQuantity();
            if(r instanceof WastedRecord) cost+=((WastedRecord)r).getPrice()*r.getQuantity();
        }
        if(total>Integer.MAX_VALUE || !Double.isFinite(cost)) throw new InvalidRecordException("Usage total is too large.");
        FoodItem stock=inventory.searchFood(old.getFoodName(),expiry);
        long remaining=(stock==null?0L:stock.getQuantity())+(long)old.getQuantity()-amount;
        if(remaining<0) throw new InvalidRecordException("Quantity must be between 1 and available stock.");
        if(remaining>Integer.MAX_VALUE) throw new InvalidRecordException("Inventory quantity would be too large.");
        UsageRecord replacement=wasted?new WastedRecord(old.getFoodName(),amount,old.getDate(),price,reason):new UsedRecord(old.getFoodName(),amount,old.getDate());
        boolean ok=true;
        if(stock==null && remaining>0) ok=inventory.addFood(new FoodItem(old.getFoodName(),(int)remaining,expiry));
        else if(stock!=null) ok=remaining==0?inventory.deleteFood(old.getFoodName(),expiry):inventory.updateQuantity(old.getFoodName(),expiry,(int)remaining);
        if(!ok) throw new InvalidRecordException("Inventory update failed.");
        tracker.replaceRecord(index,replacement); dates.remove(old); dates.put(replacement,expiry);
        return replacement;
    }
}
