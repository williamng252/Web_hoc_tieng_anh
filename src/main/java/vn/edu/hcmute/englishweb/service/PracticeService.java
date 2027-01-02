package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.AttemptAnswer;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.AttemptAnswerDB;
import vn.edu.hcmute.englishweb.data.AttemptDB;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.data.SegmentDB;
import vn.edu.hcmute.englishweb.dto.GradingResult;
import vn.edu.hcmute.englishweb.dto.PracticeHistoryItem;
import vn.edu.hcmute.englishweb.dto.PracticeProgress;
import vn.edu.hcmute.englishweb.dto.PracticeResult;
import vn.edu.hcmute.englishweb.dto.PracticeResume;
import vn.edu.hcmute.englishweb.dto.PracticeStart;
import vn.edu.hcmute.englishweb.dto.StudyTimeState;
import vn.edu.hcmute.englishweb.util.YouTubeUrlParser;

public final class PracticeService {
    private final Transactions transactions;
    private final LessonDB lessons = new LessonDB();
    private final SegmentDB segments = new SegmentDB();
    private final AttemptDB attempts = new AttemptDB();
    private final AttemptAnswerDB answers = new AttemptAnswerDB();
    private final AnswerGradingService grading = new AnswerGradingService();
    private final Clock clock;
    private static final ZoneId DISPLAY_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PracticeService(DBUtil database) {
        this(database, Clock.systemUTC());
    }

    PracticeService(DBUtil database, Clock clock) {
        transactions = new Transactions(database);
        this.clock = Objects.requireNonNull(clock);
    }

