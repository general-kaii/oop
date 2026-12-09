package farmtrack.factory;

import farmtrack.model.Account;
import farmtrack.model.AdminAccount;
import farmtrack.model.StaffAccount;

/** Creates the correct Account child class from a role name. */
public final class AccountFactory {
    private AccountFactory() {}

    public static Account create(String role, String username, String hash, String fullName,
                                 Account.Status status, String createdDate) {
        if ("ADMIN".equalsIgnoreCase(role)) return new AdminAccount(username, hash, fullName, status, createdDate);
        return new StaffAccount(username, hash, fullName, status, createdDate);
    }
}
