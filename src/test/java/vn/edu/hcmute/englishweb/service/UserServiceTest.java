package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class UserServiceTest {
    @Test
    void acceptsVietnameseNamesAndTrimsSurroundingSpaces() {
        assertEquals("Nguyễn Minh Quân", UserService.normalizeFullName("  Nguyễn Minh Quân  "));
        assertEquals("O'Connor", UserService.normalizeFullName("O'Connor"));
    }

    @Test
    void rejectsMissingBlankOverlongAndControlCharacters() {
        for (String name : new String[] {null, "", "   ", "\u2003", "a".repeat(121),
                "Tên\nKhác", "\tTên", "Tên\u0000"}) {
            assertThrows(IllegalArgumentException.class, () -> UserService.normalizeFullName(name));
        }
        assertEquals(120, UserService.normalizeFullName("a".repeat(120)).length());
    }

    @Test
    void countsUnicodeCodePointsAndDoesNotMistakePunctuationForInvalidInput() {
        String name = "\uD83D\uDE00".repeat(120);
        assertEquals(name, UserService.normalizeFullName(name));
        // Escaping belongs to JSP, not to the stored name.
        assertEquals("<script>alert('name')</script>",
                UserService.normalizeFullName("<script>alert('name')</script>"));
    }
}
