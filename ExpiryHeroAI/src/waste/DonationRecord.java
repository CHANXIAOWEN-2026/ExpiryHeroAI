package waste;
public final class DonationRecord extends UsedRecord {
    public final String recipient, donationId;
    public final boolean nearExpiry;
    public DonationRecord(String food,int quantity,String date,String recipient,String id,boolean nearExpiry){
        super(food,quantity,date);
        if(recipient==null||recipient.trim().isEmpty()||id==null||id.isEmpty()) throw new IllegalArgumentException("Invalid donation metadata");
        this.recipient=recipient.trim(); this.donationId=id; this.nearExpiry=nearExpiry;
    }
}
