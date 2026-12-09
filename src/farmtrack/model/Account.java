package farmtrack.model;

import farmtrack.util.Security;

import java.time.LocalDate;

/**
 * ABSTRACTION: Account is an abstract class. You cannot create a plain Account.
 * You must create an AdminAccount or a StaffAccount.
 *
 * ENCAPSULATION: all fields are private. They are used only through
 * getters and setters, and the setters check the data first.
 */
public abstract class Account implements Storable {

    public enum Status { ACTIVE, PENDING, DISABLED }

    private String username;
    private String passwordHash;
    private String fullName;
    private Status status;
    private final String createdDate;

    protected Account(String username, String passwordHash, String fullName, Status status, String createdDate) {
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
        setStatus(status);
        this.createdDate = (createdDate == null || createdDate.isBlank()) ? LocalDate.now().toString() : createdDate;
    }

    // ----- Abstract methods: each child class MUST give its own answer (POLYMORPHISM) -----
    public abstract String getRole();
    public abstract boolean canManageUsers();
    public abstract boolean canDeleteItems();

    // ----- Encapsulated getters / setters -----
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Status getStatus() { return status; }
    public String getCreatedDate() { return createdDate; }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username is required.");
        this.username = Security.clean(username);
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("Password is required.");
        this.passwordHash = passwordHash;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name is required.");
        this.fullName = Security.clean(fullName);
    }

    public void setStatus(Status status) {
        this.status = (status == null) ? Status.PENDING : status;
    }

    public void setPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        this.passwordHash = Security.hash(plainPassword);
    }

    public boolean checkPassword(String plainPassword) {
        return passwordHash.equals(Security.hash(plainPassword));
    }

    @Override
    public String toFileLine() {
        return String.join("|", getRole(), username, passwordHash, fullName, status.name(), createdDate);
    }
}
