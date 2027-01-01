package vn.edu.hcmute.englishweb.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import vn.edu.hcmute.englishweb.dto.GradingResult;

/**
 * Service thuần logic, không trạng thái, xử lý chấm đáp án và mở gợi ý theo từng từ.
 * Tuân thủ CORE-01 / docs/domain-contract.md, không phụ thuộc Servlet hoặc database.
 */
public final class AnswerGradingService {

    /**
     * Tách transcript của một đoạn thành danh sách token hiển thị,
     * bỏ qua các token rỗng sau khi chuẩn hóa.
     */
    public List<String> tokenize(String transcript) {
        if (transcript == null || transcript.isBlank()) {
            return List.of();
        }
        String[] rawTokens = transcript.strip().split("\\s+");
        List<String> tokens = new ArrayList<>(rawTokens.length);
        for (String raw : rawTokens) {
            if (!normalizeToken(raw).isEmpty()) {
                tokens.add(raw);
            }
        }
        return List.copyOf(tokens);
    }

    /**
     * Chuẩn hóa một token để đối chiếu: bỏ dấu câu ở hai đầu và chuyển về chữ thường,
     * vẫn giữ nguyên dấu nháy đơn và dấu gạch nối bên trong từ.
     */
    public String normalizeToken(String token) {
        if (token == null) {
            return "";
        }
        return token.strip().replaceAll("^\\p{P}+|\\p{P}+$", "").toLowerCase(Locale.ROOT);
    }

    /**
     * Đếm tổng số từ đã chuẩn hóa trên toàn bộ các đoạn của bài nghe.
     */
    public int countTotalWords(List<String> segmentTranscripts) {
        if (segmentTranscripts == null) {
            return 0;
        }
        int total = 0;
        for (String transcript : segmentTranscripts) {
            total += tokenize(transcript).size();
        }
        return total;
    }

    /**
     * Tạo danh sách từ hiển thị/mặt nạ cho đoạn: từ đã mở giữ nguyên chữ gốc và dấu câu,
     * từ chưa mở thay bằng dấu sao (*) theo độ dài từ đã chuẩn hóa.
     */
    public List<String> buildMaskedWords(String segmentTranscript, int openedWordCount) {
        List<String> tokens = tokenize(segmentTranscript);
        if (openedWordCount < 0 || openedWordCount > tokens.size()) {
            throw new IllegalArgumentException("openedWordCount out of range: " + openedWordCount);
        }
        return maskTokens(tokens, openedWordCount);
    }

    /**
     * Chấm đáp án một từ tại vị trí {@code currentWordIndex} trong đoạn hiện tại.
     */
    public GradingResult gradeAnswer(
            String segmentTranscript,
            int currentWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount,
            String answerText) {
        List<String> tokens = tokenize(segmentTranscript);
        validateState(tokens, currentWordIndex, correctWordCount, revealedWordCount, totalWordCount);

        String trimmed = answerText == null ? "" : answerText.strip();
        if (trimmed.isEmpty() || trimmed.codePoints().anyMatch(Character::isWhitespace)) {
            return rejected(tokens, currentWordIndex, correctWordCount, revealedWordCount, totalWordCount,
                    "Mỗi lần chỉ nhập một từ.");
        }
        String normalizedAnswer = normalizeToken(trimmed);
        if (normalizedAnswer.isEmpty()) {
            return rejected(tokens, currentWordIndex, correctWordCount, revealedWordCount, totalWordCount,
                    "Mỗi lần chỉ nhập một từ.");
        }

        String expectedToken = tokens.get(currentWordIndex);
        if (!normalizedAnswer.equals(normalizeToken(expectedToken))) {
            return new GradingResult(
                    true,
                    false,
                    currentWordIndex,
                    correctWordCount,
                    revealedWordCount,
                    totalWordCount,
                    false,
                    buildMaskedWords(segmentTranscript, currentWordIndex),
                    null,
                    "Chưa đúng. Hãy nghe lại và thử lại.");
        }

        if (correctWordCount + revealedWordCount >= totalWordCount) {
            throw new IllegalStateException("Cannot exceed totalWordCount: " + totalWordCount);
        }
        int nextWordIndex = currentWordIndex + 1;
        int nextCorrect = correctWordCount + 1;
        boolean segmentCompleted = nextWordIndex == tokens.size();
        return new GradingResult(
                true,
                true,
                nextWordIndex,
                nextCorrect,
                revealedWordCount,
                totalWordCount,
                segmentCompleted,
                buildMaskedWords(segmentTranscript, nextWordIndex),
                expectedToken,
                "Đúng rồi.");
    }

