package expiryhero.storage;

import expiryhero.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.Base64;

public class InventoryFileManager {
    private final Path file;
    public InventoryFileManager() { this(Paths.get("data", "inventory.txt")); }
    public InventoryFileManager(Path file) { this.file = file.toAbsolutePath(); }
    public Path getFile() { return file; }
    public boolean load(InventoryManager inventory) throws IOException {
        if (Files.notExists(file)) return false;
        
        InventoryManager checked = new InventoryManager();
        try (java.io.BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        String line;
        int i = 0;
        while ((line = reader.readLine()) != null) {
            i++;
            try {
                String[] fields = line.split("\\|", -1);
                if (fields.length != 3) throw new IllegalArgumentException();
                String name = new String(Base64.getDecoder().decode(fields[0]), StandardCharsets.UTF_8);
                int quantity = Integer.parseInt(fields[1]);
                LocalDate expiry = LocalDate.parse(fields[2]);
                if (name.trim().isEmpty() || quantity <= 0 || checked.searchFood(name, expiry) != null || !checked.addFood(new FoodItem(name, quantity, expiry))) throw new IllegalArgumentException();
            } catch (RuntimeException ex) { throw new IOException("Invalid inventory record at line " + i, ex); }
        }
        }
        if (inventory.getCount() != 0) throw new IOException("Inventory must be empty before loading.");
        for (int i = 0; i < checked.getCount(); i++) inventory.addFood(checked.getFoodAt(i));
        return true;
    }
    public void save(InventoryManager inventory) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "inventory-", ".tmp");
        try {
            try (java.io.BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (int i = 0; i < inventory.getCount(); i++) {
                    FoodItem f = inventory.getFoodAt(i);
                    writer.write(Base64.getEncoder().encodeToString(f.getName().getBytes(StandardCharsets.UTF_8)) + "|" + f.getQuantity() + "|" + f.getExpiryDate());
                    writer.newLine();
                }
            }
            try { Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temp); }
    }
}
