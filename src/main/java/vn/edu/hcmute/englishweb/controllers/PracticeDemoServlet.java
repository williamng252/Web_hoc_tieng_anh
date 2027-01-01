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
import vn.edu.hcmute.englishweb.service.PracticeFixture;
import vn.edu.hcmute.englishweb.service.SessionAuth;

@WebServlet({"/practice-demo", "/practice-demo/state"})
public class PracticeDemoServlet extends HttpServlet {
    private static final String STATE = PracticeFixture.class.getName();
    private static final String STATE_ROUTE = "/practice-demo/state";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession();
        PracticeFixture fixture;
        synchronized (session) {
            SessionAuth.ensureCsrfToken(session);
            fixture = (PracticeFixture) session.getAttribute(STATE);
            if (fixture == null) {
                fixture = new PracticeFixture();
                session.setAttribute(STATE, fixture);
            }
        }
        if (STATE_ROUTE.equals(request.getServletPath())) {
            write(response, new PracticeFixture.Result(200, null, "", fixture.view()));
            return;
        }
        request.setAttribute("pageTitle", "ListenLab | Thử luyện nghe");
        request.setAttribute("activePage", "practice");
        request.getRequestDispatcher("/WEB-INF/views/practice/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!STATE_ROUTE.equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        HttpSession session = request.getSession(false);
        PracticeFixture fixture = session == null ? null : (PracticeFixture) session.getAttribute(STATE);
        if (fixture == null) {
            LessonServletSupport.writeError(response, 409, "DEMO_EXPIRED", "Tải lại trang để bắt đầu lượt thử.");
            return;
        }
        int index;
        try {
            index = Integer.parseInt(request.getParameter("wordIndex"));
        } catch (NumberFormatException invalid) {
            LessonServletSupport.writeError(response, 400, "INVALID_INPUT", "Vị trí từ không hợp lệ.");
            return;
        }
        write(response, fixture.apply(request.getParameter("attemptId"), request.getParameter("segmentId"),
                index, request.getParameter("action"), request.getParameter("answerText")));
    }

    private static void write(HttpServletResponse response, PracticeFixture.Result result) throws IOException {
        PracticeFixture.View view = result.view();
        String segments = view.segments().stream().map(segment -> """
                {"id":%s,"position":%d,"startSeconds":%s,"endSeconds":%s}""".formatted(
                quote(segment.id()), segment.position(), segment.startSeconds(), segment.endSeconds()))
                .collect(Collectors.joining(","));
        String words = view.maskedWords().stream().map(LessonServletSupport::quote).collect(Collectors.joining(","));
        response.setStatus(result.status());
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("""
                {"attemptId":%s,"lessonId":%s,"youtubeVideoId":%s,"segments":[%s],
                 "currentSegmentIndex":%d,"currentWordIndex":%d,"maskedWords":[%s],
                 "correctWordCount":%d,"revealedWordCount":%d,"totalWordCount":%d,"segmentCompleted":%b,
                 "completed":%b,"isCorrect":%s,"message":%s}
                """.formatted(quote(view.attemptId()), quote(view.lessonId()), quote(view.youtubeVideoId()), segments,
                view.currentSegmentIndex(), view.currentWordIndex(), words, view.correctWordCount(),
                view.revealedWordCount(), view.totalWordCount(), view.segmentCompleted(), view.completed(),
                result.isCorrect(), quote(result.message())));
    }
}
