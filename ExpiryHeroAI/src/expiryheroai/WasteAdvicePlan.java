package expiryheroai;
import java.util.*;
/** Strict parser for the coach's line-based response. */
public final class WasteAdvicePlan {
    public static final class Tip {
        public final String category,title,detail;
        Tip(String c,String t,String d){category=c;title=t;detail=d;}
    }
    public final List<Tip> tips;
    public final String next;
    private WasteAdvicePlan(List<Tip> t,String n){tips=Collections.unmodifiableList(t);next=n;}
    public static WasteAdvicePlan parse(String text){
        List<Tip> tips=new ArrayList<>(); String next=null;
        Set<String> categories=new HashSet<>(Arrays.asList("SHOP","STORAGE","EXPIRY","MEALS","TRACK","MONEY","OTHER"));
        for(String raw:text.split("\\R")){
            String line=raw.trim().replaceFirst("^[-*•]\\s+", "").replace("**", "").replace("`", "").trim(); if(line.isEmpty()||line.startsWith("```"))continue;
            String[] p=line.split("\\|",-1); for(int i=0;i<p.length;i++)p[i]=p[i].trim();
            if(p.length==4&&p[0].equalsIgnoreCase("TIP")&&categories.contains(p[1].toUpperCase(Locale.ROOT))&&!p[2].trim().isEmpty()&&!p[3].trim().isEmpty()&&p[2].length()<=120&&p[3].length()<=800&&tips.size()<5)tips.add(new Tip(p[1].toUpperCase(Locale.ROOT),p[2].trim(),p[3].trim()));
            else if(p.length==2&&p[0].equalsIgnoreCase("NEXT")&&next==null&&!p[1].trim().isEmpty()&&p[1].length()<=800)next=p[1].trim();
            else if(p[0].equalsIgnoreCase("TIP")||p[0].equalsIgnoreCase("NEXT")) throw new IllegalArgumentException("Invalid advice format");
        }
        if(tips.size()<3||next==null)throw new IllegalArgumentException("Incomplete advice");
        return new WasteAdvicePlan(tips,next);
    }
}
