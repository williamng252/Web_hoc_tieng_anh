package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.AuthService;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
    private static final SecureRandom RANDOM = new SecureRandom();
    private transient AuthService auth;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        auth = new AuthService(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        noCache(response);
        // Tạm thời bảo vệ riêng endpoint này, sử dụng đúng session key CORE-01.
        // Khi AUTH-03 có bộ lọc chung, giữ nguyên hợp đồng token.
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("csrfToken") == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                session.setAttribute("csrfToken", Base64.getUrlEncoder()
                        .withoutPadding().encodeToString(bytes));
            }
        }
        view(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        noCache(response);
        HttpSession session = request.getSession(false);
        Object expected = session == null ? null : session.getAttribute("csrfToken");
        String token = request.getParameter("csrfToken");
        if (token == null) {
            token = request.getHeader("X-CSRF-Token");
        }
        if (!(expected instanceof String csrf) || token == null
                || !MessageDigest.isEqual(csrf.getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        Map<String, String> errors = auth.register(fullName, email,
                request.getParameter("password"), request.getParameter("confirmPassword"));
        if (!errors.isEmpty()) {
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("errors", errors);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            view(request, response);
            return;
        }
        // AUTH-02 sẽ triển khai /login; không tự tạo session đăng nhập ở đây.
        response.sendRedirect(request.getContextPath() + "/login?registered=1");
    }

    private void view(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pageTitle", "ListenLab | Tạo tài khoản");
        request.setAttribute("activePage", "register");
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private static void noCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("text/html;charset=UTF-8");
    }
}
