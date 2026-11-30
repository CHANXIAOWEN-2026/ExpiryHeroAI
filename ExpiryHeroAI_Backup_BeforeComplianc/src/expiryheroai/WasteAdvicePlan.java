package expiryheroai;
import java.util.*;
/** Accepts usable advice without rejecting harmless formatting differences. */
public final class WasteAdvicePlan {
    public static final class Tip {
        public final String category,title,detail;
        Tip(String c,String t,String d){category=c;title=t;detail=d;}
    }
    public final List<Tip> tips;
    public final String next;
    private WasteAdvicePlan(List<Tip> t,String n){tips=Collections.unmodifiableList(new ArrayList<>(t));next=n;}
    public static WasteAdvicePlan parse(String text){
        List<Tip> tips=new ArrayList<>(); String next=null;
        Set<String> categories=new HashSet<>(Arrays.asList("SHOP","STORAGE","EXPIRY","MEALS","TRACK","MONEY","OTHER"));
        if(text==null)throw new IllegalArgumentException("No advice");
        for(String raw:text.split("\\R")){
            String line=raw.trim().replaceFirst("^(?:[-*•]|\\d+[.)])\\s+", "").replace("**", "").replace("`", "").replace('｜','|').trim();
            String[] p=line.split("\\|",4);
            if(p.length==4&&p[0].trim().equalsIgnoreCase("TIP")&&tips.size()<5){
                String c=p[1].trim().toUpperCase(Locale.ROOT), t=p[2].trim(), d=p[3].trim();
                if(!t.isEmpty()&&!d.isEmpty()&&tips.stream().noneMatch(x->x.title.equalsIgnoreCase(t)))tips.add(new Tip(categories.contains(c)?c:"OTHER",t,d));
            }else if(p.length>=2&&p[0].trim().equalsIgnoreCase("NEXT")&&next==null){String n=line.substring(line.indexOf('|')+1).trim();int separator=n.indexOf('|');if(separator>=0&&categories.contains(n.substring(0,separator).trim().toUpperCase(Locale.ROOT)))n=n.substring(separator+1).trim();if(!n.isEmpty())next=n;}
        }
        if(tips.isEmpty())throw new IllegalArgumentException("No readable advice");
        return new WasteAdvicePlan(tips,next==null?"":next);
    }
}
