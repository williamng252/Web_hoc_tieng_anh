package vn.edu.hcmute.englishweb.controllers;

import static vn.edu.hcmute.englishweb.controllers.LessonServletSupport.quote;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.stream.Collectors;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.dto.PracticeProgress;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.PracticeService.Action;
import vn.edu.hcmute.englishweb.service.SessionAuth;

@WebServlet({"/attempts/answer", "/attempts/hint", "/attempts/segment"})
public class AttemptAnswerServlet extends HttpServlet {
    private transient PracticeService practice;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        practice = new PracticeService(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!"/attempts/segment".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        try {
            write(response, practice.readSegment(userId(request),
                    request.getParameter("attemptId"), request.getParameter("segmentId")));
        } catch (PracticeService.PracticeFailure failure) {
            writeFailure(response, failure);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if ("/attempts/segment".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        int index;
        Action action;
        try {
            index = Integer.parseInt(request.getParameter("wordIndex"));
            action = "/attempts/answer".equals(request.getServletPath())
                    ? ("true".equals(request.getParameter("batch")) ? Action.BATCH : Action.ANSWER)
                    : readHintMode(request.getParameter("mode"));
        } catch (IllegalArgumentException invalid) {
            LessonServletSupport.writeError(response, 400, "INVALID_INPUT", "Vị trí từ hoặc loại gợi ý không hợp lệ.");
            return;
        }
        try {
            String answer = request.getParameter("answerText");
            PracticeProgress state = practice.submit(userId(request),
                    request.getParameter("attemptId"), request.getParameter("segmentId"), index, action, answer);
            write(response, state);
        } catch (PracticeService.PracticeFailure failure) {
            writeFailure(response, failure);
        }
    }

    private static String userId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        return user instanceof String id ? id : null;
    }

    private static void writeFailure(HttpServletResponse response, PracticeService.PracticeFailure failure)
            throws IOException {
        LessonServletSupport.writeError(response, failure.status(), failure.code(), failure.getMessage());
    }

    private static Action readHintMode(String value) {
        if ("WORD".equals(value)) {
            return Action.WORD;
        }
        if ("SEGMENT".equals(value)) {
            return Action.SEGMENT;
        }
        throw new IllegalArgumentException("Unknown hint mode");
    }

    private static void write(HttpServletResponse response, PracticeProgress state) throws IOException {
        String segments = state.segments().stream().map(segment -> """
                {"id":%s,"position":%d,"startSeconds":%s,"endSeconds":%s}""".formatted(
                quote(segment.id()), segment.position(), segment.startSeconds(), segment.endSeconds()))
                .collect(Collectors.joining(","));
        response.setStatus(state.status());
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("""
                {"attemptId":%s,"segments":[%s],"currentSegmentIndex":%d,"currentWordIndex":%d,
                 "maskedWords":[%s],"correctWordCount":%d,"revealedWordCount":%d,"totalWordCount":%d,
                 "segmentCompleted":%b,"completed":%b,"wordStates":[%s],"completedSegmentIds":[%s],
                 "isCorrect":%s,"code":%s,"message":%s}
                """.formatted(quote(state.attemptId()), segments, state.currentSegmentIndex(), state.currentWordIndex(),
                state.maskedWords().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")),
                state.correctWordCount(), state.revealedWordCount(), state.totalWordCount(),
                state.segmentCompleted(), state.completed(),
                state.wordStates().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")),
                state.completedSegmentIds().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")),
                state.correct(), state.code() == null ? "null" : quote(state.code()), quote(state.message())));
    }
}
