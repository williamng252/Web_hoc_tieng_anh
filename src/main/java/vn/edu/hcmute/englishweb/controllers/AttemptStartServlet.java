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
import vn.edu.hcmute.englishweb.dto.PracticeStart;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

@WebServlet("/attempts/start")
public class AttemptStartServlet extends HttpServlet {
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String accept = request.getHeader("Accept");
        boolean json = accept != null && accept.contains("application/json");
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        try {
            PracticeStart state = practice.start(user instanceof String id ? id : null,
                    request.getParameter("lessonId"));
            String payload = serialize(state);
            response.setStatus(HttpServletResponse.SC_CREATED);
            if (json) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(payload);
            } else {
                request.setAttribute("pageTitle", "ListenLab | Luyện nghe");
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

    private static String serialize(PracticeStart state) {
        String segments = state.segments().stream().map(segment -> """
                {"id":%s,"position":%d,"startSeconds":%s,"endSeconds":%s}""".formatted(
                quote(segment.id()), segment.position(), segment.startSeconds(), segment.endSeconds()))
                .collect(Collectors.joining(","));
        String masks = state.maskedWords().stream().map(LessonServletSupport::quote)
                .collect(Collectors.joining(","));
        return """
                {"attemptId":%s,"lessonId":%s,"youtubeVideoId":%s,"segments":[%s],
                 "currentSegmentIndex":0,"currentWordIndex":0,"maskedWords":[%s],
                 "correctWordCount":0,"revealedWordCount":0,"totalWordCount":%d,
                 "segmentCompleted":false,"completed":false}
                """.formatted(quote(state.attemptId()), quote(state.lessonId()), quote(state.youtubeVideoId()),
                segments, masks, state.totalWordCount());
    }
}
