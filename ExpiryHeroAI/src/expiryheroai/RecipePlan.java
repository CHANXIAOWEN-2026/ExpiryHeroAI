package expiryheroai;
import expiryhero.model.FoodItem;
import java.util.*;
/** Strict, dependency-free structured recipe parser. */
public final class RecipePlan {
 public String title, description, tip, difficulty; public int minutes, servings;
 public final List<String> steps=new ArrayList<>(); public final List<Usage> usage=new ArrayList<>();
 public static final class Usage { public final FoodItem food; public final int used; Usage(FoodItem f,int n){food=f;used=n;} }
 public static RecipePlan parse(String text, FoodItem[] lots){
  RecipePlan p=new RecipePlan(); Set<Integer> seen=new HashSet<>(); boolean end=false;
  for(String raw:text.split("\\R")){String line=raw.trim(); if(line.isEmpty())continue; if(end)throw new IllegalArgumentException(); int colon=line.indexOf(':'); if(line.equals("END")){end=true;continue;} if(colon<0)throw new IllegalArgumentException(); String k=line.substring(0,colon),v=line.substring(colon+1).trim(); if(v.isEmpty())throw new IllegalArgumentException();
   switch(k){case "TITLE":p.title=v;break;case "DESCRIPTION":p.description=v;break;case "MINUTES":p.minutes=Integer.parseInt(v);break;case "SERVINGS":p.servings=Integer.parseInt(v);break;case "DIFFICULTY":p.difficulty=v;break;case "TIP":p.tip=v;break;case "STEP":p.steps.add(v);break;case "USE":String[] a=v.split(",",-1);if(a.length!=2)throw new IllegalArgumentException();int id=Integer.parseInt(a[0].trim())-1,n=Integer.parseInt(a[1].trim());if(id<0||id>=lots.length||!seen.add(id)||n<1||n>lots[id].getQuantity())throw new IllegalArgumentException();p.usage.add(new Usage(lots[id],n));break;default:throw new IllegalArgumentException();}
  } if(!end||p.title==null||p.description==null||p.tip==null||p.difficulty==null||p.minutes<1||p.servings<1||p.steps.isEmpty()||p.usage.isEmpty())throw new IllegalArgumentException();return p;
 }
}
