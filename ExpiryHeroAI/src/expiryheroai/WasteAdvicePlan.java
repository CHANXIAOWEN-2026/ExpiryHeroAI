package expiryheroai;
import java.util.Arrays;
import java.util.Locale;
/** Accepts usable advice without rejecting harmless formatting differences. */
public final class WasteAdvicePlan {
    public static final class Tip {
        public final String category,title,detail;
        Tip(String c,String t,String d){category=c;title=t;detail=d;}
    }
    public final Tip[] tips;
    public final String next;
    private WasteAdvicePlan(Tip[] t,String n){tips=t.clone();next=n;}
    private static boolean contains(String[] values,String value){for(String v:values)if(v.equals(value))return true;return false;}
    public static WasteAdvicePlan parse(String text){
        Tip[] tips=new Tip[5]; int count=0; String next=null;
        String[] categories={"SHOP","STORAGE","EXPIRY","MEALS","TRACK","MONEY","OTHER"};
        if(text==null)throw new IllegalArgumentException("No advice");
        text=text.replace('｜','|').replace("**", "").replace("`", "");
        text=text.replaceAll("(?i)(?=(?:TIP\\s*\\|\\s*(?:SHOP|STORAGE|EXPIRY|MEALS|TRACK|MONEY|OTHER)\\s*\\||NEXT\\s*\\|))", "\n");
        for(String raw:text.split("\\R")){
            String line=raw.trim().replaceFirst("^(?:[-*•]|\\d+[.)])\\s+", "").replace("**", "").replace("`", "").replace('｜','|').trim();
            String[] p=line.split("\\|",4);
            if(p.length==4&&p[0].trim().equalsIgnoreCase("TIP")&&count<5){
                String c=p[1].trim().toUpperCase(Locale.ROOT), t=p[2].trim(), d=p[3].trim();
                boolean duplicate=false; for(int i=0;i<count;i++)if(tips[i].title.equalsIgnoreCase(t))duplicate=true;
                if(!t.isEmpty()&&!d.isEmpty()&&!duplicate)tips[count++]=new Tip(contains(categories,c)?c:"OTHER",t,d);
            }else if(p.length>=2&&p[0].trim().equalsIgnoreCase("NEXT")&&next==null){String n=line.substring(line.indexOf('|')+1).trim();int separator=n.indexOf('|');if(separator>=0&&contains(categories,n.substring(0,separator).trim().toUpperCase(Locale.ROOT)))n=n.substring(separator+1).trim();if(!n.isEmpty())next=n;}
        }
        if(count==0)throw new IllegalArgumentException("No readable advice");
        return new WasteAdvicePlan(Arrays.copyOf(tips,count),next==null?"":next);
    }
}
