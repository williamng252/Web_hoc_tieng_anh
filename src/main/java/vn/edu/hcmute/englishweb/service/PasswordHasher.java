package vn.edu.hcmute.englishweb.service;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt shared by registration and login. Never compare a raw password to a stored hash. */
public final class PasswordHasher {
    private PasswordHasher() {
    }

    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean verify(String rawPassword, String storedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (IllegalArgumentException malformedHash) {
            // DevelopmentData deliberately contains a disabled, non-BCrypt hash.
            return false;
        }
    }
}
