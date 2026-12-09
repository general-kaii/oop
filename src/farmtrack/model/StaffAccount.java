package farmtrack.model;

/** INHERITANCE: StaffAccount extends Account. Staff can add and edit items, but cannot manage users or delete. */
public class StaffAccount extends Account {

    public StaffAccount(String username, String passwordHash, String fullName, Status status, String createdDate) {
        super(username, passwordHash, fullName, status, createdDate);
    }

    @Override public String getRole() { return "STAFF"; }
    @Override public boolean canManageUsers() { return false; }
    @Override public boolean canDeleteItems() { return false; }
}
