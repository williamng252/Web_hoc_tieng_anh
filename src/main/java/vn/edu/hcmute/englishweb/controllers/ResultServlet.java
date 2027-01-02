package vn.edu.hcmute.englishweb.controllers;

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

/** GET /attempts/result?attemptId=... renders a server-authoritative result. */
@WebServlet("/attempts/result")
public class ResultServlet extends HttpServlet {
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
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
        try {
            PracticeResult result = practice.result(user instanceof String id ? id : null,
                    request.getParameter("attemptId"));
            request.setAttribute("result", result);
            request.setAttribute("pageTitle", "ListenLab | Kết quả luyện nghe");
            request.getRequestDispatcher("/WEB-INF/views/practice/result.jsp").forward(request, response);
        } catch (PracticeService.PracticeFailure failure) {
            response.setStatus(failure.status());
            request.setAttribute("startError", failure.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/practice/start-error.jsp").forward(request, response);
        }
    }
}
