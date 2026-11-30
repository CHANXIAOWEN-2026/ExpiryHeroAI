package expiryheroai;
import expiryheroai.RecipeArrays.*;
import expiryhero.model.FoodItem;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public class RecipePreferenceTest {
 public static void main(String[] args) {
 FoodItem[] stock={new FoodItem("Pasta",3,LocalDate.now().plusDays(5)),new FoodItem("Egg",2,LocalDate.now().plusDays(2)),new FoodItem("Milk",1,LocalDate.now().minusDays(1))};
 RecipePreferences pref=new RecipePreferences(2,"Any meal","Any cuisine",RecipePreferences.Pantry.EXTRA,"",new BigDecimal("5"),RecipeArrays.unique("Egg","Pasta"));
 RecipeFeature f=new RecipeFeature(stock,RecipeFeature.Mode.ALL,pref,false);f.buildPrompt();
 String base="TITLE: Pasta\nDESCRIPTION: Meal\nMINUTES: 15\nSERVINGS: 2\nDIFFICULTY: Easy\nITEM: Pasta,1,100 g\nITEM: Egg,1,1 egg\nITEM: Cheese,0,50 g\nPRICE: Cheese,5.00\nSTEP: Cook thoroughly\nTIP: Serve\nEND";
 if(f.parsePlan(base).additionalCost().compareTo(new BigDecimal("5"))!=0)throw new AssertionError();
 reject(f,base.replace("5.00","5.01"));reject(f,base.replace("ITEM: Egg,1,1 egg\n",""));reject(f,base.replace("ITEM: Egg,1,1 egg","ITEM: Egg,3,3 eggs"));reject(f,base.replace("ITEM: Egg,1,1 egg","ITEM: Milk,1,1 carton"));
 RecipeFeature zero=new RecipeFeature(stock,RecipeFeature.Mode.ALL,new RecipePreferences(2,"Any","Any",RecipePreferences.Pantry.EXTRA,"",BigDecimal.ZERO,new Unique<>()),false);zero.buildPrompt();reject(zero,base.replace("5.00","0.00"));
 RecipePlan repaired=f.parsePlan(base.replace("STEP: Cook thoroughly","STEP: Add sugar and cook thoroughly"));
 if(!repaired.pantry.contains("sugar, as needed") || repaired.additionalCost().compareTo(new BigDecimal("5"))!=0)throw new AssertionError("Missing seasoning repair or incorrect cost");
 RecipeFeature strict=new RecipeFeature(stock,RecipeFeature.Mode.ALL,new RecipePreferences(2,"Any","Any",RecipePreferences.Pantry.STRICT,""),false);strict.buildPrompt();
 String strictBase=base.replace("ITEM: Cheese,0,50 g\nPRICE: Cheese,5.00\n","");
 reject(strict,strictBase.replace("STEP: Cook thoroughly","STEP: Add sugar and cook thoroughly"));
 FoodItem[] withExpiredSugar={stock[0],stock[1],new FoodItem("Sugar",1,LocalDate.now().minusDays(1))};
 RecipeFeature expired=new RecipeFeature(withExpiredSugar,RecipeFeature.Mode.ALL,pref,false);expired.buildPrompt();
 reject(expired,base.replace("STEP: Cook thoroughly","STEP: Add sugar and cook thoroughly"));
 if(f.parsePlan(base.replace("STEP: Cook thoroughly","ITEM: Sugar,0,1 tsp\nSTEP: Add sugar and cook thoroughly")).pantry.isEmpty())throw new AssertionError();
 System.out.println("Recipe preference tests passed");
 }
 static void reject(RecipeFeature f,String text){try{f.parsePlan(text);throw new AssertionError("Expected rejection");}catch(IllegalArgumentException expected){}}
}
