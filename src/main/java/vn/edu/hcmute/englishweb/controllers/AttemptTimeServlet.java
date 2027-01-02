package vn.edu.hcmute.englishweb.controllers;

import static vn.edu.hcmute.englishweb.controllers.LessonServletSupport.quote;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.dto.StudyTimeState;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/** POST /attempts/time records START, HEARTBEAT or PAUSE using server timestamps only. */
@WebServlet("/attempts/time")
public class AttemptTimeServlet extends HttpServlet {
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        PracticeService.StudyTimeAction action;
        try {
            action = PracticeService.StudyTimeAction.valueOf(
                    request.getParameter("action") == null ? "" : request.getParameter("action").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            LessonServletSupport.writeError(response, 400, "INVALID_TIME_ACTION", "Trạng thái đồng hồ học không hợp lệ.");
            return;
        }

        try {
            StudyTimeState state = practice.updateStudyTime(user instanceof String id ? id : null,
                    request.getParameter("attemptId"), action);
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"studySeconds\":" + state.studySeconds()
                    + ",\"active\":" + state.active() + "}");
        } catch (PracticeService.PracticeFailure failure) {
            LessonServletSupport.writeError(response, failure.status(), failure.code(), failure.getMessage());
        }
    }
}
