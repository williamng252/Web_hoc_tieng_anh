package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.AttemptAnswer;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.business.VocabularyCard;
import vn.edu.hcmute.englishweb.data.AttemptAnswerDB;
import vn.edu.hcmute.englishweb.data.AttemptDB;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.SegmentDB;
import vn.edu.hcmute.englishweb.data.VocabularyDB;
import vn.edu.hcmute.englishweb.dto.VocabularyCardView;
import vn.edu.hcmute.englishweb.dto.VocabularySourceView;

/** Nghiệp vụ VOC-01: thẻ từ cá nhân, kiểm tra chủ sở hữu và dữ liệu đầu vào. */
public final class VocabularyService {
    private final Transactions transactions;
    private final VocabularyDB vocabulary = new VocabularyDB();
    private final AttemptDB attempts = new AttemptDB();
    private final SegmentDB segments = new SegmentDB();
    private final AttemptAnswerDB answers = new AttemptAnswerDB();
    private final AnswerGradingService grading = new AnswerGradingService();

    public VocabularyService(DBUtil database) {
        transactions = new Transactions(Objects.requireNonNull(database));
    }

    /** Lấy danh sách chỉ thuộc tài khoản hiện tại. */
    public List<VocabularyCardView> listCards(String sessionUserId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        return transactions.run(manager -> {
            requireUser(manager, userId);
            return vocabulary.findByUser(manager, userId).stream()
                    .map(VocabularyService::toView)
                    .toList();
        });
    }

    /**
     * Tạo dữ liệu form từ một đoạn của lượt luyện thuộc user và chỉ khi mọi token
     * của đoạn đã được mở bằng CORRECT hoặc HINT trên server.
     */
    public VocabularySourceView getSaveSource(String sessionUserId, String attemptId, String segmentId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        UUID requestedSegment = parseId(segmentId, 400, "INVALID_SEGMENT_ID", "Mã đoạn nghe không hợp lệ.");
        return transactions.run(manager -> {
            ListeningAttempt attempt = attempts.findOwnedWithLesson(manager, requestedAttempt, userId)
                    .orElseThrow(() -> notFound("Không tìm thấy đoạn luyện nghe."));
            ListeningSegment segment = findSegment(manager, attempt, requestedSegment);
            List<String> tokens = requireFullyOpenedSegment(manager, attempt, segment);
            return new VocabularySourceView(attempt.getId(), segment.getId(), attempt.getLesson().getTitle(),
                    segment.getPosition() + 1, segment.getTranscript(), tokens);
        });
    }

    /** Lưu từ/cụm từ liên tiếp có trong một đoạn mà chính user đã mở hết. */
    public void createFromPractice(String sessionUserId, String attemptId, String segmentId,
                                   String submittedWord, String submittedMeaning) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        UUID requestedSegment = parseId(segmentId, 400, "INVALID_SEGMENT_ID", "Mã đoạn nghe không hợp lệ.");
        String meaning;
        String requestedPhrase;
        try {
            meaning = VocabularyTextRules.validateMeaning(submittedMeaning);
            requestedPhrase = VocabularyTextRules.validatePhraseInput(submittedWord);
        } catch (IllegalArgumentException invalid) {
            throw invalid(invalid.getMessage());
        }

