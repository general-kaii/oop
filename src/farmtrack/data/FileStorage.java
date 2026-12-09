package farmtrack.data;

import farmtrack.factory.AccountFactory;
import farmtrack.factory.ItemFactory;
import farmtrack.model.Account;
import farmtrack.model.AdminAccount;
import farmtrack.model.Crop;
import farmtrack.model.Equipment;
import farmtrack.model.Item;
import farmtrack.model.Livestock;
import farmtrack.model.Storable;
import farmtrack.model.Supply;
import farmtrack.util.Security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * FILE HANDLING: reads and writes everything in the "data" folder.
 *   data/accounts.txt   - all user accounts
 *   data/inventory.txt  - all farm items
 *   data/activity.log   - history of what users did
 */
public final class FileStorage {
    private FileStorage() {}

    private static final Path DIR = Paths.get("data");
    private static final Path ACCOUNTS = DIR.resolve("accounts.txt");
    private static final Path INVENTORY = DIR.resolve("inventory.txt");
    private static final Path LOG = DIR.resolve("activity.log");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static void ensureFolder() throws IOException {
        if (!Files.exists(DIR)) Files.createDirectories(DIR);
    }

    // ================= ACCOUNTS =================
    public static List<Account> loadAccounts() {
        List<Account> list = new ArrayList<>();
        try {
            ensureFolder();
            if (Files.exists(ACCOUNTS)) {
                for (String line : Files.readAllLines(ACCOUNTS, StandardCharsets.UTF_8)) {
                    if (line.isBlank()) continue;
                    String[] p = line.split("\\|", -1);
                    if (p.length < 6) continue;
                    list.add(AccountFactory.create(p[0], p[1], p[2], p[3], Account.Status.valueOf(p[4]), p[5]));
                }
            }
        } catch (Exception e) {
            System.err.println("Could not read accounts: " + e.getMessage());
        }
        if (list.isEmpty()) { // first run: create the default admin
            list.add(new AdminAccount("admin", Security.hash("admin123"), "System Administrator",
                    Account.Status.ACTIVE, LocalDate.now().toString()));
            saveAccounts(list);
        }
        return list;
    }

    public static void saveAccounts(List<Account> accounts) {
        saveStorable(ACCOUNTS, new ArrayList<>(accounts));
    }

    // ================= INVENTORY =================
    public static List<Item> loadItems() {
        List<Item> list = new ArrayList<>();
        try {
            ensureFolder();
            if (!Files.exists(INVENTORY)) { // first run: add a few sample items
                list = sampleItems();
                saveItems(list);
                return list;
            }
            for (String line : Files.readAllLines(INVENTORY, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 8) continue;
                try {
                    list.add(ItemFactory.create(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4],
                            Double.parseDouble(p[5]), p[6], p[7]));
                } catch (Exception badLine) {
                    System.err.println("Skipped bad line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read inventory: " + e.getMessage());
        }
        return list;
    }

    public static void saveItems(List<Item> items) {
        saveStorable(INVENTORY, new ArrayList<>(items));
    }

    private static List<Item> sampleItems() {
        String today = LocalDate.now().toString();
        List<Item> s = new ArrayList<>();
        s.add(new Crop("ITM-0001", "Rice (Dinorado)", 420, "kg", 52.0, today, today));
        s.add(new Crop("ITM-0002", "Sweet Corn", 35, "kg", 28.5, today, today));
        s.add(new Livestock("ITM-0003", "Native Chicken", 48, "heads", 380.0, today, "Healthy"));
        s.add(new Livestock("ITM-0004", "Pigs", 4, "heads", 7500.0, today, "Healthy"));
        s.add(new Equipment("ITM-0005", "Hand Tractor", 2, "units", 65000.0, today, "Good"));
        s.add(new Supply("ITM-0006", "Organic Fertilizer", 15, "sacks", 450.0, today, "2027-08-30"));
        return s;
    }

    // ================= ACTIVITY LOG =================
    public static void appendLog(String username, String action) {
        try {
            ensureFolder();
            String line = LocalDateTime.now().format(STAMP) + " | " + username + " | " + action + System.lineSeparator();
            Files.writeString(LOG, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Could not write log: " + e.getMessage());
        }
    }

    /** Returns the newest log lines first. */
    public static List<String> readLastLogs(int count) {
        List<String> result = new ArrayList<>();
        try {
            if (!Files.exists(LOG)) return result;
            List<String> all = Files.readAllLines(LOG, StandardCharsets.UTF_8);
            for (int i = all.size() - 1; i >= 0 && result.size() < count; i--) {
                if (!all.get(i).isBlank()) result.add(all.get(i));
            }
        } catch (IOException e) {
            System.err.println("Could not read log: " + e.getMessage());
        }
        return result;
    }

    // ================= SHARED WRITER =================
    private static void saveStorable(Path file, List<? extends Storable> things) {
        try {
            ensureFolder();
            List<String> lines = new ArrayList<>();
            for (Storable s : things) lines.add(s.toFileLine());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp"); // write safely, then replace
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save " + file + ": " + e.getMessage());
        }
    }
}
