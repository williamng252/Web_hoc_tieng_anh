package vn.edu.hcmute.englishweb.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class SrtParserTest {
    private final SrtParser parser = new SrtParser();

    @Test
    void parsesOrderedSegmentsAndKeepsMillisecondTimestamps() throws IOException {
        List<ParsedSegment> segments = parser.parse(fixture("valid.srt"));

        assertEquals(3, segments.size());
        assertEquals(0, segments.get(0).getPosition());
        assertEquals(1, segments.get(1).getPosition());
        assertEquals(0L, segments.get(0).getStartMillis());
        assertEquals(3_000L, segments.get(0).getEndMillis());
        assertEquals(6.0, segments.get(2).getStartSeconds());
        assertEquals("Hello, my name is John.", segments.get(0).getTranscript());
    }

    @Test
    void acceptsBomCrLfMultilineAndOptionalSequenceNumbers() throws IOException {
        List<ParsedSegment> bom = parser.parse(fixture("with_bom.srt"));
        List<ParsedSegment> multiline = parser.parse(fixture("multiline.srt"));
        byte[] withoutNumbers = ("00:00:01,125 --> 00:00:02,500\r\n"
                + "First line\r\nSecond line\r\n\r\n").getBytes(StandardCharsets.UTF_8);

        assertEquals(2, bom.size());
        assertEquals("Good morning, everyone.", bom.get(0).getTranscript());
        assertEquals("Learning English is fun.\nI practice every day.", multiline.get(0).getTranscript());
        assertEquals("Listening helps me\nimprove my English skills.", multiline.get(1).getTranscript());

        List<ParsedSegment> unnumbered = parser.parse(withoutNumbers);
        assertEquals(1_125L, unnumbered.get(0).getStartMillis());
        assertEquals(2_500L, unnumbered.get(0).getEndMillis());
        assertEquals("First line\nSecond line", unnumbered.get(0).getTranscript());
    }

    @Test
    void rejectsEmptyMalformedAndReversedSubtitleEntries() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(fixture("empty.srt")));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(fixture("invalid_timestamp.srt")));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(fixture("reversed_timestamp.srt")));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(
                "1\n00:00:00,000 --> 00:00:01,000\n   \n".getBytes(StandardCharsets.UTF_8)));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new byte[] {(byte) 0xC3, 0x28}));
    }

    @Test
    void enforcesTheDocumentedFileAndSegmentBoundaries() throws IOException {
        assertEquals(2_000, parser.parse(fixture("max_segments.srt")).size());
        assertThrows(IllegalArgumentException.class, () -> parser.parse(fixture("over_max_segments.srt")));
        assertEquals(SrtParser.MAX_FILE_BYTES, fixture("max_size.srt").length);
        assertTrue(parser.parse(fixture("max_size.srt")).size() <= SrtParser.MAX_SEGMENTS);
        assertThrows(IllegalArgumentException.class, () -> parser.parse(fixture("over_max_size.srt")));
    }

    @Test
    void supportsTheDocumentedMaximumTimestampPrecision() {
        byte[] source = ("1\n99:59:59,999 --> 99:59:59,999\n" // Equal timestamps are invalid.
                + "Text\n").getBytes(StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> parser.parse(source));

        byte[] valid = ("1\n99:59:59,998 --> 99:59:59,999\nText\n")
                .getBytes(StandardCharsets.UTF_8);
        assertEquals(359_999_999L, parser.parse(valid).get(0).getEndMillis());
    }

    private static byte[] fixture(String name) throws IOException {
        try (InputStream input = SrtParserTest.class.getResourceAsStream("/srt/" + name)) {
            if (input == null) throw new IOException("Missing SRT fixture: " + name);
            return input.readAllBytes();
        }
    }
}
