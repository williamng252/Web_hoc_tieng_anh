package vn.edu.hcmute.englishweb.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class YouTubeUrlParserTest {
    @Test
    void readsWatchAndShortLinksWithoutMakingNetworkRequests() {
        assertEquals("abcdefghijk", YouTubeUrlParser.parseVideoId(
                "https://www.youtube.com/watch?v=abcdefghijk&t=12s"));
        assertEquals("abcdefghijk", YouTubeUrlParser.parseVideoId(
                "https://youtu.be/abcdefghijk?si=example"));
        assertEquals("abcdefghijk", YouTubeUrlParser.parseVideoId(
                "http://m.youtube.com/watch?v=abcdefghijk"));
        assertEquals("https://www.youtube.com/watch?v=abcdefghijk",
                YouTubeUrlParser.toCanonicalWatchUrl("https://youtu.be/abcdefghijk"));
    }

    @Test
    void rejectsUnsupportedHostsRoutesAndMalformedVideoIds() {
        String[] invalid = {
                null,
                "",
                "https://youtube.com.evil.test/watch?v=abcdefghijk",
                "https://notyoutube.com/watch?v=abcdefghijk",
                "https://www.youtube.com/watch?v=short",
                "https://www.youtube.com/watch?v=abcdefghijk&v=12345678901",
                "https://youtu.be/abcdefghijk/extra",
                "https://www.youtube.com/shorts/abcdefghijk",
                "javascript:alert(1)",
                "https://user@youtube.com/watch?v=abcdefghijk",
                "https://youtube.com:8443/watch?v=abcdefghijk"
        };
        for (String value : invalid) {
            assertThrows(IllegalArgumentException.class, () -> YouTubeUrlParser.parseVideoId(value),
                    "Expected invalid URL: " + value);
        }
    }
}
