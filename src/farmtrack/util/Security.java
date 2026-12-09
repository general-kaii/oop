package farmtrack.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Small helper for password hashing and cleaning text before saving to file. */
public final class Security {
    private Security() {}

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /** The "|" sign is our file separator, so we remove it from user text. */
    public static String clean(String text) {
        return text == null ? "" : text.replace("|", " ").replace("\n", " ").replace("\r", " ").trim();
    }
}
