package expiryheroai;
import java.util.Arrays;
import java.util.function.BinaryOperator;
import java.util.function.BiConsumer;
/** Sorted totals stored in parallel plain arrays with an integer counter. */
public final class WasteTotals<V extends Comparable<V>> {
 private String[] keys=new String[8]; private Object[] values=new Object[8]; private int count;
 private final boolean ignoreCase; private boolean frozen;
 WasteTotals(boolean ignoreCase){this.ignoreCase=ignoreCase;}
 private int compare(String a,String b){return ignoreCase?a.compareToIgnoreCase(b):a.compareTo(b);}
 @SuppressWarnings("unchecked") private V value(int i){return (V)values[i];}
 public V get(String key){for(int i=0;i<count;i++)if(compare(keys[i],key)==0)return value(i);return null;}
 void merge(String key,V v,BinaryOperator<V> combine){if(frozen)throw new IllegalStateException("Read-only totals");int i=0;while(i<count&&compare(keys[i],key)<0)i++;if(i<count&&compare(keys[i],key)==0){values[i]=combine.apply(value(i),v);return;}if(count==keys.length){keys=Arrays.copyOf(keys,count*2);values=Arrays.copyOf(values,count*2);}System.arraycopy(keys,i,keys,i+1,count-i);System.arraycopy(values,i,values,i+1,count-i);keys[i]=key;values[i]=v;count++;}
 WasteTotals<V> freeze(){frozen=true;return this;}
 public String largestKey(String fallback){if(count==0)return fallback;int best=0;for(int i=1;i<count;i++)if(value(i).compareTo(value(best))>0)best=i;return keys[best];}
 public void forEach(BiConsumer<String,V> action){for(int i=0;i<count;i++)action.accept(keys[i],value(i));}
 @Override public String toString(){StringBuilder b=new StringBuilder("{");for(int i=0;i<count;i++){if(i>0)b.append(", ");b.append(keys[i]).append('=').append(values[i]);}return b.append('}').toString();}
}