    public PracticeStart start(String sessionUserId, String lessonId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedLesson = parseId(lessonId, 400, "INVALID_LESSON_ID", "Mã bài nghe không hợp lệ.");
        return transactions.run(manager -> {
            User user = manager.find(User.class, userId);
            if (user == null) {
                throw new PracticeFailure(401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
            }
            // Coordinate with lesson edit/delete before taking the snapshot or inserting an attempt.
            Lesson lesson = lessons.findForUpdate(manager, requestedLesson).orElseThrow(
                    () -> new PracticeFailure(404, "LESSON_NOT_FOUND", "Không tìm thấy bài nghe."));
            String videoId;
            try {
                videoId = YouTubeUrlParser.parseVideoId(lesson.getYoutubeUrl());
            } catch (IllegalArgumentException invalid) {
                throw new PracticeFailure(409, "INVALID_LESSON_VIDEO", "Video của bài nghe không hợp lệ.");
            }

            ListeningAttempt attempt = new ListeningAttempt();
            attempt.setUser(user);
            attempt.setLesson(lesson);
            PracticeStart state = initialState(attempt.getId(), lesson.getId(), videoId,
                    segments.findByLessonId(manager, lesson.getId()), grading);
            attempt.setTotalWordCount(state.totalWordCount());
            attempts.insert(manager, attempt);
            return state;
        });
    }

    static PracticeStart initialState(String attemptId, String lessonId, String videoId,
                                      List<ListeningSegment> orderedSegments, AnswerGradingService grading) {
        List<PlayableSegment> playable = playableSegments(orderedSegments, grading);
        int total = playable.stream().mapToInt(segment -> segment.words().size()).sum();
        return new PracticeStart(attemptId, lessonId, videoId, segmentMetadata(playable),
                grading.buildMaskedWords(playable.get(0).source().getTranscript(), 0), total);
    }

    public enum Action { ANSWER, BATCH, WORD, SEGMENT }

    public PracticeProgress readSegment(String sessionUserId, String attemptId, String segmentId) {
        return withSegment(sessionUserId, attemptId, segmentId,
                (manager, attempt, playable, selected) ->
                        progress(manager, attempt, playable, selected, 200, null, null, ""));
    }

    /**
     * Khôi phục đúng lượt luyện của user: kiểm tra quyền sở hữu, nạp lại đoạn gần nhất,
     * mặt nạ từ, nguồn CORRECT/HINT và danh sách các đoạn đã hoàn thành.
     */
    public PracticeResume resume(String sessionUserId, String attemptId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        return transactions.run(manager -> {
            ListeningAttempt attempt = attempts.findOwnedWithLesson(manager, requestedAttempt, userId)
                    .orElseThrow(() -> new PracticeFailure(404, "ATTEMPT_NOT_FOUND", "Không tìm thấy lượt luyện."));
            Lesson lesson = attempt.getLesson();
            String videoId;
            try {
                videoId = YouTubeUrlParser.parseVideoId(lesson.getYoutubeUrl());
            } catch (IllegalArgumentException invalid) {
                throw new PracticeFailure(409, "INVALID_LESSON_VIDEO", "Video của bài nghe không hợp lệ.");
            }
            List<PlayableSegment> playable = playableSegments(
                    segments.findByLessonId(manager, lesson.getId()), grading);
            int selected = clampSegmentIndex(attempt.getCurrentSegmentIndex(), playable.size());
            PracticeProgress state = progress(manager, attempt, playable, selected, 200, null, null, "");
            return new PracticeResume(lesson.getId(), videoId, state);
        });
    }


    public enum StudyTimeAction { START, HEARTBEAT, PAUSE }

    /**
     * Ghi nhận trạng thái học bằng giờ server. Request chỉ mang START/HEARTBEAT/PAUSE,
     * không được gửi số giây hoặc timestamp để cộng vào kết quả.
     */
    public StudyTimeState updateStudyTime(String sessionUserId, String attemptId, StudyTimeAction action) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        if (action == null) {
            throw new PracticeFailure(400, "INVALID_TIME_ACTION", "Trạng thái đồng hồ học không hợp lệ.");
        }
        return transactions.run(manager -> {
            ListeningAttempt attempt = attempts.findOwnedForUpdate(manager, requestedAttempt, userId)
                    .orElseThrow(() -> new PracticeFailure(404, "ATTEMPT_NOT_FOUND", "Không tìm thấy lượt luyện."));
            if (attempt.isCompleted()) {
                return new StudyTimeState(attempt.getStudySeconds(), false);
            }

            Instant now = Instant.now(clock);
            if (action == StudyTimeAction.PAUSE) {
                closeStudyInterval(attempt, now);
                return new StudyTimeState(attempt.getStudySeconds(), false);
            }

            if (action == StudyTimeAction.HEARTBEAT && !attempt.isStudyActive()) {
                return new StudyTimeState(attempt.getStudySeconds(), false);
            }

            if (attempt.isStudyActive()) {
                Instant previousHeartbeat = attempt.getStudyLastHeartbeatAt();
                if (previousHeartbeat == null || now.isBefore(previousHeartbeat)) {
                    // Khôi phục mốc nếu dữ liệu cũ thiếu mốc hoặc đồng hồ hệ thống bị lùi.
                    attempt.setStudyLastHeartbeatAt(now);
                } else {
                    Duration elapsed = Duration.between(previousHeartbeat, now);
                    if (elapsed.toMillis() > StudyTimePolicy.MAX_HEARTBEAT_GAP_SECONDS * 1_000L) {
                        // Khoảng heartbeat đã timeout: không tính thời gian gián đoạn,
                        // bắt đầu một khoảng theo dõi mới từ thời điểm hiện tại.
                        attempt.setStudyLastHeartbeatAt(now);
                    } else {
                        long secondsToAdd = StudyTimePolicy.secondsToAdd(previousHeartbeat, now);
                        if (secondsToAdd > 0) {
                            attempt.setStudySeconds(attempt.getStudySeconds() + secondsToAdd);
                            // Chỉ tiến mốc theo số giây đã ghi nhận, không nhảy đến 'now'.
                            // Phần mili giây còn dư được giữ lại cho heartbeat kế tiếp.
                            attempt.setStudyLastHeartbeatAt(previousHeartbeat.plusSeconds(secondsToAdd));
                        }
                    }
                }
            } else {
                attempt.setStudyLastHeartbeatAt(now);
            }
            attempt.setStudyActive(true);
            return new StudyTimeState(attempt.getStudySeconds(), true);
        });
    }

