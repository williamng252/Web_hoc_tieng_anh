package vn.edu.hcmute.englishweb.service;

import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;

/** Dùng chung cho đăng ký và đăng nhập. */
public final class PasswordHasher {
    private static final Argon2Function ARGON2 =
            Argon2Function.getInstance(19456, 2, 1, 32, Argon2.ID);

    private PasswordHasher() { }

    public static String hash(String password) {
        return Password.hash(password).addRandomSalt(16).with(ARGON2).getResult();
    }

    public static boolean verify(String password, String passwordHash) {
        if (password == null || passwordHash == null || !passwordHash.startsWith("$argon2id$")) {
            return false;
        }
        return Password.check(password, passwordHash)
                .with(Argon2Function.getInstanceFromHash(passwordHash));
    }
}