        transactions.run(manager -> {
            requireUser(manager, userId);
            // Lock attempt first, using the same lock order as PRA-06 mutations.
            ListeningAttempt attempt = attempts.findOwnedWithLessonForUpdate(manager, requestedAttempt, userId)
                    .orElseThrow(() -> notFound("Không tìm thấy đoạn luyện nghe."));
            ListeningSegment segment = findSegment(manager, attempt, requestedSegment);
            List<String> tokens = requireFullyOpenedSegment(manager, attempt, segment);
            String sourcePhrase;
            try {
                sourcePhrase = VocabularyTextRules.resolvePhrase(requestedPhrase, tokens, grading);
            } catch (IllegalArgumentException invalid) {
                throw invalid(invalid.getMessage());
            }

            VocabularyCard card = new VocabularyCard();
            card.setUserId(userId.toString()); // Chủ sở hữu chỉ lấy từ session, không nhận từ form.
            card.setWord(sourcePhrase);
            card.setMeaning(meaning);
            card.setExampleSentence(segment.getTranscript());
            // Lịch ôn thuộc VOC-02 và chỉ được áp dụng sau khi nhóm duyệt RULE-01.
            card.setReviewLevel(0);
            card.setNextReviewDate(null);
            vocabulary.insert(manager, card);
            return null;
        });
    }

    /** Cập nhật duy nhất nghĩa của thẻ do đúng user sở hữu. */
    public void updateMeaning(String sessionUserId, String cardId, String submittedMeaning) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedCard = parseId(cardId, 400, "INVALID_CARD_ID", "Mã thẻ từ không hợp lệ.");
        String meaning;
        try {
            meaning = VocabularyTextRules.validateMeaning(submittedMeaning);
        } catch (IllegalArgumentException invalid) {
            throw invalid(invalid.getMessage());
        }
        transactions.run(manager -> {
            VocabularyCard card = vocabulary.findOwnedForUpdate(manager, requestedCard, userId)
                    .orElseThrow(() -> notFound("Không tìm thấy thẻ từ vựng."));
            card.setMeaning(meaning);
            return null;
        });
    }

    /** Xóa thẻ theo cặp cardId + userId trong cùng transaction. */
    public void deleteCard(String sessionUserId, String cardId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedCard = parseId(cardId, 400, "INVALID_CARD_ID", "Mã thẻ từ không hợp lệ.");
        transactions.run(manager -> {
            VocabularyCard card = vocabulary.findOwnedForUpdate(manager, requestedCard, userId)
                    .orElseThrow(() -> notFound("Không tìm thấy thẻ từ vựng."));
            vocabulary.delete(manager, card);
            return null;
        });
    }

    private void requireUser(EntityManager manager, UUID userId) {
        if (manager.find(User.class, userId) == null) {
            throw new VocabularyFailure(401, "LOGIN_REQUIRED", "Tài khoản không còn khả dụng. Vui lòng đăng nhập lại.");
        }
    }

    private ListeningSegment findSegment(EntityManager manager, ListeningAttempt attempt, UUID segmentId) {
        return segments.findByLessonId(manager, attempt.getLesson().getId()).stream()
                .filter(candidate -> segmentId.toString().equals(candidate.getId()))
                .findFirst()
                .orElseThrow(() -> notFound("Đoạn nghe không thuộc lượt luyện này."));
    }

    /** Trả token gốc chỉ khi server đã lưu đủ mọi vị trí trong đoạn. */
    private List<String> requireFullyOpenedSegment(EntityManager manager, ListeningAttempt attempt,
                                                   ListeningSegment segment) {
        List<String> tokens = grading.tokenize(segment.getTranscript());
        if (tokens.isEmpty()) {
            throw new VocabularyFailure(409, "SEGMENT_NOT_READY", "Đoạn nghe chưa có nội dung từ vựng để lưu.");
        }
        AttemptAnswer answer = answers.find(manager, UUID.fromString(attempt.getId()),
                UUID.fromString(segment.getId()));
        if (answer == null || answer.getCurrentWordIndex() != tokens.size()) {
            throw new VocabularyFailure(409, "SEGMENT_NOT_COMPLETED", "Hãy mở hết từ trong đoạn trước khi lưu từ vựng.");
        }
        Map<Integer, AttemptAnswer.OpenedWord> opened = answer.getOpenedWords();
        if (opened.size() != tokens.size()) {
            throw new VocabularyFailure(409, "SEGMENT_NOT_COMPLETED", "Dữ liệu mở từ chưa đầy đủ. Vui lòng luyện lại đoạn này.");
        }
        for (int index = 0; index < tokens.size(); index++) {
            AttemptAnswer.OpenedWord item = opened.get(index);
            if (item == null || item.getText() == null || !item.getText().equals(tokens.get(index))
                    || item.getSource() == null) {
                throw new VocabularyFailure(409, "SEGMENT_STATE_INVALID", "Không thể xác nhận nội dung đoạn đã luyện.");
            }
        }
        return List.copyOf(tokens);
    }

    private static VocabularyCardView toView(VocabularyCard card) {
        LocalDate nextReview = card.getNextReviewDate();
        return new VocabularyCardView(card.getId(), card.getWord(), card.getMeaning(),
                card.getExampleSentence(), card.getReviewLevel(), nextReview == null ? null : nextReview.toString());
    }

    private static UUID parseId(String raw, int status, String code, String message) {
        try {
            if (raw == null || raw.isBlank()) throw new IllegalArgumentException();
            return UUID.fromString(raw.strip());
        } catch (IllegalArgumentException invalid) {
            throw new VocabularyFailure(status, code, message);
        }
    }

    private static VocabularyFailure invalid(String message) {
        return new VocabularyFailure(400, "INVALID_VOCABULARY_INPUT", message);
    }

    private static VocabularyFailure notFound(String message) {
        return new VocabularyFailure(404, "VOCABULARY_NOT_FOUND", message);
    }

    public static final class VocabularyFailure extends RuntimeException {
        private final int status;
        private final String code;

        public VocabularyFailure(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }

        public int status() { return status; }
        public String code() { return code; }
    }
}
