package expiryheroai;
import java.nio.file.*;
import java.io.*;
import static java.nio.charset.StandardCharsets.UTF_8;
public final class APIConfig {
    private static final Path FILE=Paths.get("config.txt").toAbsolutePath();
    private APIConfig(){}
    public static synchronized String read(String name,String fallback) throws IOException {
        if(!Files.exists(FILE)) return fallback;
        try(BufferedReader in=Files.newBufferedReader(FILE,UTF_8)){String line;while((line=in.readLine())!=null){
            int i=line.indexOf('=');
            if(i>=0 && line.substring(0,i).trim().equalsIgnoreCase(name)){
                String v=line.substring(i+1).trim(); if(!v.isEmpty() || name.equals("API_KEY")) fallback=v;
            }
        }} return fallback;
    }
    public static synchronized void saveKey(String key) throws IOException {
        if(key.indexOf('\n')>=0 || key.indexOf('\r')>=0) throw new IOException("Invalid key");
        Path tmp=Files.createTempFile(FILE.getParent(),"config-",".tmp");
        try {try(BufferedWriter out=Files.newBufferedWriter(tmp,UTF_8)){
            if(Files.exists(FILE))try(BufferedReader in=Files.newBufferedReader(FILE,UTF_8)){String line;while((line=in.readLine())!=null){int i=line.indexOf('=');if(i>=0 && line.substring(0,i).trim().equalsIgnoreCase("API_KEY"))continue;out.write(line);out.newLine();}}
            if(!key.isEmpty()){out.write("API_KEY="+key);out.newLine();}
        }try{Files.move(tmp,FILE,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}
    }
}
