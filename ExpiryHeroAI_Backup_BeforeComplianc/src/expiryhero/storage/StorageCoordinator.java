package expiryhero.storage;

import java.io.*;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.zip.*;

/** Single atomic recovery journal containing both text files. */
public final class StorageCoordinator {
    private static final Path DIR = Paths.get("data").toAbsolutePath();
    private static final Path JOURNAL = DIR.resolve("pending.zip");
    private static final String[] NAMES = {"inventory.txt", "waste_history.txt"};
    private StorageCoordinator() {}
    public static Path stage() throws IOException {
        Files.createDirectories(DIR);
        return Files.createTempDirectory(DIR, "stage-");
    }
    private static void force(Path p) throws IOException {
        try (FileChannel c = FileChannel.open(p, StandardOpenOption.WRITE)) { c.force(true); }
    }
    private static void atomic(Path from, Path to) throws IOException {
        Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }
    public static void recover() throws IOException {
        if (!Files.exists(JOURNAL)) return;
        byte[][] bytes = new byte[2][];
        try (ZipFile z = new ZipFile(JOURNAL.toFile())) {
            for (int i=0;i<2;i++) {
                ZipEntry e=z.getEntry(NAMES[i]);
                if(e==null) throw new IOException("Incomplete recovery journal");
                try(InputStream in=z.getInputStream(e); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
                    byte[] b=new byte[8192]; int n; while((n=in.read(b))!=-1) out.write(b,0,n);
                    bytes[i]=out.toByteArray(); CRC32 crc=new CRC32(); crc.update(bytes[i]);
                    if(crc.getValue()!=e.getCrc()) throw new IOException("Corrupt recovery journal");
                }
            }
        }
        for(int i=0;i<2;i++) {
            Path tmp=Files.createTempFile(DIR,"recover-",".tmp");
            try { Files.write(tmp,bytes[i]); force(tmp); atomic(tmp,DIR.resolve(NAMES[i])); }
            finally { Files.deleteIfExists(tmp); }
        }
        Files.delete(JOURNAL);
    }
    public static void commit(Path stage) throws IOException {
        recover();
        Path tmp=Files.createTempFile(DIR,"journal-",".tmp");
        try {
            // Preserve the previous consistent pair as a single backup.
            if(Files.exists(DIR.resolve(NAMES[0])) && Files.exists(DIR.resolve(NAMES[1]))) {
                writePair(tmp,DIR); force(tmp); atomic(tmp,DIR.resolve("backup.zip"));
            }
            writePair(tmp,stage); force(tmp); atomic(tmp,JOURNAL); recover();
        } finally { Files.deleteIfExists(tmp); }
    }
    public static Path protectedBackup() throws IOException {
        recover();
        Path target=Files.createTempFile(DIR,"before-language-reset-",".zip");
        try {writePair(target,DIR);force(target);return target;}
        catch(IOException ex){Files.deleteIfExists(target);throw ex;}
    }
    private static void writePair(Path target,Path source) throws IOException {
        try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(target))) {
            for(String name:NAMES) { z.putNextEntry(new ZipEntry(name)); Files.copy(source.resolve(name),z); z.closeEntry(); }
        }
    }
    public static void cleanup(Path stage) {
        if(stage==null)return;
        try { for(String n:NAMES) Files.deleteIfExists(stage.resolve(n)); Files.deleteIfExists(stage); } catch(IOException ignored) {}
    }
}
