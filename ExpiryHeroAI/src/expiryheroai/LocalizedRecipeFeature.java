package expiryheroai;
import expiryhero.model.FoodItem;
/** Adds display-language instructions without changing recipe validation. */
public final class LocalizedRecipeFeature extends RecipeFeature {
    private final String language;
    public LocalizedRecipeFeature(FoodItem[] inventory, Mode mode, RecipePreferences preferences, boolean useAll, String language) {
        super(inventory, mode, preferences, useAll);
        this.language = language;
    }
    @Override protected String ingredientLanguage() {
        if ("Simplified Chinese".equals(language)) return "zh";
        if ("Tamil".equals(language)) return "ta";
        return "en";
    }
    // Display-only translations: never change stock IDs, prices or amounts.
    private static final String[][] NAMES = {
        {"oil|cooking oil|vegetable oil|you|油|食用油|植物油|minyak masak|minyak|சமையல் எண்ணெய்", "Cooking oil", "Minyak masak", "食用油", "சமையல் எண்ணெய்"},
        {"salt|shi yong yan|盐|食用盐|garam|உப்பு", "Salt", "Garam", "盐", "உப்பு"},
        {"black pepper|hei hu jiao|黑胡椒|黑胡椒粉|merica hitam|lada hitam|கருப்பு மிளகு", "Black pepper", "Lada hitam", "黑胡椒", "கருப்பு மிளகு"},
        {"white pepper", "White pepper", "Lada putih", "白胡椒", "வெள்ளை மிளகு"},
        {"pepper", "Pepper", "Lada", "胡椒", "மிளகு"},
        {"olive oil", "Olive oil", "Minyak zaitun", "橄榄油", "ஆலிவ் எண்ணெய்"},
        {"sugar", "Sugar", "Gula", "糖", "சர்க்கரை"},
        {"soy sauce|jiang you", "Soy sauce", "Kicap", "酱油", "சோயா சாஸ்"},
        {"light soy sauce", "Light soy sauce", "Kicap cair", "生抽", "லேசான சோயா சாஸ்"},
        {"dark soy sauce", "Dark soy sauce", "Kicap pekat", "老抽", "கருமையான சோயா சாஸ்"},
        {"fish sauce", "Fish sauce", "Sos ikan", "鱼露", "மீன் சாஸ்"},
        {"oyster sauce", "Oyster sauce", "Sos tiram", "蚝油", "சிப்பி சாஸ்"},
        {"chilli sauce", "Chilli sauce", "Sos cili", "辣椒酱", "மிளகாய் சாஸ்"},
        {"ketchup|tomato sauce|saus tomato", "Tomato sauce", "Sos tomato", "番茄酱", "தக்காளி சாஸ்"},
        {"vinegar", "Vinegar", "Cuka", "醋", "வினிகர்"},
        {"water", "Water", "Air", "水", "தண்ணீர்"},
        {"cinnamon", "Cinnamon", "Kayu manis", "肉桂", "பட்டை"},
        {"cinnamon powder", "Cinnamon powder", "Serbuk kayu manis", "肉桂粉", "பட்டை தூள்"},
        {"vanilla extract", "Vanilla extract", "Esen vanila", "香草精", "வெனிலா சாறு"},
        {"honey", "Honey", "Madu", "蜂蜜", "தேன்"},
        {"paprika", "Paprika", "Serbuk paprika", "甜椒粉", "பாப்ரிகா தூள்"},
        {"cumin", "Cumin", "Jintan putih", "孜然", "சீரகம்"},
        {"turmeric", "Turmeric", "Kunyit", "姜黄", "மஞ்சள்"},
        {"chilli powder", "Chilli powder", "Serbuk cili", "辣椒粉", "மிளகாய் தூள்"},
        {"mixed herbs", "Mixed herbs", "Herba campuran", "混合香草", "கலப்பு மூலிகைகள்"},
        {"butter", "Butter", "Mentega", "黄油", "வெண்ணெய்"},
        {"garlic", "Garlic", "Bawang putih", "大蒜", "பூண்டு"},
        {"garlic powder", "Garlic powder", "Serbuk bawang putih", "蒜粉", "பூண்டு தூள்"},
        {"thyme", "Thyme", "Timi", "百里香", "தைம்"},
        {"tomato|tomatoes|番茄|西红柿|xi hong shi|fan qie", "Tomato", "Tomato", "西红柿", "தக்காளி"},
        {"lettuce|sheng cai|生菜|daun salad|selada", "Lettuce", "Daun salad", "生菜", "கீரை"},
        {"rice vermicelli|mi fen|米粉|bihun", "Rice vermicelli", "Bihun", "米粉", "அரிசி சேமியா"},
        {"egg|eggs|ji dan|鸡蛋|telur", "Egg", "Telur", "鸡蛋", "முட்டை"},
        {"milk|niu nai|牛奶|susu", "Milk", "Susu", "牛奶", "பால்"},
        {"mushrooms|mushroom|cendawan|蘑菇", "Mushrooms", "Cendawan", "蘑菇", "காளான்"},
        {"cheese|keju|奶酪", "Cheese", "Keju", "奶酪", "பாலாடைக்கட்டி"},
        {"bacon", "Bacon", "Bakon", "培根", "பேக்கன்"},
        {"pasta", "Pasta", "Pasta", "意大利面", "பாஸ்தா"},
        {"noodles|noodle|面条|面|mi", "Noodles", "Mi", "面条", "நூடுல்ஸ்"},
        {"rice|米饭|米|nasi|beras", "Rice", "Nasi", "米饭", "அரிசி"},
        {"bread|roti|面包", "Bread", "Roti", "面包", "ரொட்டி"},
        {"chicken|ayam|鸡肉", "Chicken", "Ayam", "鸡肉", "கோழி இறைச்சி"},
        {"meat|daging|肉|இறைச்சி", "Meat", "Daging", "肉", "இறைச்சி"},
        {"curry seasoning|perisa curry|perisa kari", "Curry seasoning", "Perisa kari", "咖喱调味料", "கறி சுவையூட்டி"},
        {"beef|daging lembu|牛肉", "Beef", "Daging lembu", "牛肉", "மாட்டிறைச்சி"},
        {"pork|daging babi|猪肉", "Pork", "Daging babi", "猪肉", "பன்றி இறைச்சி"},
        {"fish|ikan|鱼", "Fish", "Ikan", "鱼", "மீன்"},
        {"carrot|carrots|lobak merah|胡萝卜", "Carrot", "Lobak merah", "胡萝卜", "கேரட்"},
        {"potato|potatoes|kentang|土豆|马铃薯", "Potato", "Kentang", "土豆", "உருளைக்கிழங்கு"},
        {"onion|onions|bawang besar|洋葱", "Onion", "Bawang besar", "洋葱", "வெங்காயம்"},
        {"ginger|halia|姜", "Ginger", "Halia", "姜", "இஞ்சி"},
        {"apple|apples|epal|苹果", "Apple", "Epal", "苹果", "ஆப்பிள்"},
        {"cabbage|kubis|卷心菜", "Cabbage", "Kubis", "卷心菜", "முட்டைக்கோஸ்"},
        {"cucumber|timun|黄瓜", "Cucumber", "Timun", "黄瓜", "வெள்ளரிக்காய்"},
        {"spinach|bayam|菠菜", "Spinach", "Bayam", "菠菜", "பசலைக்கீரை"},
        {"tofu|tauhu|豆腐", "Tofu", "Tauhu", "豆腐", "டோஃபு"},
        {"shrimp|prawn|prawns|udang|虾", "Prawns", "Udang", "虾", "இறால்"},
        {"lemon|柠檬", "Lemon", "Lemon", "柠檬", "எலுமிச்சை"},
        {"flour|tepung|面粉", "Flour", "Tepung", "面粉", "மாவு"}
    };
    private static String normalize(String value) {
        return java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFKC)
            .trim().toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ");
    }
    private String naturalName(String value) {
        String v = normalize(value);
        String canonical = RecipePlan.canonicalSeasoning(v);
        int col = "Simplified Chinese".equals(language) ? 3 : "Tamil".equals(language) ? 4
            : "Bahasa Melayu".equals(language) ? 2 : 1;
        for (String[] row : NAMES) {
            for (String alias : row[0].split("\\|")) {
                if (v.equals(normalize(alias)) || (canonical != null && canonical.equals(normalize(alias)))) return row[col];
            }
            for (int i=1; i<row.length; i++) if (v.equals(normalize(row[i]))) return row[col];
        }
        return null;
    }
    @Override public RecipePlan parsePlan(String response) {
        RecipePlan plan = super.parsePlan(response);
        for (String key : plan.amounts.keySet()) {
            String translated = naturalName(key);
            if (translated == null) translated = naturalName(plan.displayName(key));
            if (translated != null) plan.displayNames.put(key, translated);
        }
        for (RecipePlan.Usage usage : plan.allIngredients) {
            String key = usage.food.getName().trim().toLowerCase(java.util.Locale.ROOT);
            String translated = naturalName(key);
            if (translated != null) plan.displayNames.put(key, translated);
        }
        return plan;
    }
    @Override protected String buildPrompt() {
        String base = super.buildPrompt();
        if (base == null || base.trim().isEmpty()) return base;
        return base + "\nWrite TITLE, DESCRIPTION, STEP and TIP values and human-readable cooking amounts in " + language
            + ". Keep all field keys, END, separators, numeric stock quantities, prices and difficulty codes exactly as required above. Keep every ITEM ingredient name unchanged from inventory; for unlisted ingredients use English names for classification. Use ASCII commas only as field separators; do not add commas inside cooking amounts. Never translate the structured field keys. Follow the original stock, budget, food safety and preference constraints. Use a specific dish title only if its defining ingredients are listed. Before returning, check every ingredient mentioned in every STEP against the ITEM list (except permitted water). List every sauce, oil, spice and garnish as an ITEM if used and permitted; otherwise choose a simpler dish. Never refer to unspecified remaining ingredients or unspecified sauce. Give each STEP a short action title followed by precise ingredient names, cooking quantities, heat level, approximate duration and observable doneness where relevant. Keep quantities consistent with ITEM cooking amounts. Use localized measurement words in cooking amounts and steps; never translate the exact ITEM name. Do not invent package sizes. If a requested cuisine cannot be made within the stock and budget, explain the limitation and choose a feasible dish. Use only the selected language for all human-readable prose, including cuisine names, ingredient references in steps, and units. For each ITEM add a separate NAME: exact ITEM name,localized ingredient name line. NAME is display only; keep ITEM and PRICE names unchanged. Do not include English translations in parentheses unless English is selected. When no ingredients are selected, choose compatible eligible ingredients automatically, prioritizing expiry. If cuisine is Any cuisine, optionally favor a cooking style familiar to speakers of the selected language; explicit cuisine takes priority. Translate meanings, never pronunciations. Never use Mandarin Pinyin or other phonetic romanisation as a substitute for translation in any human-readable field. For English use natural English culinary terms: Lettuce, Rice vermicelli, Cooking oil, Soy sauce, not sheng cai, mi fen, you, jiang you. When English is selected, translate Malay names such as Daging to Meat, Perisa curry to Curry seasoning, and Bihun to Rice vermicelli. Latin script does not imply English. Preserve original English inventory names in NAME only if already English; otherwise translate their meaning into the selected language. Never mention lentils or any other defining ingredient in TITLE or DESCRIPTION unless actually listed in ITEM. For every seasoning and extra grocery, provide a NAME in the selected language even if ITEM uses English. For Bahasa Melayu use natural Malay culinary terms, e.g. daun salad, bihun, minyak masak, kicap. For Chinese use Chinese characters; for Tamil use Tamil script. Use these same natural ingredient names consistently in TITLE, DESCRIPTION, STEP, TIP and NAME. English output must not contain Malay or Indonesian ingredient labels such as minyak masak, garam, merica hitam, bawang putih, saus tomato or air. Use Cooking oil, Salt, Black pepper, Garlic, Tomato sauce and Water respectively. The shared English/Malay inventory pool does not change the output language. Keep ITEM and PRICE identifiers exact. Explicit requests for additional groceries must be considered within the selected budget and restrictions; explain if not feasible.";
    }
}
