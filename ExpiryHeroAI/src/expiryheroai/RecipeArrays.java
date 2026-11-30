package expiryheroai;
import java.util.Arrays;
import java.util.Objects;
/** Recipe storage backed exclusively by plain arrays and integer counters. */
public final class RecipeArrays {
 private RecipeArrays() {}
 public static class Rows<T> implements Iterable<T> {
  private Object[] data=new Object[8]; private int count;
  public int size(){return count;} public boolean isEmpty(){return count==0;}
  @SuppressWarnings("unchecked") public T get(int i){if(i<0||i>=count)throw new IndexOutOfBoundsException();return (T)data[i];}
  public boolean add(T v){if(count==data.length)data=Arrays.copyOf(data,count*2);data[count++]=v;return true;}
  public boolean contains(T v){for(int i=0;i<count;i++)if(Objects.equals(data[i],v))return true;return false;}
  public void addAll(Rows<T> other){for(T v:other)add(v);}
  public void clear(){Arrays.fill(data,0,count,null);count=0;}
  public boolean remove(T v){for(int i=0;i<count;i++)if(Objects.equals(data[i],v)){System.arraycopy(data,i+1,data,i,count-i-1);data[--count]=null;return true;}return false;}
  public void retainAll(Rows<T> other){for(int i=count-1;i>=0;i--)if(!other.contains(get(i)))remove(get(i));}
  public void removeAll(Rows<T> other){for(T v:other)while(remove(v)){} }
  public boolean containsAll(Rows<T> other){for(T v:other)if(!contains(v))return false;return true;}
  public void sort(java.util.Comparator<T> c){for(int i=1;i<count;i++){T v=get(i);int j=i;while(j>0&&c.compare(get(j-1),v)>0){data[j]=data[j-1];j--;}data[j]=v;}}
  public java.util.Iterator<T> iterator(){return new java.util.Iterator<T>(){int i;public boolean hasNext(){return i<count;}public T next(){if(!hasNext())throw new java.util.NoSuchElementException();return get(i++);}};}
  public String toString(){return Arrays.toString(Arrays.copyOf(data,count));}
 }
 public static final class Unique<T> extends Rows<T>{public Unique(){} public Unique(Rows<T> source){addAll(source);} @Override public boolean add(T v){return !contains(v)&&super.add(v);}}
 public static final class Pairs<K,V>{
  private final Rows<K> keys=new Rows<>(); private final Rows<V> vals=new Rows<>();
  private int index(Object k){for(int i=0;i<keys.size();i++)if(Objects.equals(keys.get(i),k))return i;return -1;}
  public boolean containsKey(K k){return index(k)>=0;} public boolean containsValue(V v){return vals.contains(v);}
  public V get(Object k){int i=index(k);return i<0?null:vals.get(i);} public V getOrDefault(K k,V v){return containsKey(k)?get(k):v;}
  public V put(K k,V v){int i=index(k);if(i<0){keys.add(k);vals.add(v);return null;}V old=vals.get(i);vals.data[i]=v;return old;}
  public V putIfAbsent(K k,V v){return containsKey(k)?get(k):put(k,v);}
  public Rows<K> keySet(){Rows<K> copy=new Rows<>();copy.addAll(keys);return copy;}
  public Rows<V> values(){Rows<V> copy=new Rows<>();copy.addAll(vals);return copy;}
  public V remove(K k){int i=index(k);if(i<0)return null;V old=vals.get(i);System.arraycopy(keys.data,i+1,keys.data,i,keys.count-i-1);keys.data[--keys.count]=null;System.arraycopy(vals.data,i+1,vals.data,i,vals.count-i-1);vals.data[--vals.count]=null;return old;} public void clear(){keys.clear();vals.clear();} public void putAll(Pairs<K,V> p){for(K k:p.keySet())put(k,p.get(k));}
  public void retainKeys(Rows<K> keep){for(int i=keys.size()-1;i>=0;i--)if(!keep.contains(keys.get(i))){System.arraycopy(keys.data,i+1,keys.data,i,keys.count-i-1);keys.data[--keys.count]=null;System.arraycopy(vals.data,i+1,vals.data,i,vals.count-i-1);vals.data[--vals.count]=null;}}
 }
 @SafeVarargs public static <T> Unique<T> unique(T... values){Unique<T> result=new Unique<>();for(T v:values)result.add(v);return result;}
 public static <T> Rows<T> row(T value){Rows<T> r=new Rows<>();r.add(value);return r;}
}
