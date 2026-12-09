package expiryhero.storage;
import java.io.*;
import java.nio.file.*;
import java.util.Enumeration;
import java.util.zip.*;
import expiryhero.model.InventoryManager;
public final class RecordBackup {
    private static final String[] NAMES={"inventory.txt","waste_history.txt"};
    private static final int LIMIT=16*1024*1024;
    private RecordBackup(){}
    public static void exportTo(Path target) throws IOException {
        StorageCoordinator.recover();
        Path data=Paths.get("data").toAbsolutePath().normalize();
        target=target.toAbsolutePath().normalize();
        if(target.startsWith(data)||Files.exists(target))throw new IOException("Choose a new ZIP outside the data folder.");
        Path tmp=Files.createTempFile(target.getParent(),"expiryhero-",".tmp");
        try {try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(tmp))){for(String n:NAMES){z.putNextEntry(new ZipEntry(n));Files.copy(data.resolve(n),z);z.closeEntry();}} Files.move(tmp,target);}
        finally{Files.deleteIfExists(tmp);}
    }
    public static void validateAndStage(Path source,Path stage) throws IOException,waste.DataFileException {
        boolean[] seen=new boolean[NAMES.length]; int count=0;
        try(ZipFile z=new ZipFile(source.toFile())){
            Enumeration<? extends ZipEntry> entries=z.entries();
            while(entries.hasMoreElements()){
                ZipEntry e=entries.nextElement();String n=e.getName();
                int index=-1; for(int i=0;i<NAMES.length;i++)if(NAMES[i].equals(n))index=i;
                if(index<0||seen[index]||e.isDirectory())throw new IOException("Unexpected ZIP entry");
                seen[index]=true;count++;
                CRC32 crc=new CRC32();int total=0;
                try(InputStream in=z.getInputStream(e);OutputStream out=Files.newOutputStream(stage.resolve(n))){byte[] b=new byte[8192];int k;while((k=in.read(b))!=-1){total+=k;if(total>LIMIT)throw new IOException("Backup entry too large");crc.update(b,0,k);out.write(b,0,k);}}
                if(crc.getValue()!=e.getCrc())throw new IOException("Corrupt backup");
            }
        }
        if(count!=NAMES.length)throw new IOException("Incomplete backup");
        new InventoryFileManager(stage.resolve(NAMES[0])).load(new InventoryManager());
        waste.FileManager.loadHistory(new waste.WasteTracker(),new waste.BatchDates(),stage.resolve(NAMES[1]));
    }
}
