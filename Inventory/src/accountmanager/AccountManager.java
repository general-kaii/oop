package accountmanager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Scanner;

public class AccountManager {
    private static final String FOLDER_NAME = "data";
    private static final String ACCOUNT_FILE = "data/accounts.txt";

    public static void createAccountFile() {
        File folder = new File(FOLDER_NAME);
        if (!folder.exists()) {
            folder.mkdir();
        }

        File accountFile = new File(ACCOUNT_FILE);
        if (!accountFile.exists()) {
            try (FileWriter writer = new FileWriter(accountFile)) {
                String salt = randomSalt();
                writer.write("admin|" + salt + "|" + hashPassword("admin", salt) + "|ADMIN\n");
            } catch (IOException exception) {
                throw new RuntimeException("Could not create the account file.", exception);
            }
        }
    }

    public static boolean authenticate(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            return false;
        }

        try (Scanner scanner = new Scanner(new File(ACCOUNT_FILE), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\|");
                if (parts.length == 4 && parts[0].equalsIgnoreCase(username)) {
                    return parts[2].equals(hashPassword(password, parts[1]));
                }
            }
        } catch (Exception exception) {
            return false;
        }
        return false;
    }

    public static String getRole(String username) {
        try (Scanner scanner = new Scanner(new File(ACCOUNT_FILE), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\|");
                if (parts.length == 4 && parts[0].equalsIgnoreCase(username)) {
                    return parts[3];
                }
            }
        } catch (Exception exception) {
            return "USER";
        }
        return "USER";
    }

    public static String createUser(String username, String password, String confirmPassword) {
        username = username.trim();
        if (username.isEmpty() || password.isEmpty()) {
            return "Please fill in every field.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        if (username.length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (password.length() < 4) {
            return "Password must be at least 4 characters.";
        }
        if (username.contains("|")) {
            return "Username cannot contain '|'.";
        }

        try (Scanner scanner = new Scanner(new File(ACCOUNT_FILE), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().trim().split("\\|");
                if (parts.length > 0 && parts[0].equalsIgnoreCase(username)) {
                    return "That username is already taken.";
                }
            }
        } catch (Exception exception) {
            return "Could not read accounts.";
        }

        try (FileWriter writer = new FileWriter(ACCOUNT_FILE, true)) {
            String salt = randomSalt();
            writer.write(username + "|" + salt + "|" + hashPassword(password, salt) + "|USER\n");
            return null;
        } catch (IOException exception) {
            return "Could not create the account.";
        }
    }

    private static String randomSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : hash) {
                result.append(String.format("%02x", value));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new RuntimeException("Password hashing is unavailable.", exception);
        }
    }
}
