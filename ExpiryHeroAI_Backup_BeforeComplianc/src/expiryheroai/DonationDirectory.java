package expiryheroai;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Local directory: no AI-generated contact details. */
public final class DonationDirectory {
    public static final class Centre {
        public final String id, name, type, state, district, address, phone, website, policy, source, checked;
        private Centre(String[] p) {
            id=p[0]; name=p[1]; type=p[2]; state=p[3]; district=p[4]; address=p[5]; phone=p[6]; website=p[7]; policy=p[8]; source=p[9]; checked=p[10];
        }
    }
    private final Centre[] centres = new Centre[200];
    private int count;
    public DonationDirectory() throws IOException {
        InputStream stream = DonationDirectory.class.getResourceAsStream("food_donation_centres.txt");
        if (stream == null) throw new IOException("Donation directory resource missing.");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line; int number=0;
            while ((line=reader.readLine()) != null) {
                number++;
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] p=line.split("\\|", -1);
                if (p.length!=11 || count==centres.length) throw new IOException("Invalid directory row: "+number);
                for (int i=0;i<p.length;i++) { p[i]=p[i].trim(); if(p[i].isEmpty()) throw new IOException("Empty directory field: "+number); }
                centres[count++]=new Centre(p);
            }
        }
    }
    public int size() { return count; }
    public Centre[] search(String state, String district, String type) {
        Centre[] matches=new Centre[count]; int n=0;
        String area=district==null?"":district.trim().toLowerCase(Locale.ROOT);
        for(int i=0;i<count;i++) {
            Centre c=centres[i];
            if(!c.state.equalsIgnoreCase(state==null?"":state.trim())) continue;
            if(type!=null && !type.trim().isEmpty() && !type.equalsIgnoreCase("Both") && !c.type.equalsIgnoreCase(type.trim())) continue;
            if(!area.isEmpty() && !(c.district+" "+c.address).toLowerCase(Locale.ROOT).contains(area)) continue;
            matches[n++]=c;
        }
        Centre[] result=new Centre[n]; System.arraycopy(matches,0,result,0,n); return result;
    }
}
