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
import vn.edu.hcmute.englishweb.dto.PracticeResume;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/**
 * GET /attempts/resume?attemptId=... khôi phục đúng lượt luyện của người dùng đang đăng nhập.
 */
@WebServlet("/attempts/resume")
public class AttemptResumeServlet extends HttpServlet {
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String accept = request.getHeader("Accept");
        boolean json = accept != null && accept.contains("application/json");
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        try {
            PracticeResume resumed = practice.resume(user instanceof String id ? id : null,
                    request.getParameter("attemptId"));
            String payload = serialize(resumed);
            if (!json && resumed.progress().completed()) {
                response.sendRedirect(response.encodeRedirectURL(request.getContextPath()
                        + "/attempts/result?attemptId=" + resumed.progress().attemptId()));
                return;
            }
            if (json) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(payload);
            } else {
                request.setAttribute("pageTitle", "ListenLab | Luyện nghe");
                request.setAttribute("lessonId", resumed.lessonId());
                request.setAttribute("practiceStartJson", payload);
                request.getRequestDispatcher("/WEB-INF/views/practice/index.jsp").forward(request, response);
            }
        } catch (PracticeService.PracticeFailure failure) {
            if (json) {
                LessonServletSupport.writeError(response, failure.status(), failure.code(), failure.getMessage());
            } else {
                response.setStatus(failure.status());
                request.setAttribute("startError", failure.getMessage());
                request.getRequestDispatcher("/WEB-INF/views/practice/start-error.jsp").forward(request, response);
            }
        }
    }

    private static String serialize(PracticeResume resumed) {
        PracticeProgress state = resumed.progress();
        String segments = state.segments().stream().map(segment -> """
                {"id":%s,"position":%d,"startSeconds":%s,"endSeconds":%s}""".formatted(
                quote(segment.id()), segment.position(), segment.startSeconds(), segment.endSeconds()))
                .collect(Collectors.joining(","));
        return """
                {"attemptId":%s,"lessonId":%s,"youtubeVideoId":%s,"segments":[%s],
                 "currentSegmentIndex":%d,"currentWordIndex":%d,"maskedWords":[%s],
                 "correctWordCount":%d,"revealedWordCount":%d,"totalWordCount":%d,
                 "segmentCompleted":%b,"completed":%b,"wordStates":[%s],"completedSegmentIds":[%s]}
                """.formatted(
                quote(state.attemptId()), quote(resumed.lessonId()), quote(resumed.youtubeVideoId()), segments,
                state.currentSegmentIndex(), state.currentWordIndex(),
                state.maskedWords().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")),
                state.correctWordCount(), state.revealedWordCount(), state.totalWordCount(),
                state.segmentCompleted(), state.completed(),
                state.wordStates().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")),
                state.completedSegmentIds().stream().map(LessonServletSupport::quote).collect(Collectors.joining(",")));
    }
}
