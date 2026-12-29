package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.AuthService;
import vn.edu.hcmute.englishweb.service.AuthenticatedUser;
import vn.edu.hcmute.englishweb.service.SessionAuth;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final String LOGIN_VIEW = "/WEB-INF/views/auth/login.jsp";
    private transient AuthService authService;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is not initialized");
        }
        authService = new AuthService(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        noStore(response);
        if (isLoggedIn(request.getSession(false))) {
            redirectHome(request, response);
            return;
        }
        SessionAuth.ensureCsrfToken(request.getSession(true));
        if ("1".equals(request.getParameter("loggedOut"))) {
            request.setAttribute("logoutMessage", "Bạn đã đăng xuất.");
        }
        if ("1".equals(request.getParameter("registered"))) {
            request.setAttribute("registrationMessage", "Tạo tài khoản thành công. Bạn có thể đăng nhập.");
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        noStore(response);
        if (!SessionAuth.isValidCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ.");
            return;
        }
        if (isLoggedIn(request.getSession(false))) {
            redirectHome(request, response);
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        request.setAttribute("emailValue", email == null ? "" : email);
        boolean missingEmail = email == null || email.isBlank();
        boolean missingPassword = password == null || password.isEmpty();
        if (missingEmail || missingPassword) {
            if (missingEmail) {
                request.setAttribute("emailError", "Vui lòng nhập email.");
            }
            if (missingPassword) {
                request.setAttribute("passwordError", "Vui lòng nhập mật khẩu.");
            }
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(request, response);
            return;
        }

        Optional<AuthenticatedUser> user = authService.login(email, password);
        if (user.isEmpty()) {
            request.setAttribute("loginError", "Email hoặc mật khẩu chưa chính xác.");
            showForm(request, response);
            return;
        }
        SessionAuth.establishLoginSession(request, user.get());
        redirectHome(request, response);
    }

    private static boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String;
    }

    private static void redirectHome(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/home");
    }

    private static void noStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    private static void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "ListenLab | Đăng nhập");
        request.setAttribute("activePage", "login");
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }
}