    /** Chốt một lượt duy nhất sau khi tự xác minh từng từ đã lưu trong mọi đoạn. */
    public PracticeResult complete(String sessionUserId, String attemptId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        return transactions.run(manager -> {
            ListeningAttempt attempt = attempts.findOwnedWithLessonForUpdate(manager, requestedAttempt, userId)
                    .orElseThrow(() -> new PracticeFailure(404, "ATTEMPT_NOT_FOUND", "Không tìm thấy lượt luyện."));

            // Idempotent: một request hoàn thành lặp chỉ đọc lại kết quả đã chốt, không ghi lại thời gian/điểm.
            if (attempt.isCompleted()) {
                return toPracticeResult(attempt);
            }

            List<PlayableSegment> playable = playableSegments(
                    segments.findByLessonId(manager, attempt.getLesson().getId()), grading);
            CompletionCounts counts = verifyAllWordsProcessed(manager, attempt, playable);
            if (counts.total() != attempt.getTotalWordCount()) {
                throw new PracticeFailure(409, "ATTEMPT_TOTAL_MISMATCH",
                        "Tổng số từ của lượt luyện không còn khớp với dữ liệu đã lưu.");
            }

            Instant now = Instant.now(clock);
            closeStudyInterval(attempt, now);
            // Reconcile aggregate counters from persisted per-word sources, never from client input.
            attempt.setCorrectWordCount(counts.correct());
            attempt.setRevealedWordCount(counts.hinted());
            attempt.setCompletedAtInstant(now);
            attempt.setCompleted(true);
            return toPracticeResult(attempt);
        });
    }

    /** Kết quả chỉ được xem khi attempt đã hoàn thành và thuộc user trong session. */
    public PracticeResult result(String sessionUserId, String attemptId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        return transactions.run(manager -> {
            ListeningAttempt attempt = attempts.findOwnedWithLesson(manager, requestedAttempt, userId)
                    .orElseThrow(() -> new PracticeFailure(404, "ATTEMPT_NOT_FOUND", "Không tìm thấy lượt luyện."));
            if (!attempt.isCompleted()) {
                throw new PracticeFailure(409, "ATTEMPT_NOT_COMPLETED", "Lượt luyện này chưa hoàn thành.");
            }
            return toPracticeResult(attempt);
        });
    }

    /** Lịch sử chỉ chứa các attempt của user hiện tại; các lần học lại không bị gộp. */
    public List<PracticeHistoryItem> history(String sessionUserId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        return transactions.run(manager -> attempts.findHistoryByUser(manager, userId).stream()
                .map(this::toHistoryItem)
                .toList());
    }

    private CompletionCounts verifyAllWordsProcessed(EntityManager manager, ListeningAttempt attempt,
                                                       List<PlayableSegment> playable) {
        Map<String, AttemptAnswer> saved = new HashMap<>();
        for (AttemptAnswer answer : answers.findByAttempt(manager, UUID.fromString(attempt.getId()))) {
            String segmentId = answer.getSegment().getId();
            if (saved.put(segmentId, answer) != null) {
                throw new PracticeFailure(409, "DUPLICATE_SEGMENT_ANSWER", "Dữ liệu đáp án của lượt luyện không hợp lệ.");
            }
        }

        int correct = 0;
        int hinted = 0;
        int total = 0;
        for (PlayableSegment segment : playable) {
            List<String> words = segment.words();
            total += words.size();
            AttemptAnswer answer = saved.remove(segment.source().getId());
            if (answer == null || answer.getCurrentWordIndex() != words.size()) {
                throw incompleteAttempt();
            }
            Map<Integer, AttemptAnswer.OpenedWord> opened = answer.getOpenedWords();
            if (opened.size() != words.size()) {
                throw incompleteAttempt();
            }
            int hintedInSegment = 0;
            for (int index = 0; index < words.size(); index++) {
                AttemptAnswer.OpenedWord word = opened.get(index);
                if (word == null || !words.get(index).equals(word.getText()) || word.getSource() == null) {
                    throw new PracticeFailure(409, "INVALID_SAVED_ANSWER",
                            "Dữ liệu từng từ không khớp với phụ đề của lượt luyện.");
                }
                if (word.getSource() == AttemptAnswer.Source.CORRECT) {
                    correct++;
                } else if (word.getSource() == AttemptAnswer.Source.HINT) {
                    hinted++;
                    hintedInSegment++;
                }
            }
            if (answer.getRevealedWordCount() != hintedInSegment) {
                throw new PracticeFailure(409, "INVALID_SAVED_ANSWER",
                        "Bộ đếm gợi ý của đoạn không khớp với dữ liệu từng từ.");
            }
        }
        if (!saved.isEmpty() || total != correct + hinted) {
            throw new PracticeFailure(409, "INVALID_SAVED_ANSWER",
                    "Dữ liệu đáp án của lượt luyện không nhất quán.");
        }
        return new CompletionCounts(correct, hinted, total);
    }

