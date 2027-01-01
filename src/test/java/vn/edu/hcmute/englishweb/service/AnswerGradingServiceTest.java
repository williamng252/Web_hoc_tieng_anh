package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import vn.edu.hcmute.englishweb.dto.GradingResult;

/** Bộ unit test cho AnswerGradingService theo các ca kiểm thử QA-01 và domain-contract.md. */
class AnswerGradingServiceTest {
    private final AnswerGradingService service = new AnswerGradingService();

    // Kiểm tra nhập đúng, nhập sai giữ nguyên vị trí và thử lại vẫn nhận điểm
    @Test
    void correctWrongAndRetryKeepCursorAndCountsAccurate() {
        String transcript = "I love English";

        GradingResult wrong = service.gradeAnswer(transcript, 1, 1, 0, 3, "like");
        assertTrue(wrong.isAccepted());
        assertFalse(wrong.isCorrect());
        assertEquals(1, wrong.getNextWordIndex());
        assertEquals(1, wrong.getCorrectWordCount());
        assertEquals(0, wrong.getRevealedWordCount());
        assertEquals(List.of("I", "****", "*******"), wrong.getMaskedWords());

        GradingResult retry = service.gradeAnswer(transcript, 1, 1, 0, 3, "love");
        assertTrue(retry.isAccepted());
        assertTrue(retry.isCorrect());
        assertEquals(2, retry.getNextWordIndex());
        assertEquals(2, retry.getCorrectWordCount());
        assertEquals(0, retry.getRevealedWordCount());
        assertFalse(retry.isSegmentCompleted());
        assertEquals(List.of("I", "love", "*******"), retry.getMaskedWords());
    }

    // Từ chối input rỗng, chỉ có khoảng trắng, chỉ có dấu câu hoặc nhiều từ cùng lúc
    @Test
    void rejectsEmptyWhitespacePunctuationOnlyAndMultiTokenInputs() {
        String transcript = "I love English";

        for (String badInput : List.of("", "   ", "!!!", "I love", "I\tlove")) {
            GradingResult result = service.gradeAnswer(transcript, 0, 0, 0, 3, badInput);
            assertFalse(result.isAccepted(), "Should reject: " + badInput);
            assertFalse(result.isCorrect());
            assertEquals(0, result.getNextWordIndex());
            assertEquals(0, result.getCorrectWordCount());
            assertEquals(0, result.getRevealedWordCount());
            assertEquals(List.of("*", "****", "*******"), result.getMaskedWords());
        }
    }

    // Bỏ qua hoa/thường, dấu câu hai đầu và khoảng trắng thừa nhưng giữ nguyên chữ gốc khi hiển thị
    @Test
    void normalizesCaseOuterPunctuationAndWhitespaceWhilePreservingDisplayText() {
        GradingResult first = service.gradeAnswer("Hello, WORLD!", 0, 0, 0, 2, "  hello!  ");
        assertTrue(first.isAccepted());
        assertTrue(first.isCorrect());
        assertEquals(1, first.getNextWordIndex());
        assertEquals(1, first.getCorrectWordCount());
        assertEquals(List.of("Hello,", "*****"), first.getMaskedWords());

        GradingResult second = service.gradeAnswer("Hello, WORLD!", 1, 1, 0, 2, "world");
        assertTrue(second.isCorrect());
        assertTrue(second.isSegmentCompleted());
        assertEquals(List.of("Hello,", "WORLD!"), second.getMaskedWords());
    }

    // Giữ nguyên dấu nháy đơn và dấu gạch nối bên trong từ
    @Test
    void preservesInternalApostrophesAndHyphens() {
        assertFalse(service.gradeAnswer("Don't stop", 0, 0, 0, 2, "dont").isCorrect());
        assertTrue(service.gradeAnswer("Don't stop", 0, 0, 0, 2, "don't").isCorrect());

        assertFalse(service.gradeAnswer("Well-known author", 0, 0, 0, 2, "wellknown").isCorrect());
        assertTrue(service.gradeAnswer("Well-known author", 0, 0, 0, 2, "well-known").isCorrect());
    }

