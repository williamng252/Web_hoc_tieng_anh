package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ProfileViewTest {
    @Test
    void avatarKeepsTheEntireFirstUnicodeCodePoint() {
        assertEquals("\uD83D\uDE00", view("\uD83D\uDE00 Quân").getAvatarText());
        assertEquals("Đ", view("Đặng Quân").getAvatarText());
        assertEquals("?", view("").getAvatarText());
        assertEquals("?", view(null).getAvatarText());
    }

    private static ProfileView view(String name) {
        return new ProfileView(name, "test@example.test", "USER", 0);
    }
}
