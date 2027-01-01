package vn.edu.hcmute.englishweb.dto;

import java.util.List;

/** DTO bất biến chứa kết quả chấm một đáp án hoặc mở gợi ý trên một đoạn nghe. */
public final class GradingResult {
    private final boolean accepted;
    private final boolean correct;
    private final int nextWordIndex;
    private final int correctWordCount;
    private final int revealedWordCount;
    private final int totalWordCount;
    private final boolean segmentCompleted;
    private final List<String> maskedWords;
    private final String revealedText;
    private final String message;

    public GradingResult(
            boolean accepted,
            boolean correct,
            int nextWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount,
            boolean segmentCompleted,
            List<String> maskedWords,
            String revealedText,
            String message) {
        this.accepted = accepted;
        this.correct = correct;
        this.nextWordIndex = nextWordIndex;
        this.correctWordCount = correctWordCount;
        this.revealedWordCount = revealedWordCount;
        this.totalWordCount = totalWordCount;
        this.segmentCompleted = segmentCompleted;
        this.maskedWords = List.copyOf(maskedWords);
        this.revealedText = revealedText;
        this.message = message;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getNextWordIndex() {
        return nextWordIndex;
    }

    public int getCorrectWordCount() {
        return correctWordCount;
    }

    public int getRevealedWordCount() {
        return revealedWordCount;
    }

    public int getTotalWordCount() {
        return totalWordCount;
    }

    public boolean isSegmentCompleted() {
        return segmentCompleted;
    }

    public List<String> getMaskedWords() {
        return maskedWords;
    }

    public String getRevealedText() {
        return revealedText;
    }

    public String getMessage() {
        return message;
    }
}
