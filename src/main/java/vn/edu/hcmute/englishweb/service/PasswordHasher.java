package vn.edu.hcmute.englishweb.service;

import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;

public final class PasswordHasher {
    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);
    private PasswordHasher() {
    }


    public static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty");
        }
        return Password.hash(password).addRandomSalt(16).with(ARGON2).getResult();
    }

    public static boolean verify(String rawPassword, String storedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            if (!storedHash.startsWith("$argon2id$")) {
                return false;
            }
            return Password.check(rawPassword, storedHash).with(Argon2Function.getInstanceFromHash(storedHash));
        } catch (IllegalArgumentException malformedHash) {
            // Disabled demo accounts and malformed hashes cannot authenticate.
            return false;
        }
    }
}