    // Từ nhập sai thứ tự bị từ chối; từ lặp lại trong câu được chấm riêng theo từng vị trí
    @Test
    void handlesOutOfOrderAndRepeatedWordsByPosition() {
        assertFalse(service.gradeAnswer("I love English", 0, 0, 0, 3, "love").isCorrect());

        String repeated = "I really really like English";
        GradingResult r1 = service.gradeAnswer(repeated, 1, 1, 0, 5, "really");
        assertTrue(r1.isCorrect());
        assertEquals(2, r1.getNextWordIndex());
        assertEquals(2, r1.getCorrectWordCount());

        GradingResult r2 = service.gradeAnswer(repeated, 2, 2, 0, 5, "really");
        assertTrue(r2.isCorrect());
        assertEquals(3, r2.getNextWordIndex());
        assertEquals(3, r2.getCorrectWordCount());
    }

    // Gợi ý mở 1 từ (WORD) hoặc mở cả đoạn (SEGMENT) không làm tăng số từ tự nhập đúng
    @Test
    void wordAndSegmentHintsRevealWithoutIncreasingCorrectWordCount() {
        String transcript = "I love English";

        GradingResult wordHint = service.applyWordHint(transcript, 1, 1, 0, 3);
        assertTrue(wordHint.isAccepted());
        assertFalse(wordHint.isCorrect());
        assertEquals(2, wordHint.getNextWordIndex());
        assertEquals(1, wordHint.getCorrectWordCount());
        assertEquals(1, wordHint.getRevealedWordCount());
        assertEquals("love", wordHint.getRevealedText());
        assertFalse(wordHint.isSegmentCompleted());
        assertEquals(List.of("I", "love", "*******"), wordHint.getMaskedWords());

        GradingResult segmentHint = service.applySegmentHint(transcript, 1, 1, 0, 3);
        assertTrue(segmentHint.isAccepted());
        assertTrue(segmentHint.isSegmentCompleted());
        assertEquals(3, segmentHint.getNextWordIndex());
        assertEquals(1, segmentHint.getCorrectWordCount());
        assertEquals(2, segmentHint.getRevealedWordCount());
        assertEquals("I love English", segmentHint.getRevealedText());
        assertEquals(List.of("I", "love", "English"), segmentHint.getMaskedWords());
        assertEquals(33.33, service.calculateScorePercentage(
                segmentHint.getCorrectWordCount(), segmentHint.getTotalWordCount()));
    }

    // Tạo mặt nạ dấu sao theo từ đã chuẩn hóa và tính phần trăm điểm toàn bài
    @Test
    void buildsMasksFromNormalizedTokensAndCalculatesLessonScore() {
        assertEquals(List.of("*****", "*****"), service.buildMaskedWords("Hello,   !!!  WORLD!", 0));
        assertEquals(5, service.countTotalWords(List.of("I love English", "Keep practicing")));
        assertEquals(66.67, service.calculateScorePercentage(2, 3));
        assertEquals(40.0, service.calculateScorePercentage(2, 5));
        assertEquals(100.0, service.calculateScorePercentage(3, 3));
        assertEquals(0.0, service.calculateScorePercentage(0, 3));
    }

    // Đảm bảo tổng từ đúng + từ gợi ý không vượt tổng số từ và kết quả luôn nhất quán với cùng input
    @Test
    void preventsCorrectPlusRevealedFromExceedingTotalWordsAndIsDeterministic() {
        assertThrows(IllegalStateException.class,
                () -> service.gradeAnswer("I love English", 2, 2, 1, 3, "English"));
        assertThrows(IllegalStateException.class,
                () -> service.applySegmentHint("I love English", 0, 2, 0, 3));

        GradingResult first = service.gradeAnswer("I love English", 1, 1, 0, 3, "love");
        GradingResult second = service.gradeAnswer("I love English", 1, 1, 0, 3, "love");
        assertEquals(first.getNextWordIndex(), second.getNextWordIndex());
        assertEquals(first.getCorrectWordCount(), second.getCorrectWordCount());
        assertEquals(first.getMaskedWords(), second.getMaskedWords());
        assertEquals(first.isCorrect(), second.isCorrect());
    }
}
