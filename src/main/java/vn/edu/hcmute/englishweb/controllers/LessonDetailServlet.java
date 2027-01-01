package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;
import vn.edu.hcmute.englishweb.data.AttemptDB;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.Transactions;
import vn.edu.hcmute.englishweb.util.YouTubeUrlParser;

/** GET /lessons/detail renders metadata and video preview for one community lesson without loading transcripts. */
@WebServlet("/lessons/detail")
public class LessonDetailServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/lesson/detail.jsp";

    private final LessonDB lessonDB = new LessonDB();
    private final AttemptDB attemptDB = new AttemptDB();
    private transient Transactions transactions;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        this.transactions = new Transactions(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String lessonId = request.getParameter("lessonId");
        if (lessonId == null || lessonId.isBlank()) {
            lessonId = request.getParameter("id");
        }

        HttpSession session = request.getSession(false);
        UUID currentUserId = parseUserId(session);
        String requestedId = lessonId;
        Optional<LessonDetailData> found = transactions.run(manager -> {
            Optional<Lesson> lesson = lessonDB.findDetailById(manager, requestedId);
            if (lesson.isEmpty()) {
                return Optional.empty();
            }
            long segmentCount = lessonDB.countSegments(manager, lesson.get().getId());
            ListeningAttempt resumable = currentUserId == null ? null
                    : attemptDB.findLatestIncompleteByUserAndLesson(
                            manager, currentUserId, UUID.fromString(lesson.get().getId())).orElse(null);
            String resumableId = resumable == null ? null : resumable.getId();
            int openedWords = resumable == null ? 0
                    : resumable.getCorrectWordCount() + resumable.getRevealedWordCount();
            int totalWords = resumable == null ? 0 : resumable.getTotalWordCount();
            return Optional.of(new LessonDetailData(
                    lesson.get(), segmentCount, resumableId, openedWords, totalWords));
        });

        if (found.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.setAttribute("notFoundMessage", "Không tìm thấy bài nghe bạn yêu cầu.");
            getServletContext().getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        Lesson lesson = found.get().lesson();
        String youtubeVideoId;
        try {
            youtubeVideoId = YouTubeUrlParser.parseVideoId(lesson.getYoutubeUrl());
        } catch (IllegalArgumentException invalidUrl) {
            youtubeVideoId = "";
        }

        request.setAttribute("lesson", lesson);
        request.setAttribute("segmentCount", found.get().segmentCount());
        request.setAttribute("youtubeVideoId", youtubeVideoId);
        request.setAttribute("resumableAttemptId", found.get().resumableAttemptId());
        request.setAttribute("resumableOpenedWords", found.get().resumableOpenedWords());
        request.setAttribute("resumableTotalWords", found.get().resumableTotalWords());
        getServletContext().getRequestDispatcher(VIEW).forward(request, response);
    }

    private static UUID parseUserId(HttpSession session) {
        if (session == null || !(session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String raw)) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private record LessonDetailData(
            Lesson lesson,
            long segmentCount,
            String resumableAttemptId,
            int resumableOpenedWords,
            int resumableTotalWords) {
    }
}