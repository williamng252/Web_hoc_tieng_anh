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
        assertFalse(PasswordHasher.verify("anything", null));
        assertFalse(PasswordHasher.verify("", PasswordHasher.hash("anything")));
    }
}