    /**
     * Mở gợi ý từ hiện tại (chế độ WORD), không cộng vào {@code correctWordCount}.
     */
    public GradingResult applyWordHint(
            String segmentTranscript,
            int currentWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount) {
        List<String> tokens = tokenize(segmentTranscript);
        validateState(tokens, currentWordIndex, correctWordCount, revealedWordCount, totalWordCount);
        if (correctWordCount + revealedWordCount >= totalWordCount) {
            throw new IllegalStateException("Cannot exceed totalWordCount: " + totalWordCount);
        }

        String revealedWord = tokens.get(currentWordIndex);
        int nextWordIndex = currentWordIndex + 1;
        int nextRevealed = revealedWordCount + 1;
        boolean segmentCompleted = nextWordIndex == tokens.size();
        return new GradingResult(
                true,
                false,
                nextWordIndex,
                correctWordCount,
                nextRevealed,
                totalWordCount,
                segmentCompleted,
                buildMaskedWords(segmentTranscript, nextWordIndex),
                revealedWord,
                "Đã mở gợi ý từ hiện tại.");
    }

    /**
     * Mở toàn bộ các từ còn lại của đoạn hiện tại (chế độ SEGMENT), không làm thay đổi {@code correctWordCount}.
     */
    public GradingResult applySegmentHint(
            String segmentTranscript,
            int currentWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount) {
        List<String> tokens = tokenize(segmentTranscript);
        validateState(tokens, currentWordIndex, correctWordCount, revealedWordCount, totalWordCount);

        int remaining = tokens.size() - currentWordIndex;
        if (correctWordCount + revealedWordCount + remaining > totalWordCount) {
            throw new IllegalStateException("Cannot exceed totalWordCount: " + totalWordCount);
        }

        int nextWordIndex = tokens.size();
        int nextRevealed = revealedWordCount + remaining;
        return new GradingResult(
                true,
                false,
                nextWordIndex,
                correctWordCount,
                nextRevealed,
                totalWordCount,
                true,
                buildMaskedWords(segmentTranscript, nextWordIndex),
                String.join(" ", tokens),
                "Đã mở toàn bộ đoạn hiện tại.");
    }

    /**
     * Tính phần trăm điểm làm tròn 2 chữ số thập phân: (correctWordCount / totalWordCount) * 100.
     */
    public double calculateScorePercentage(int correctWordCount, int totalWordCount) {
        if (totalWordCount <= 0 || correctWordCount <= 0) {
            return 0.0;
        }
        int clamped = Math.min(correctWordCount, totalWordCount);
        return Math.round((clamped * 10000.0) / totalWordCount) / 100.0;
    }

    private GradingResult rejected(
            List<String> tokens,
            int currentWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount,
            String message) {
        return new GradingResult(
                false,
                false,
                currentWordIndex,
                correctWordCount,
                revealedWordCount,
                totalWordCount,
                false,
                maskTokens(tokens, currentWordIndex),
                null,
                message);
    }

    private List<String> maskTokens(List<String> tokens, int openedWordCount) {
        List<String> masked = new ArrayList<>(tokens.size());
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (i < openedWordCount) {
                masked.add(token);
            } else {
                String normalized = normalizeToken(token);
                int length = normalized.codePointCount(0, normalized.length());
                masked.add("*".repeat(length));
            }
        }
        return List.copyOf(masked);
    }

    private static void validateState(
            List<String> tokens,
            int currentWordIndex,
            int correctWordCount,
            int revealedWordCount,
            int totalWordCount) {
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Segment transcript must contain at least one word.");
        }
        if (currentWordIndex < 0 || currentWordIndex >= tokens.size()) {
            throw new IllegalArgumentException("currentWordIndex out of range: " + currentWordIndex);
        }
        if (correctWordCount < 0 || revealedWordCount < 0 || totalWordCount < tokens.size()) {
            throw new IllegalArgumentException("Invalid word counts.");
        }
        if (correctWordCount + revealedWordCount > totalWordCount) {
            throw new IllegalArgumentException("Answered and revealed words exceed totalWordCount.");
        }
    }
}
