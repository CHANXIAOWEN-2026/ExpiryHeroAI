package expiryhero.settings;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
public final class AppSettings {
    private static final Path FILE=Paths.get("data","settings.properties");
    private String language="en";
    public String getLanguage(){return language;}
    public void load() throws IOException {
        Properties p=read();
        String v=p.getProperty("language","en");
        if(!v.matches("en|ms|zh|ta")) throw new IOException("Invalid language preference");
        int days=3;
        try { int n=Integer.parseInt(p.getProperty("expiryAlertDays","3")); if(ExpiryPreferences.isSupported(n)) days=n; }
        catch(NumberFormatException ignored) { /* Invalid saved period: use default. */ }
        language=v;
        ExpiryPreferences.setAlertDays(days);
    }
    public void setLanguage(String v) throws IOException {
        if(!v.matches("en|ms|zh|ta")) throw new IllegalArgumentException("Invalid language");
        Properties p=read(); p.setProperty("language",v);
        p.setProperty("expiryAlertDays",Integer.toString(ExpiryPreferences.getAlertDays()));
        save(p); language=v;
    }
    public void setExpiryAlertDays(int days) throws IOException {
        if(!ExpiryPreferences.isSupported(days)) throw new IllegalArgumentException("Unsupported alert period");
        Properties p=read(); p.setProperty("language",language);
        p.setProperty("expiryAlertDays",Integer.toString(days));
        save(p); ExpiryPreferences.setAlertDays(days);
    }
    private static Properties read() throws IOException {
        Properties p=new Properties();
        if(Files.exists(FILE)) try(InputStream in=Files.newInputStream(FILE)){p.load(in);}
        return p;
    }
    private static void save(Properties p) throws IOException {
        Files.createDirectories(FILE.getParent());
        Path tmp=Files.createTempFile(FILE.getParent(),"settings-",".tmp");
        try {try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"ExpiryHero AI preferences");}
            Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally {Files.deleteIfExists(tmp);}
    }
}
