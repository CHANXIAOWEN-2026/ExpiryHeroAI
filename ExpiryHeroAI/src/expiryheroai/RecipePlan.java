package expiryheroai;
import expiryheroai.RecipeArrays.*;
import expiryhero.model.FoodItem;
import java.util.Comparator;
import java.util.Locale;
/** Strict, dependency-free structured recipe parser. */
public final class RecipePlan {
 public String title, description, tip, difficulty; public int minutes, servings;
 public final Rows<String> pantry=new Rows<>(), extra=new Rows<>();
 public final Pairs<String,java.math.BigDecimal> prices=new Pairs<>();
 private java.math.BigDecimal sumPrices(){java.math.BigDecimal total=java.math.BigDecimal.ZERO;for(java.math.BigDecimal v:prices.values())total=total.add(v);return total;}
 public java.math.BigDecimal additionalCost(){return sumPrices();}
 public final Rows<String> steps=new Rows<>(); public final Rows<Usage> usage=new Rows<>();
 public final Rows<Usage> allIngredients=new Rows<>();
 public final Pairs<String,String> displayNames=new Pairs<>();
 public String displayName(String name){return displayNames.getOrDefault(name.trim().toLowerCase(Locale.ROOT),name);}
 public final Pairs<String,String> amounts=new Pairs<>();
 public final Pairs<Integer,String> skipped=new Pairs<>();
 public static final class Usage { public final FoodItem food; public final int used; Usage(FoodItem f,int n){food=f;used=n;} }
 private static final Pairs<String,String> SEASONING_ALIASES = new Pairs<>();
 static {
  registerSeasoning("salt","table salt","食用盐","食盐","盐","精盐","garam","garam halus","உப்பு");
  registerSeasoning("black pepper","black pepper powder","ground black pepper","黑胡椒","黑胡椒粉","黑椒","lada hitam","merica hitam","serbuk lada hitam","கருப்பு மிளகு");
  registerSeasoning("white pepper","white pepper powder","白胡椒","白胡椒粉","lada putih","வெள்ளை மிளகு");
  registerSeasoning("pepper","胡椒","胡椒粉","lada","மிளகு");
  registerSeasoning("oil","cooking oil","vegetable oil","油","食用油","植物油","炒菜油","minyak","minyak masak","minyak sayuran","எண்ணெய்","சமையல் எண்ணெய்");
  registerSeasoning("olive oil","橄榄油","minyak zaitun","ஆலிவ் எண்ணெய்");
  registerSeasoning("sugar","white sugar","糖","白糖","砂糖","白砂糖","gula","gula putih","சர்க்கரை");
  registerSeasoning("soy sauce","酱油","醬油","kicap","சோயா சாஸ்");
  registerSeasoning("light soy sauce","生抽","kicap cair");
  registerSeasoning("dark soy sauce","老抽","kicap pekat");
  registerSeasoning("fish sauce","鱼露","sos ikan","மீன் சாஸ்");
  registerSeasoning("oyster sauce","蚝油","蠔油","sos tiram");
  registerSeasoning("chilli sauce","chili sauce","辣椒酱","sos cili","மிளகாய் சாஸ்");
  registerSeasoning("ketchup","tomato sauce","番茄酱","番茄醬","sos tomato","saus tomato","saus tomat","தக்காளி சாஸ்");
  registerSeasoning("vinegar","醋","白醋","cuka","வினிகர்");
  registerSeasoning("water","水","清水","air","air kosong","தண்ணீர்","நீர்");
  registerSeasoning("cinnamon","肉桂","桂皮","kayu manis","பட்டை");
  registerSeasoning("cinnamon powder","肉桂粉","serbuk kayu manis");
  registerSeasoning("vanilla extract","香草精","esen vanila");
  registerSeasoning("honey","蜂蜜","madu","தேன்");
  registerSeasoning("paprika","红椒粉","甜椒粉","serbuk paprika");
  registerSeasoning("cumin","孜然","jintan putih","சீரகம்");
  registerSeasoning("turmeric","姜黄","姜黄粉","kunyit","serbuk kunyit","மஞ்சள்");
  registerSeasoning("chilli powder","chili powder","辣椒粉","serbuk cili","மிளகாய் தூள்");
  registerSeasoning("mixed herbs","混合香草","herba campuran");
  registerSeasoning("butter","黄油","牛油","mentega","வெண்ணெய்");
  registerSeasoning("garlic","大蒜","蒜","bawang putih","பூண்டு");
  registerSeasoning("garlic powder","蒜粉","serbuk bawang putih","பூண்டு தூள்");
  registerSeasoning("thyme","百里香","timi");
 }
 private static void registerSeasoning(String canonical,String... aliases){
  SEASONING_ALIASES.put(canonical,canonical);
  for(String alias:aliases) SEASONING_ALIASES.put(alias,canonical);
 }
 private static String seasoningKey(String name){
  String key=java.text.Normalizer.normalize(name,java.text.Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ");
  return SEASONING_ALIASES.getOrDefault(key,key);
 }
 public static String canonicalSeasoning(String name){return isSeasoning(name)?seasoningKey(name):null;}
 private static boolean isSeasoning(String name){return SEASONING_ALIASES.containsValue(seasoningKey(name));}
 private static Rows<String> seasonings(){return new Unique<>(SEASONING_ALIASES.values());}
 public static String seasoningPrompt(){return String.join(", ",seasonings());}
 // Conservative word-boundary check for known pantry ingredients in cooking steps.
 private boolean hasSeasoningAmount(String canonical){for(String x:amounts.keySet())if(seasoningKey(x).equals(canonical))return true;return false;}
 private void completeStepSeasonings(FoodItem[] inventory, RecipePreferences.Pantry policy){
  Rows<String> names=SEASONING_ALIASES.keySet();
  names.addAll(amounts.keySet());
  names.sort(Comparator.comparingInt(String::length).reversed());
  for(String step:steps){
   String remaining=step.toLowerCase(Locale.ROOT);
   for(String name:names){
    String canonical=seasoningKey(name);
    if(canonical.equals("water"))continue;
    java.util.regex.Pattern pattern=java.util.regex.Pattern.compile("(?<![\\p{L}\\p{N}])"+java.util.regex.Pattern.quote(name)+"(?![\\p{L}\\p{N}])");
    if(!pattern.matcher(remaining).find())continue;
    remaining=pattern.matcher(remaining).replaceAll(" ");
    if(!isSeasoning(name)||hasSeasoningAmount(canonical))continue;
    for(FoodItem food:inventory)if(food!=null&&seasoningKey(food.getName()).equals(canonical))throw new IllegalArgumentException("List inventory stock units for: "+food.getName());
    if(policy==RecipePreferences.Pantry.STRICT)throw new IllegalArgumentException("Unlisted seasoning not allowed in inventory-only mode: "+canonical);
    String amount="as needed";
    amounts.put(canonical,amount);
    pantry.add(canonical+", "+amount);
   }
  }
 }
 // Resolve translated price labels only when they identify exactly one ITEM.
 private static boolean shoppingHasSeasoning(Unique<String> shopping,String key){for(String x:shopping)if(seasoningKey(x).equals(seasoningKey(key)))return true;return false;}
 private void reconcilePrices(Unique<String> shopping){
  Pairs<String,java.math.BigDecimal> resolved=new Pairs<>();
  for(String priceKey:prices.keySet()){
   String key=priceKey;
   if(isSeasoning(key) && !shoppingHasSeasoning(shopping,key))continue;
   if(!amounts.containsKey(key)){
    Rows<String> matches=new Rows<>();
    for(String name:displayNames.keySet())
     if(displayNames.get(name).trim().equalsIgnoreCase(key) && amounts.containsKey(name))matches.add(name);
    if(matches.isEmpty() && isSeasoning(key)){
     for(String item:amounts.keySet()) if(seasoningKey(item).equals(seasoningKey(key))) matches.add(item);
    }
    if(matches.size()!=1)throw new IllegalArgumentException("Unknown or ambiguous PRICE ingredient: "+key);
    key=matches.get(0);
   }
   if(!shopping.contains(key))continue; // inventory and assumed pantry prices are not shopping costs
   if(prices.get(priceKey).signum()<=0)throw new IllegalArgumentException("Positive estimated PRICE required for: "+key);
   if(resolved.putIfAbsent(key,prices.get(priceKey))!=null)throw new IllegalArgumentException("Duplicate PRICE for: "+key);
  }
  Unique<String> missing=new Unique<>(shopping);missing.removeAll(resolved.keySet());missing.sort(String::compareTo);
  if(!missing.isEmpty())throw new IllegalArgumentException("Missing PRICE for: "+missing);
  prices.clear();prices.putAll(resolved);
 }
 private static int parseNumber(String v,String field){java.util.regex.Matcher m=java.util.regex.Pattern.compile("^([0-9]+)(?:\\s+[^0-9]+)?$").matcher(v);if(!m.matches())throw new IllegalArgumentException("Invalid "+field+": "+v);return Integer.parseInt(m.group(1));}
 private static void addItems(Rows<String> target,String value){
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
  return parse(text,lots,inventory,policy,new Unique<>());
 }
 public static RecipePlan parse(String text, FoodItem[] lots, FoodItem[] inventory, RecipePreferences.Pantry policy, Unique<String> approvedPurchases){
  text=text.replace("```text", "").replace("```", "").replace("**", "");
  Unique<String> explicitlyPriced=new Unique<>();
  for(String raw:text.split("\\R")){String line=raw.trim().replaceFirst("^(?:[-*]\\s+|[0-9]+[.)]\\s+)", "");if(line.toUpperCase(Locale.ROOT).startsWith("PRICE:")){String[] fields=line.substring(6).split(",",2);if(fields.length==2)explicitlyPriced.add(seasoningKey(fields[0]));}}
  RecipePlan p=new RecipePlan(); Unique<Integer> seen=new Unique<>(); boolean end=false;
  for(String raw:text.split("\\R")){String line=raw.trim().replaceFirst("^(?:[-*]\\s+|[0-9]+[.)]\\s+)", ""); if(line.isEmpty())continue; if(end)break; int colon=line.indexOf(':'); if(line.equalsIgnoreCase("END") || line.equalsIgnoreCase("END:")){end=true;continue;} if(colon<0)continue; String k=line.substring(0,colon).trim().toUpperCase(Locale.ROOT),v=line.substring(colon+1).trim(); if(v.isEmpty() && !k.equals("ITEM") && !k.equals("PRICE"))continue;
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
    else {
     // Only repair non-stock quantities for recognized seasonings. Never bypass excluded inventory.
     if(isSeasoning(key)){
      for(FoodItem f:inventory)if(f!=null && seasoningKey(f.getName()).equals(seasoningKey(key)))
       throw new IllegalArgumentException("Use exact inventory ingredient name: "+f.getName());
      if(qty>0 && policy!=RecipePreferences.Pantry.STRICT && !(approvedPurchases.contains(key)||approvedPurchases.contains(seasoningKey(key))))qty=0;
     }
     if(qty!=0)throw new IllegalArgumentException("Unlisted ingredient must have zero stock units: "+name);if(policy==RecipePreferences.Pantry.STRICT)throw new IllegalArgumentException("Unlisted food not allowed: "+name);if((approvedPurchases.contains(key)||approvedPurchases.contains(seasoningKey(key))) && (!isSeasoning(key) || explicitlyPriced.contains(seasoningKey(key)))){if(policy!=RecipePreferences.Pantry.EXTRA && policy!=RecipePreferences.Pantry.AI)throw new IllegalArgumentException("Approved purchase not allowed: "+name);p.extra.add(name+", "+amount);}else if(isSeasoning(key))p.pantry.add(name+", "+amount);else if((policy==RecipePreferences.Pantry.EXTRA||policy==RecipePreferences.Pantry.AI))p.extra.add(name+", "+amount);else throw new IllegalArgumentException("Extra grocery not allowed: "+name);}break;
    case "NAME": String[] alias=v.split(",",2); if(alias.length==2&&!alias[0].trim().isEmpty()&&!alias[1].trim().isEmpty())p.displayNames.putIfAbsent(alias[0].trim().toLowerCase(Locale.ROOT),alias[1].trim());break;
    case "PRICE": String[] price=v.replaceAll("(?i)RM\\s*", "").split(",",-1); if(price.length!=2||!price[1].trim().matches("[0-9]{1,5}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Invalid PRICE: "+v); if(p.prices.putIfAbsent(price[0].trim().toLowerCase(Locale.ROOT),new java.math.BigDecimal(price[1].trim()))!=null)throw new IllegalArgumentException("Duplicate PRICE");break;
    case "TITLE":p.title=v;break;case "DESCRIPTION":p.description=v;break;case "MINUTES":p.minutes=parseNumber(v,"MINUTES");break;case "SERVINGS":p.servings=parseNumber(v,"SERVINGS");break;case "DIFFICULTY":p.difficulty=v;break;case "TIP":p.tip=v;break;case "PANTRY":case "EXTRA":case "USE":case "SKIP":throw new IllegalArgumentException("Use ITEM fields only");case "STEP":p.steps.add(v);break;default:break;}
  } if(p.title==null||p.steps.isEmpty()||p.usage.isEmpty()||p.servings<1)throw new IllegalArgumentException("Recipe needs a title, servings, cooking steps and valid inventory ingredients"); if(p.description==null)p.description="";if(p.tip==null)p.tip="";if(p.difficulty==null)p.difficulty="Easy";p.completeStepSeasonings(inventory,policy);Unique<String> shopping=new Unique<>();for(String entry:p.extra)shopping.add(entry.split(",",2)[0].trim().toLowerCase(Locale.ROOT));for(String key:p.amounts.keySet()){
   boolean exact=false; for(FoodItem item:inventory) if(item!=null && item.getName().trim().equalsIgnoreCase(key)) exact=true;
   if(!exact && p.displayNames.containsKey(key)) for(FoodItem item:inventory)
    if(item!=null && item.getName().trim().equalsIgnoreCase(p.displayNames.get(key))) throw new IllegalArgumentException("Use exact inventory ingredient name: "+item.getName());
  }
  p.reconcilePrices(shopping);for(int j=0;j<lots.length;j++){int used=0;for(Usage u:p.usage)if(u.food==lots[j])used=u.used;if(used>0&&p.skipped.containsKey(j))throw new IllegalArgumentException("Ingredient both used and skipped: "+lots[j].getName());p.allIngredients.add(new Usage(lots[j],used));}p.displayNames.retainKeys(p.amounts.keySet());return p;
 }
}
