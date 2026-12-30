package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    @Test
    void verifiesOnlyTheMatchingPassword() {
        String hash = PasswordHasher.hash("mật-khẩu-đúng");
        assertNotEquals("mật-khẩu-đúng", hash);
        assertTrue(PasswordHasher.verify("mật-khẩu-đúng", hash));
        assertFalse(PasswordHasher.verify("sai", hash));
    }

    @Test
    void disabledAndMalformedHashesNeverAuthenticate() {
        assertFalse(PasswordHasher.verify("anything", "DEMO_LOGIN_DISABLED"));
        assertFalse(PasswordHasher.verify("anything", "$2a$bad"));
        assertFalse(PasswordHasher.verify("anything", "$argon2id$bad"));
        assertFalse(PasswordHasher.verify("anything", null));
        assertFalse(PasswordHasher.verify("", PasswordHasher.hash("anything")));
    }

    @Test
    void acceptsRegistrationLengthWithoutTruncatingPassword() {
        String password = "a".repeat(127) + "b";
        String hash = PasswordHasher.hash(password);
        assertTrue(hash.startsWith("$argon2id$"));
        assertTrue(PasswordHasher.verify(password, hash));
        assertFalse(PasswordHasher.verify("a".repeat(127) + "c", hash));
    }
}
