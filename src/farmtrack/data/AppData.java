package farmtrack.data;

import farmtrack.model.Account;
import farmtrack.model.Item;

import java.util.ArrayList;
import java.util.List;

/** Keeps all accounts and items in memory and saves them to files when they change. */
public class AppData {
    private final List<Account> accounts = FileStorage.loadAccounts();
    private final List<Item> items = FileStorage.loadItems();

    // ----- Accounts -----
    public List<Account> getAccounts() { return accounts; }

    public Account findAccount(String username) {
        if (username == null) return null;
        for (Account a : accounts) if (a.getUsername().equalsIgnoreCase(username.trim())) return a;
        return null;
    }

    public void addAccount(Account a) { accounts.add(a); saveAccounts(); }
    public void removeAccount(Account a) { accounts.remove(a); saveAccounts(); }
    public void replaceAccount(Account oldOne, Account newOne) {
        accounts.set(accounts.indexOf(oldOne), newOne);
        saveAccounts();
    }
    public void saveAccounts() { FileStorage.saveAccounts(accounts); }

    public int countByStatus(Account.Status s) {
        int n = 0;
        for (Account a : accounts) if (a.getStatus() == s) n++;
        return n;
    }

    // ----- Items -----
    public List<Item> getItems() { return items; }

    public void addItem(Item i) { items.add(i); saveItems(); }
    public void removeItem(Item i) { items.remove(i); saveItems(); }
    public void saveItems() { FileStorage.saveItems(items); }

    public String nextItemId() {
        int max = 0;
        for (Item i : items) {
            try { max = Math.max(max, Integer.parseInt(i.getId().substring(4))); } catch (Exception ignored) {}
        }
        return String.format("ITM-%04d", max + 1);
    }

    public List<Item> lowStockItems() {
        List<Item> list = new ArrayList<>();
        for (Item i : items) if (!i.getStatus().equals("In stock")) list.add(i);
        return list;
    }

    // ----- Log -----
    public void log(Account who, String action) { FileStorage.appendLog(who.getUsername(), action); }
}
