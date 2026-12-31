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
import vn.edu.hcmute.englishweb.service.ProfileView;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.UserService;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/profile/index.jsp";
    private static final String SAVED_MESSAGE = "profileSavedMessage";
    private transient UserService users;
    private record ProfileSession(HttpSession session, String userId) { }

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        users = new UserService(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ProfileSession signedIn = authenticatedSession(request, response);
        if (signedIn == null) return;
        HttpSession session = signedIn.session();
        Optional<ProfileView> profile = users.getProfile(signedIn.userId());
        if (profile.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tài khoản.");
            return;
        }
        request.setAttribute("fullNameValue", profile.get().getFullName());
        try {
            // Another browser session may have changed the persisted name.
            session.setAttribute(SessionAuth.ATTR_USER_NAME, profile.get().getFullName());
            request.setAttribute("successMessage", session.getAttribute(SAVED_MESSAGE));
            session.removeAttribute(SAVED_MESSAGE);
        } catch (IllegalStateException expired) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        showForm(request, response, profile.get());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        ProfileSession signedIn = authenticatedSession(request, response);
        if (signedIn == null) return;
        HttpSession session = signedIn.session();
        String userId = signedIn.userId();
        Optional<ProfileView> current = users.getProfile(userId);
        if (current.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tài khoản.");
            return;
        }
        String fullName = request.getParameter("fullName");
        request.setAttribute("fullNameValue", fullName);
        Optional<ProfileView> updated;
        try {
            updated = users.updateFullName(userId, fullName);
        } catch (IllegalArgumentException invalid) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("fullNameError", invalid.getMessage());
            showForm(request, response, current.get());
            return;
        } catch (RuntimeException failure) {
            getServletContext().log("Profile update failed", failure);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("saveError", "Chưa thể lưu thay đổi. Vui lòng thử lại sau.");
            showForm(request, response, current.get());
            return;
        }
        if (updated.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tài khoản.");
            return;
        }
        // The transaction has committed. A concurrent logout must not be reported as a failed save.
        try {
            session.setAttribute(SessionAuth.ATTR_USER_NAME, updated.get().getFullName());
            session.setAttribute(SAVED_MESSAGE, "Đã lưu họ tên của bạn.");
        } catch (IllegalStateException expired) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private static ProfileSession authenticatedSession(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        try {
            if (session != null && session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String userId) {
                SessionAuth.ensureCsrfToken(session);
                // Snapshot the identity before accessing the database; session may expire later.
                return new ProfileSession(session, userId);
            }
        } catch (IllegalStateException expired) {
            // Session was invalidated by another request.
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return null;
    }

    private static void showForm(HttpServletRequest request, HttpServletResponse response, ProfileView profile)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "ListenLab | Hồ sơ cá nhân");
        request.setAttribute("activePage", "profile");
        request.setAttribute("profile", profile);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
