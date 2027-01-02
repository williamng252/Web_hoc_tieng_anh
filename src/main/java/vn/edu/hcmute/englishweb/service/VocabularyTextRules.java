package vn.edu.hcmute.englishweb.service;

import java.util.List;

/** Các kiểm tra văn bản thuần, tách khỏi JPA để có thể kiểm thử độc lập. */
public final class VocabularyTextRules {
    public static final int MAX_WORD_CODE_POINTS = 120;
    public static final int MAX_MEANING_CODE_POINTS = 1_000;

    private VocabularyTextRules() { }

    public static String validatePhraseInput(String raw) {
        String value = raw == null ? "" : raw.strip();
        int length = value.codePointCount(0, value.length());
        if (length == 0 || length > MAX_WORD_CODE_POINTS
                || value.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    "Từ/cụm từ phải có từ 1 đến 120 ký tự và không chứa ký tự điều khiển.");
        }
        return value;
    }

    public static String validateMeaning(String raw) {
        String value = raw == null ? "" : raw.strip();
        int length = value.codePointCount(0, value.length());
        if (length == 0 || length > MAX_MEANING_CODE_POINTS
                || value.codePoints().anyMatch(cp -> Character.isISOControl(cp)
                        && cp != '\n' && cp != '\r' && cp != '\t')) {
            throw new IllegalArgumentException("Nghĩa phải có từ 1 đến 1.000 ký tự hợp lệ.");
        }
        return value;
    }

    /** Chỉ nhận một dãy token liền nhau có trong câu nguồn đã được mở. */
    public static String resolvePhrase(String submittedPhrase, List<String> sourceTokens,
                                       AnswerGradingService grading) {
        List<String> requestedTokens = grading.tokenize(submittedPhrase);
        if (requestedTokens.isEmpty() || requestedTokens.size() > sourceTokens.size()) {
            throw new IllegalArgumentException("Từ hoặc cụm từ không hợp lệ.");
        }
        List<String> normalizedSource = sourceTokens.stream().map(grading::normalizeToken).toList();
        List<String> normalizedRequest = requestedTokens.stream().map(grading::normalizeToken).toList();
        for (int start = 0; start <= normalizedSource.size() - normalizedRequest.size(); start++) {
            boolean matches = true;
            for (int offset = 0; offset < normalizedRequest.size(); offset++) {
                if (!normalizedSource.get(start + offset).equals(normalizedRequest.get(offset))) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                return String.join(" ", sourceTokens.subList(start, start + requestedTokens.size()));
            }
        }
        throw new IllegalArgumentException(
                "Chỉ có thể lưu từ hoặc cụm từ liên tiếp xuất hiện trong câu đã luyện.");
    }
}