    private static PracticeFailure incompleteAttempt() {
        return new PracticeFailure(409, "ATTEMPT_INCOMPLETE",
                "Bạn cần xử lý hết tất cả từ trong mọi đoạn trước khi hoàn thành lượt luyện.");
    }

    private static void closeStudyInterval(ListeningAttempt attempt, Instant now) {
        if (attempt.isStudyActive()) {
            attempt.setStudySeconds(attempt.getStudySeconds()
                    + StudyTimePolicy.secondsToAdd(attempt.getStudyLastHeartbeatAt(), now));
        }
        attempt.setStudyActive(false);
        attempt.setStudyLastHeartbeatAt(null);
    }

    private PracticeResult toPracticeResult(ListeningAttempt attempt) {
        String score = scoreLabel(attempt.getCorrectWordCount(), attempt.getTotalWordCount());
        return new PracticeResult(attempt.getId(), attempt.getLesson().getId(), attempt.getLesson().getTitle(),
                formatUtc(attempt.getStartedAt()), formatUtc(attempt.getCompletedAt()),
                attempt.getCorrectWordCount(), attempt.getRevealedWordCount(), attempt.getTotalWordCount(),
                score, attempt.getStudySeconds(), formatDuration(attempt.getStudySeconds()));
    }

    private PracticeHistoryItem toHistoryItem(ListeningAttempt attempt) {
        int processed = attempt.getCorrectWordCount() + attempt.getRevealedWordCount();
        return new PracticeHistoryItem(attempt.getId(), attempt.getLesson().getId(), attempt.getLesson().getTitle(),
                formatUtc(attempt.getStartedAt()), formatUtc(attempt.getCompletedAt()), attempt.isCompleted(),
                attempt.getCorrectWordCount(), attempt.getRevealedWordCount(), attempt.getTotalWordCount(),
                attempt.isCompleted() ? scoreLabel(attempt.getCorrectWordCount(), attempt.getTotalWordCount()) : null,
                attempt.getStudySeconds(), formatDuration(attempt.getStudySeconds()),
                processed + " / " + attempt.getTotalWordCount() + " từ");
    }

