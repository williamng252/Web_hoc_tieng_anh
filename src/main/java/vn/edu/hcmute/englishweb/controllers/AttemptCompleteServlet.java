package vn.edu.hcmute.englishweb.controllers;

import static vn.edu.hcmute.englishweb.controllers.LessonServletSupport.quote;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.dto.PracticeResult;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/** POST /attempts/complete verifies persisted per-word answers and finalizes one attempt. */
@WebServlet("/attempts/complete")
public class AttemptCompleteServlet extends HttpServlet {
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
            throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        try {
            PracticeResult result = practice.complete(user instanceof String id ? id : null,
                    request.getParameter("attemptId"));
            String resultUrl = request.getContextPath() + "/attempts/result?attemptId=" + result.attemptId();
            String accept = request.getHeader("Accept");
            if (accept != null && accept.contains("application/json")) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"resultUrl\":" + quote(resultUrl)
                        + ",\"attemptId\":" + quote(result.attemptId()) + "}");
            } else {
                response.sendRedirect(response.encodeRedirectURL(resultUrl));
            }
        } catch (PracticeService.PracticeFailure failure) {
            LessonServletSupport.writeError(response, failure.status(), failure.code(), failure.getMessage());
        }
    }
}
