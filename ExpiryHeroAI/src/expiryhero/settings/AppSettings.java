package expiryhero.settings;
import java.io.*;
import java.nio.file.*;
import expiryheroai.RecipeArrays.Pairs;
import static java.nio.charset.StandardCharsets.ISO_8859_1;
public final class AppSettings {
    private static final Path FILE=Paths.get("data","settings.properties");
    private String language="en";
    public String getLanguage(){return language;}
    public void load() throws IOException {
        Pairs<String,String> p=read();
        String v=p.getOrDefault("language","en");
        if(!v.matches("en|ms|zh|ta")) throw new IOException("Invalid language preference");
        int days=3;
        try {int n=Integer.parseInt(p.getOrDefault("expiryAlertDays","3")); if(ExpiryPreferences.isSupported(n)) days=n;}
        catch(NumberFormatException ignored) { }
        language=v; ExpiryPreferences.setAlertDays(days);
    }
    public void setLanguage(String v) throws IOException {
        if(!v.matches("en|ms|zh|ta")) throw new IllegalArgumentException("Invalid language");
        Pairs<String,String> p=read(); p.put("language",v); p.put("expiryAlertDays",Integer.toString(ExpiryPreferences.getAlertDays()));
        save(p); language=v;
    }
    public void setExpiryAlertDays(int days) throws IOException {
        if(!ExpiryPreferences.isSupported(days)) throw new IllegalArgumentException("Unsupported alert period");
        Pairs<String,String> p=read(); p.put("language",language); p.put("expiryAlertDays",Integer.toString(days));
        save(p); ExpiryPreferences.setAlertDays(days);
    }
    private static Pairs<String,String> read() throws IOException {
        Pairs<String,String> p=new Pairs<>();
        if(Files.exists(FILE)) try(BufferedReader in=Files.newBufferedReader(FILE,ISO_8859_1)){
            String line; while((line=in.readLine())!=null){line=line.trim(); if(line.isEmpty()||line.startsWith("#")||line.startsWith("!"))continue; int i=line.indexOf('='); if(i>=0)p.put(line.substring(0,i).trim(),line.substring(i+1).trim());}
        } return p;
    }
    private static void save(Pairs<String,String> p) throws IOException {
        Files.createDirectories(FILE.getParent()); Path tmp=Files.createTempFile(FILE.getParent(),"settings-",".tmp");
        try {try(BufferedWriter out=Files.newBufferedWriter(tmp,ISO_8859_1)){out.write("#ExpiryHero AI preferences");out.newLine();for(String k:p.keySet()){out.write(k+"="+p.get(k));out.newLine();}}
            Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally {Files.deleteIfExists(tmp);}
    }
}
