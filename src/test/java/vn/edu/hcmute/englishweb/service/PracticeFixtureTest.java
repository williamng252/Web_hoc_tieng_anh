package vn.edu.hcmute.englishweb.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PracticeFixtureTest {
    @Test
    void wrongAnswerKeepsCursorAndHintsOnlyOpenCurrentSegmentWithoutPoints() {
        PracticeFixture fixture = new PracticeFixture();
        var initial = fixture.view();
        assertEquals(3, initial.segments().size());
        assertEquals(List.of("*", "****", "*******"), initial.maskedWords());
        var wrong = fixture.apply(initial.attemptId(), "demo-1", 0, "answer", "wrong");
        assertEquals(false, wrong.isCorrect());
        assertEquals(initial, wrong.view());
        assertEquals(409, fixture.apply(initial.attemptId(), "demo-1", 0, "next", "").status());
        assertEquals(400, fixture.apply(initial.attemptId(), "demo-1", 0, "answer", "I love").status());
        var right = fixture.apply(initial.attemptId(), "demo-1", 0, "answer", "i,").view();
        assertEquals(1, right.correctWordCount());
        var hint = fixture.apply(initial.attemptId(), "demo-1", 1, "WORD", "").view();
        assertEquals(List.of("I", "love", "*******"), hint.maskedWords());
        assertEquals(1, hint.revealedWordCount());
        assertEquals(409, fixture.apply(initial.attemptId(), "demo-1", 1, "WORD", "").status());
        var revealedSegment = fixture.apply(initial.attemptId(), "demo-1", 2, "SEGMENT", "").view();
        assertEquals(List.of("I", "love", "English."), revealedSegment.maskedWords());
        assertEquals(0, revealedSegment.currentSegmentIndex());
        assertTrue(revealedSegment.segmentCompleted());
        assertEquals(409, fixture.apply(initial.attemptId(), "demo-1", 3, "answer", "extra").status());
        var next = fixture.apply(initial.attemptId(), "demo-1", 3, "next", "");
        assertEquals(1, next.view().currentSegmentIndex());
        assertTrue(next.view().maskedWords().stream().allMatch(word -> word.matches("\\*+")));
        assertEquals(1, next.view().correctWordCount());
        assertEquals(2, next.view().revealedWordCount());
        fixture.apply(initial.attemptId(), "demo-2", 0, "WORD", "");
        fixture.apply(initial.attemptId(), "demo-2", 1, "WORD", "");
        var lastHint = fixture.apply(initial.attemptId(), "demo-2", 2, "WORD", "").view();
        assertTrue(lastHint.segmentCompleted());
        assertEquals(1, lastHint.currentSegmentIndex());
        assertEquals("again.", lastHint.maskedWords().get(2));
        fixture.apply(initial.attemptId(), "demo-2", 3, "next", "");
        var finished = fixture.apply(initial.attemptId(), "demo-3", 0, "SEGMENT", "").view();
        assertTrue(finished.completed());
        assertEquals(1, finished.correctWordCount());
        assertEquals(8, finished.revealedWordCount());
        var reset = fixture.apply(initial.attemptId(), "demo-3", 3, "reset", "").view();
        assertNotEquals(initial.attemptId(), reset.attemptId());
        assertEquals(0, reset.correctWordCount());
    }
}
