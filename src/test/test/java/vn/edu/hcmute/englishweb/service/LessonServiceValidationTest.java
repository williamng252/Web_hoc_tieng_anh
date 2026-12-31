package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class LessonServiceValidationTest {
    @Test
    void trimsAndValidatesLessonMetadata() {
        assertEquals("A Morning at the Coffee Shop", LessonService.normalizeTitle("  A Morning at the Coffee Shop  "));
        assertEquals("Đời sống", LessonService.normalizeTopic(" Đời sống "));
        assertEquals("B2", LessonService.normalizeLevel("b2"));
    }

    @Test
    void rejectsBlankControlOverlongAndUnsupportedMetadata() {
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeTitle("  "));
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeTitle("a".repeat(121)));
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeTitle("Tên\nkhác"));
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeTopic("  "));
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeTopic("a".repeat(81)));
        assertThrows(IllegalArgumentException.class, () -> LessonService.normalizeLevel("C3"));
    }
}