    private static String scoreLabel(int correct, int total) {
        if (total <= 0) {
            return "0.00";
        }
        return BigDecimal.valueOf(correct).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String formatUtc(LocalDateTime utc) {
        if (utc == null) {
            return "—";
        }
        return utc.toInstant(ZoneOffset.UTC).atZone(DISPLAY_ZONE).format(DATE_TIME_FORMAT);
    }

    private static String formatDuration(long seconds) {
        long safe = Math.max(0, seconds);
        long hours = safe / 3600;
        long minutes = (safe % 3600) / 60;
        long remaining = safe % 60;
        if (hours > 0) {
            return String.format("%d giờ %02d phút %02d giây", hours, minutes, remaining);
        }
        if (minutes > 0) {
            return String.format("%d phút %02d giây", minutes, remaining);
        }
        return remaining + " giây";
    }

    private record CompletionCounts(int correct, int hinted, int total) { }

    private static int clampSegmentIndex(int index, int size) {
        if (index < 0 || index >= size) {
            return 0;
        }
        return index;
    }

    public PracticeProgress submit(String sessionUserId, String attemptId, String segmentId,
                                   int wordIndex, Action action, String answerText) {
        int maxLength = action == Action.BATCH ? 8192 : 128;
        if (wordIndex < 0 || action == null
                || (answerText != null && answerText.codePointCount(0, answerText.length()) > maxLength)) {
            throw new PracticeFailure(400, "INVALID_INPUT", "Vị trí hoặc đáp án không hợp lệ.");
        }
        return withSegment(sessionUserId, attemptId, segmentId,
                (manager, attempt, playable, selected) ->
                        submitLocked(manager, attempt, playable, selected, wordIndex, action, answerText));
    }

    private PracticeProgress withSegment(String sessionUserId, String attemptId, String segmentId,
                                         SegmentOperation operation) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedAttempt = parseId(attemptId, 400, "INVALID_ATTEMPT_ID", "Mã lượt luyện không hợp lệ.");
        String requestedSegment = parseId(segmentId, 400, "INVALID_SEGMENT_ID", "Mã đoạn nghe không hợp lệ.").toString();
        return transactions.run(manager -> {
            // A single row lock protects the aggregate counters across all segments and tabs.
            ListeningAttempt attempt = attempts.findOwnedForUpdate(manager, requestedAttempt, userId)
                    .orElseThrow(() -> new PracticeFailure(404, "ATTEMPT_NOT_FOUND", "Không tìm thấy lượt luyện."));
            List<PlayableSegment> playable = playableSegments(
                    segments.findByLessonId(manager, attempt.getLesson().getId()), grading);
            for (int index = 0; index < playable.size(); index++) {
                if (playable.get(index).source().getId().equals(requestedSegment)) {
                    return operation.apply(manager, attempt, playable, index);
                }
            }
            throw new PracticeFailure(400, "INVALID_SEGMENT", "Đoạn này không thuộc lượt luyện.");
        });
    }

    @FunctionalInterface
    private interface SegmentOperation {
        PracticeProgress apply(EntityManager manager, ListeningAttempt attempt,
                               List<PlayableSegment> playable, int selected);
    }

    private PracticeProgress submitLocked(EntityManager manager, ListeningAttempt attempt,
                                          List<PlayableSegment> playable, int selected,
                                          int wordIndex, Action action, String answerText) {
        PlayableSegment current = playable.get(selected);
        AttemptAnswer answer = answers.find(manager, UUID.fromString(attempt.getId()),
                UUID.fromString(current.source().getId()));
        int cursor = answer == null ? 0 : answer.getCurrentWordIndex();
        if (cursor != wordIndex || attempt.isCompleted() || cursor == current.words().size()) {
            return progress(manager, attempt, playable, selected, 409, "STALE_POSITION", null,
                    "Tiến độ đã thay đổi. Màn luyện đã được cập nhật.");
        }

        int correct = attempt.getCorrectWordCount();
        int revealed = attempt.getRevealedWordCount();
        int total = attempt.getTotalWordCount();
        int end;
        Boolean isCorrect;
        String message;
        if (action == Action.BATCH) {
            String typed = answerText == null ? "" : answerText.strip();
            if (typed.isEmpty()) {
                return progress(manager, attempt, playable, selected, 400, "INVALID_INPUT", null, "Chưa có từ để kiểm tra.");
            }
            String[] words = typed.split("(?U)\\s+");
            end = cursor;
            for (String word : words) {
                if (end == current.words().size() ||
                        !grading.normalizeToken(word).equals(grading.normalizeToken(current.words().get(end)))) {
                    break;
                }
                end++;
            }
            isCorrect = end - cursor == words.length;
            correct += end - cursor;
            message = isCorrect ? "Đúng rồi." : "Kiểm tra lại từ đang đánh dấu.";
        } else {
            String transcript = current.source().getTranscript();
            GradingResult result = switch (action) {
                case ANSWER -> grading.gradeAnswer(transcript, cursor, correct, revealed, total, answerText);
                case WORD -> grading.applyWordHint(transcript, cursor, correct, revealed, total);
                case SEGMENT -> grading.applySegmentHint(transcript, cursor, correct, revealed, total);
                case BATCH -> throw new IllegalStateException("Batch already handled");
            };
            if (!result.isAccepted()) {
                return progress(manager, attempt, playable, selected, 400, "INVALID_INPUT", null, result.getMessage());
            }
            end = result.getNextWordIndex();
            isCorrect = action == Action.ANSWER ? result.isCorrect() : null;
            correct = result.getCorrectWordCount();
            revealed = result.getRevealedWordCount();
            message = result.getMessage();
        }
        if (end > cursor) {
            if (answer == null) {
                answer = attempt.addSegmentAnswer(current.source());
                answers.insert(manager, answer);
            }
            AttemptAnswer.Source source = action == Action.WORD || action == Action.SEGMENT
                    ? AttemptAnswer.Source.HINT : AttemptAnswer.Source.CORRECT;
            for (int index = cursor; index < end; index++) {
                answer.openWord(index, current.words().get(index), source);
            }
            attempt.setCorrectWordCount(correct);
            attempt.setRevealedWordCount(revealed);
            attempt.setCurrentSegmentIndex(selected);
            attempt.setCurrentWordIndex(end);
            if (end == current.words().size()) {
                message = "Đã hoàn thành đoạn.";
            }
        }
        return progress(manager, attempt, playable, selected, 200, null, isCorrect, message);
    }

