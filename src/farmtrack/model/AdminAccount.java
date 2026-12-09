package farmtrack.model;

/** INHERITANCE: AdminAccount extends Account. The admin can do everything. */
public class AdminAccount extends Account {

    public AdminAccount(String username, String passwordHash, String fullName, Status status, String createdDate) {
        super(username, passwordHash, fullName, status, createdDate);
    }

    @Override public String getRole() { return "ADMIN"; }
    @Override public boolean canManageUsers() { return true; }
    @Override public boolean canDeleteItems() { return true; }
}
