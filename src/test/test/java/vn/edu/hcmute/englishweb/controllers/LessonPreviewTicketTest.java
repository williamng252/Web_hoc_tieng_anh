package vn.edu.hcmute.englishweb.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LessonPreviewTicketTest {
    @Test
    void ticketMatchesOnlyTheSameFieldsAndExactSrtBytes() {
        byte[] srt = "1\n00:00:00,000 --> 00:00:01,000\nHello\n".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String ticket = LessonServletSupport.fingerprint(
                "A lesson", "https://youtu.be/abcdefghijk", "Đời sống", "A2", srt);

        assertTrue(LessonServletSupport.matchesFingerprint(ticket,
                LessonServletSupport.fingerprint("A lesson", "https://youtu.be/abcdefghijk",
                        "Đời sống", "A2", srt)));
        assertFalse(LessonServletSupport.matchesFingerprint(ticket,
                LessonServletSupport.fingerprint("A changed lesson", "https://youtu.be/abcdefghijk",
                        "Đời sống", "A2", srt)));
        assertFalse(LessonServletSupport.matchesFingerprint(ticket,
                LessonServletSupport.fingerprint("A lesson", "https://youtu.be/abcdefghijk",
                        "Đời sống", "A2", "different SRT".getBytes(java.nio.charset.StandardCharsets.UTF_8))));
        assertFalse(LessonServletSupport.matchesFingerprint(null, ticket));
    }
}
