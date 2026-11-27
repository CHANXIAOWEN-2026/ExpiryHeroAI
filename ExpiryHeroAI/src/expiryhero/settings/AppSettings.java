package expiryhero.settings;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
public final class AppSettings {
    private static final Path FILE=Paths.get("data","settings.properties");
    private String language="en";
    public String getLanguage(){return language;}
    public void load() throws IOException {
        if(!Files.exists(FILE)) return;
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(FILE)){p.load(in);}
        String v=p.getProperty("language","en");
        if(!v.matches("en|ms|zh|ta")) throw new IOException("Invalid language preference");
        language=v;
    }
    public void setLanguage(String v) throws IOException {
        if(!v.matches("en|ms|zh|ta")) throw new IllegalArgumentException("Invalid language");
        Files.createDirectories(FILE.getParent());
        Properties p=new Properties(); p.setProperty("language",v);
        Path tmp=Files.createTempFile(FILE.getParent(),"settings-",".tmp");
        try {try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"ExpiryHero AI preferences");}
            Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); language=v;
        } finally {Files.deleteIfExists(tmp);}
    }
}
