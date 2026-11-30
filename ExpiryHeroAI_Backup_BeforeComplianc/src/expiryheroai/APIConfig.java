package expiryheroai;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;
public final class APIConfig {
    private static final Path FILE=Paths.get("config.txt").toAbsolutePath();
    private APIConfig(){}
    public static synchronized String read(String name,String fallback) throws IOException {
        if(!Files.exists(FILE)) return fallback;
        for(String line:Files.readAllLines(FILE,UTF_8)){
            int i=line.indexOf('=');
            if(i>=0 && line.substring(0,i).trim().equalsIgnoreCase(name)){
                String v=line.substring(i+1).trim();
                if(!v.isEmpty() || name.equals("API_KEY")) fallback=v;
            }
        }
        return fallback;
    }
    public static synchronized void saveKey(String key) throws IOException {
        if(key.indexOf('\n')>=0 || key.indexOf('\r')>=0) throw new IOException("Invalid key");
        List<String> lines=Files.exists(FILE)?Files.readAllLines(FILE,UTF_8):new ArrayList<>();
        lines.removeIf(line->{int i=line.indexOf('=');return i>=0 && line.substring(0,i).trim().equalsIgnoreCase("API_KEY");});
        if(!key.isEmpty()) lines.add("API_KEY="+key);
        Path tmp=Files.createTempFile(FILE.getParent(),"config-",".tmp");
        try {Files.write(tmp,lines,UTF_8);try{Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}
    }
}
