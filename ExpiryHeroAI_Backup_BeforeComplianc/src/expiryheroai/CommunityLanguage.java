package expiryheroai;
final class CommunityLanguage {
 final String name; final int index;
 CommunityLanguage(String n){name=n;index="Bahasa Melayu".equals(n)?1:"Simplified Chinese".equals(n)?2:"Tamil".equals(n)?3:0;}
 String pick(String en,String ms,String zh,String ta){return new String[]{en,ms,zh,ta}[index];}
 String instruction(){return " Write all prose in "+name+". Preserve original food names, official names, contact details and dates. ";}
}