    private PracticeProgress progress(EntityManager manager, ListeningAttempt attempt,
                                      List<PlayableSegment> playable, int selected,
                                      int status, String code, Boolean correct, String message) {
        PlayableSegment current = playable.get(selected);
        Map<String, AttemptAnswer> saved = answers.findByAttempt(manager, UUID.fromString(attempt.getId())).stream()
                .collect(Collectors.toMap(answer -> answer.getSegment().getId(), Function.identity()));
        AttemptAnswer currentAnswer = saved.get(current.source().getId());
        int wordIndex = currentAnswer == null ? 0 : currentAnswer.getCurrentWordIndex();
        List<String> masks = new ArrayList<>(grading.buildMaskedWords(current.source().getTranscript(), 0));
        List<String> wordStates = new ArrayList<>(java.util.Collections.nCopies(masks.size(), "HIDDEN"));
        if (currentAnswer != null) {
            currentAnswer.getOpenedWords().forEach((index, word) -> {
                masks.set(index, word.getText());
                wordStates.set(index, word.getSource().name());
            });
        }
        List<String> completedIds = new ArrayList<>();
        for (PlayableSegment segment : playable) {
            String id = segment.source().getId();
            AttemptAnswer answer = saved.get(id);
            if (answer != null && answer.getCurrentWordIndex() == segment.words().size()) {
                completedIds.add(id);
            }
        }
        return new PracticeProgress(attempt.getId(), segmentMetadata(playable), selected, wordIndex, masks,
                attempt.getCorrectWordCount(), attempt.getRevealedWordCount(), attempt.getTotalWordCount(),
                wordIndex == current.words().size(), attempt.isCompleted(), wordStates, completedIds,
                status, code, correct, message);
    }

    private static List<PlayableSegment> playableSegments(List<ListeningSegment> ordered,
                                                           AnswerGradingService grading) {
        List<PlayableSegment> playable = new ArrayList<>();
        for (ListeningSegment segment : ordered) {
            List<String> words = grading.tokenize(segment.getTranscript());
            if (!words.isEmpty()) {
                playable.add(new PlayableSegment(segment, words));
            }
        }
        if (playable.isEmpty()) {
            throw new PracticeFailure(409, "NO_PRACTICE_WORDS", "Bài nghe không có từ nào để luyện.");
        }
        return playable;
    }

    private static List<PracticeStart.Segment> segmentMetadata(List<PlayableSegment> playable) {
        List<PracticeStart.Segment> result = new ArrayList<>();
        for (PlayableSegment segment : playable) {
            ListeningSegment source = segment.source();
            result.add(new PracticeStart.Segment(source.getId(), result.size(),
                    source.getStartSeconds(), source.getEndSeconds()));
        }
        return result;
    }

    private record PlayableSegment(ListeningSegment source, List<String> words) { }

    private static UUID parseId(String value, int status, String code, String message) {
        try {
            UUID id = UUID.fromString(value == null ? "" : value);
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException invalid) {
            // Report an invalid request through the same error as noncanonical UUIDs.
        }
        throw new PracticeFailure(status, code, message);
    }

    public static final class PracticeFailure extends RuntimeException {
        private final int status;
        private final String code;

        PracticeFailure(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }

        public int status() { return status; }
        public String code() { return code; }
    }
}
