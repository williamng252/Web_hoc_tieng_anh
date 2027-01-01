package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.dto.PracticeStart;

class PracticeServiceTest {
    private final AnswerGradingService grading = new AnswerGradingService();

    @Test
    void skipsPunctuationAndKeepsIdsAndTimestampsForPlayableSegments() {
        ListeningSegment first = segment(1, "One, two!");
        ListeningSegment second = segment(3, "Three.");
        PracticeStart state = PracticeService.initialState("attempt", "lesson", "abcDEF12345",
                List.of(segment(0, "..."), first, segment(2, "— !"), second), grading);

        assertEquals(List.of(
                new PracticeStart.Segment(first.getId(), 0, 1, 2),
                new PracticeStart.Segment(second.getId(), 1, 3, 4)), state.segments());
        assertEquals(List.of("***", "***"), state.maskedWords());
        assertEquals(3, state.totalWordCount());
    }

    @Test
    void rejectsLessonsWithoutAnyPlayableWords() {
        PracticeService.PracticeFailure failure = assertThrows(PracticeService.PracticeFailure.class,
                () -> PracticeService.initialState("attempt", "lesson", "abcDEF12345",
                        List.of(segment(0, "..."), segment(1, "— !")), grading));
        assertEquals(409, failure.status());
        assertEquals("NO_PRACTICE_WORDS", failure.code());
    }

    private static ListeningSegment segment(int position, String text) {
        ListeningSegment segment = new ListeningSegment();
        segment.setPosition(position);
        segment.setStartSeconds(position);
        segment.setEndSeconds(position + 1);
        segment.setTranscript(text);
        return segment;
    }
}
