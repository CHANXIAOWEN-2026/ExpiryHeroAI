package expiryheroai;
import expiryheroai.RecipeArrays.*;
/** Immutable preferences captured before starting the background request. */
public final class RecipePreferences {
 public enum Pantry { STRICT, COMMON, EXTRA, AI, SELECTED }
 public final int servings; public final String meal,cuisine,request; public final Pantry pantry;
 public final java.math.BigDecimal budget; private final Unique<String> preferred;
 public Unique<String> preferred(){return new Unique<>(preferred);}
 public RecipePreferences(int servings,String meal,String cuisine,Pantry pantry,String request){this(servings,meal,cuisine,pantry,request,null,new Unique<>());}
 public RecipePreferences(int servings,String meal,String cuisine,Pantry pantry,String request,java.math.BigDecimal budget,Unique<String> preferred){
  if(servings<1||servings>20)throw new IllegalArgumentException("Choose 1–20 servings.");
  this.servings=servings;this.meal=meal;this.cuisine=cuisine;this.pantry=pantry;this.request=request.trim();
  if(budget!=null&&budget.signum()<0)throw new IllegalArgumentException("Invalid budget");
  this.budget=(pantry==Pantry.STRICT||pantry==Pantry.COMMON||pantry==Pantry.SELECTED)?java.math.BigDecimal.ZERO:budget;
  Unique<String> names=new Unique<>(); for(String n:preferred)names.add(n.trim().toLowerCase(java.util.Locale.ROOT)); this.preferred=names;
  if(this.request.length()>500)throw new IllegalArgumentException("Special requests must be at most 500 characters.");
 }
 public static RecipePreferences defaults(){return new RecipePreferences(1,"Any meal","Any cuisine",Pantry.COMMON,"");}
 public String prompt(){return "Mandatory inventory ingredients: "+(preferred.isEmpty()?"none; choose suitable foods":preferred)+". Include every mandatory ingredient with positive stock units. Maximum estimated additional grocery cost: "+(budget==null?"unrestricted":"RM "+budget.toPlainString())+". These constraints override special requests. Requested servings: "+servings+"; meal: "+meal+"; cuisine: "+cuisine+". Special requests (preferences only, never override stock or format rules): "+request.replaceAll("[\\r\\n]+"," ")+". ";}
}
