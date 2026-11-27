package expiryheroai;
import expiryhero.model.FoodItem;
import java.util.*;
/** Strict, dependency-free structured recipe parser. */
public final class RecipePlan {
 public String title, description, tip, difficulty; public int minutes, servings;
 public final List<String> pantry=new ArrayList<>(), extra=new ArrayList<>();
 public final Map<String,java.math.BigDecimal> prices=new LinkedHashMap<>();
 public java.math.BigDecimal additionalCost(){return prices.values().stream().reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);}
 public final List<String> steps=new ArrayList<>(); public final List<Usage> usage=new ArrayList<>();
 public final List<Usage> allIngredients=new ArrayList<>();
 public final Map<String,String> amounts=new HashMap<>();
 public final Map<Integer,String> skipped=new HashMap<>();
 public static final class Usage { public final FoodItem food; public final int used; Usage(FoodItem f,int n){food=f;used=n;} }
 private static boolean isSeasoning(String name){return seasonings().contains(name);}
 private static List<String> seasonings(){return Arrays.asList("salt","sugar","oil","cooking oil","olive oil","vegetable oil","pepper","black pepper","white pepper","soy sauce","dark soy sauce","light soy sauce","fish sauce","oyster sauce","chilli sauce","chili sauce","ketchup","vinegar","water","cinnamon","cinnamon powder","vanilla extract","honey","paprika","cumin","turmeric","chilli powder","chili powder","mixed herbs","butter","garlic","garlic powder","thyme","tomato sauce");}
 // Conservative word-boundary check for known pantry ingredients in cooking steps.
 private void validateStepSeasonings(){
  List<String> names=new ArrayList<>(seasonings());
  names.addAll(amounts.keySet());
  names.sort(Comparator.comparingInt(String::length).reversed());
  for(String step:steps){
   String remaining=step.toLowerCase(Locale.ROOT);
   for(String name:names){
    if(name.equals("water"))continue; // washing and boiling water can be implicit
    java.util.regex.Pattern pattern=java.util.regex.Pattern.compile("(?<![\\p{L}\\p{N}])"+java.util.regex.Pattern.quote(name)+"(?![\\p{L}\\p{N}])");
    if(pattern.matcher(remaining).find()){
     if(!amounts.containsKey(name))throw new IllegalArgumentException("Cooking step mentions unlisted seasoning: "+name);
     remaining=pattern.matcher(remaining).replaceAll(" ");
    }
   }
  }
 }
 private static void addItems(List<String> target,String value){
  for(String item:value.split(";",-1)){
   String[] parts=item.trim().split(",",-1);
   if(parts.length!=2||parts[0].trim().isEmpty()||parts[1].trim().isEmpty())throw new IllegalArgumentException("Invalid ingredient format");
   target.add(parts[0].trim()+", "+parts[1].trim());
  }
 }
 public static RecipePlan parse(String text, FoodItem[] lots){
  return parse(text,lots,lots,RecipePreferences.Pantry.EXTRA);
 }
 public static RecipePlan parse(String text, FoodItem[] lots, FoodItem[] inventory, RecipePreferences.Pantry policy){
  RecipePlan p=new RecipePlan(); Set<Integer> seen=new HashSet<>(); boolean end=false;
  for(String raw:text.split("\\R")){String line=raw.trim(); if(line.isEmpty())continue; if(end)throw new IllegalArgumentException(); int colon=line.indexOf(':'); if(line.equals("END")){end=true;continue;} if(colon<0)throw new IllegalArgumentException("Unrecognised line: "+line); String k=line.substring(0,colon),v=line.substring(colon+1).trim(); if(v.isEmpty())throw new IllegalArgumentException();
   switch(k){case "ITEM":
    String[] item=v.split(",",3); if(item.length!=3||item[0].trim().isEmpty()||item[2].trim().isEmpty())throw new IllegalArgumentException("Invalid ITEM format: "+v);
    String name=item[0].trim(), amount=item[2].trim(); int qty=Integer.parseInt(item[1].trim().replaceFirst("(?i)\\s+units?$", ""));
    boolean known=false; int available=0; for(FoodItem f:inventory)if(f!=null&&f.getName().trim().equalsIgnoreCase(name))known=true;
    for(FoodItem f:lots)if(f.getName().trim().equalsIgnoreCase(name))available+=f.getQuantity();
    // Repair only the observed redundant 1,0 prefix for unlisted foods.
    // Never reinterpret stock quantities for known inventory ingredients.
    if (!known && qty == 1 && amount.matches("0\\s*,.+")) {
     amount = amount.substring(amount.indexOf(',') + 1).trim();
     qty = 0;
    }
    if (amount.isEmpty() || amount.matches("[0-9]+\\s*,.*"))
     throw new IllegalArgumentException("Ambiguous cooking amount: " + name);
    String key=name.toLowerCase(Locale.ROOT); if(p.amounts.putIfAbsent(key,amount)!=null)throw new IllegalArgumentException("Duplicate ingredient: "+name);
    if(known){if(qty<1||qty>available)throw new IllegalArgumentException("Invalid or excluded stock: "+name); int left=qty; for(int j=0;j<lots.length&&left>0;j++)if(lots[j].getName().trim().equalsIgnoreCase(name)){int take=Math.min(left,lots[j].getQuantity());if(!seen.add(j))throw new IllegalArgumentException("Duplicate stock: "+name);p.usage.add(new Usage(lots[j],take));left-=take;}}
    else {if(qty!=0)throw new IllegalArgumentException("Unlisted ingredient must have zero stock units: "+name);if(policy==RecipePreferences.Pantry.STRICT)throw new IllegalArgumentException("Unlisted food not allowed: "+name);if(isSeasoning(key))p.pantry.add(name+", "+amount);else if((policy==RecipePreferences.Pantry.EXTRA||policy==RecipePreferences.Pantry.AI))p.extra.add(name+", "+amount);else throw new IllegalArgumentException("Extra grocery not allowed: "+name);}break;
    case "PRICE": String[] price=v.split(",",-1); if(price.length!=2||!price[1].trim().matches("[0-9]{1,5}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Invalid PRICE: "+v); if(p.prices.putIfAbsent(price[0].trim().toLowerCase(Locale.ROOT),new java.math.BigDecimal(price[1].trim()))!=null)throw new IllegalArgumentException("Duplicate PRICE");break;
    case "TITLE":p.title=v;break;case "DESCRIPTION":p.description=v;break;case "MINUTES":p.minutes=Integer.parseInt(v);break;case "SERVINGS":p.servings=Integer.parseInt(v);break;case "DIFFICULTY":p.difficulty=v;break;case "TIP":p.tip=v;break;case "PANTRY":case "EXTRA":case "USE":case "SKIP":throw new IllegalArgumentException("Use ITEM fields only");case "STEP":p.steps.add(v);break;default:throw new IllegalArgumentException("Unknown field: "+k);}
  } if(!end)throw new IllegalArgumentException("Missing END marker (possibly truncated response)"); if(p.title==null||p.description==null||p.tip==null||p.difficulty==null||p.minutes<1||p.servings<1||p.steps.isEmpty()||p.usage.isEmpty())throw new IllegalArgumentException();Set<String> shopping=new HashSet<>();for(String entry:p.extra)shopping.add(entry.split(",",2)[0].trim().toLowerCase(Locale.ROOT));if(!shopping.equals(p.prices.keySet()))throw new IllegalArgumentException("PRICE required exactly once for each extra grocery, and no others");for(int j=0;j<lots.length;j++){int used=0;for(Usage u:p.usage)if(u.food==lots[j])used=u.used;if(used>0&&p.skipped.containsKey(j))throw new IllegalArgumentException("Ingredient both used and skipped: "+lots[j].getName());p.allIngredients.add(new Usage(lots[j],used));}p.validateStepSeasonings();return p;
 }
}
