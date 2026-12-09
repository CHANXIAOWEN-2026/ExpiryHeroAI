package expiryheroai;
public class DonationDirectoryTest {
    public static void main(String[] args) throws Exception {
        DonationDirectory d=new DonationDirectory();
        check(d.size()==3);
        check(d.search("Kuala Lumpur","","Both").length==3);
        check(d.search("Kuala Lumpur","Cheras","Food banks").length==1);
        check(d.search("Kuala Lumpur","","Charitable organisations").length==1);
        check(d.search("Selangor","","Both").length==0);
        for(DonationDirectory.Centre c:d.search("Kuala Lumpur","","Both")) System.out.println(c.name+" | "+c.phone+" | "+c.website);
        System.out.println("Donation directory tests passed");
    }
    private static void check(boolean ok) { if(!ok) throw new AssertionError("Directory test failed"); }
}
