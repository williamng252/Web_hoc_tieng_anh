package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.PracticeService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/** GET /attempts/history shows every attempt belonging to the signed-in user. */
@WebServlet("/attempts/history")
public class HistoryServlet extends HttpServlet {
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
            request.setAttribute("historyItems", practice.history(user instanceof String id ? id : null));
            request.setAttribute("pageTitle", "ListenLab | Lịch sử luyện tập");
            getServletContext().getRequestDispatcher("/WEB-INF/views/practice/history.jsp").forward(request, response);
        } catch (PracticeService.PracticeFailure failure) {
            response.setStatus(failure.status());
            request.setAttribute("startError", failure.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/practice/start-error.jsp").forward(request, response);
        }
    }
}
