package vn.edu.hcmute.englishweb.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.AttemptDB;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.data.SegmentDB;
import vn.edu.hcmute.englishweb.dto.PracticeStart;
import vn.edu.hcmute.englishweb.util.YouTubeUrlParser;

public final class PracticeService {
    private final Transactions transactions;
    private final LessonDB lessons = new LessonDB();
    private final SegmentDB segments = new SegmentDB();
    private final AttemptDB attempts = new AttemptDB();
    private final AnswerGradingService grading = new AnswerGradingService();

    public PracticeService(DBUtil database) {
        transactions = new Transactions(database);
    }

    public PracticeStart start(String sessionUserId, String lessonId) {
        UUID userId = parseId(sessionUserId, 401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        UUID requestedLesson = parseId(lessonId, 400, "INVALID_LESSON_ID", "Mã bài nghe không hợp lệ.");
        return transactions.run(manager -> {
            User user = manager.find(User.class, userId);
            if (user == null) {
                throw new StartFailure(401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
            }
            // Coordinate with lesson edit/delete before taking the snapshot or inserting an attempt.
            Lesson lesson = lessons.findForUpdate(manager, requestedLesson).orElseThrow(
                    () -> new StartFailure(404, "LESSON_NOT_FOUND", "Không tìm thấy bài nghe."));
            String videoId;
            try {
                videoId = YouTubeUrlParser.parseVideoId(lesson.getYoutubeUrl());
            } catch (IllegalArgumentException invalid) {
                throw new StartFailure(409, "INVALID_LESSON_VIDEO", "Video của bài nghe không hợp lệ.");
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
        List<PracticeStart.Segment> playable = new ArrayList<>();
        List<String> firstMask = List.of();
        int total = 0;
        for (ListeningSegment segment : orderedSegments) {
            String transcript = segment.getTranscript();
            int count = grading.tokenize(transcript).size();
            if (count == 0) {
                continue;
            }
            if (playable.isEmpty()) {
                firstMask = grading.buildMaskedWords(transcript, 0);
            }
            playable.add(new PracticeStart.Segment(segment.getId(), playable.size(),
                    segment.getStartSeconds(), segment.getEndSeconds()));
            total += count;
        }
        if (playable.isEmpty()) {
            throw new StartFailure(409, "NO_PRACTICE_WORDS", "Bài nghe không có từ nào để luyện.");
        }
        return new PracticeStart(attemptId, lessonId, videoId, playable, firstMask, total);
    }

    private static UUID parseId(String value, int status, String code, String message) {
        try {
            UUID id = UUID.fromString(value == null ? "" : value);
            if (id.toString().equalsIgnoreCase(value)) {
                return id;
            }
        } catch (IllegalArgumentException invalid) {
            // Report an invalid request through the same error as noncanonical UUIDs.
        }
        throw new StartFailure(status, code, message);
    }

    public static final class StartFailure extends RuntimeException {
        private final int status;
        private final String code;

        StartFailure(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }

        public int status() { return status; }
        public String code() { return code; }
    }
}
