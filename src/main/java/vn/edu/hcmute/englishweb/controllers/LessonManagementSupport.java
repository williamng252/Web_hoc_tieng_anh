package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.LessonManagementException;
import vn.edu.hcmute.englishweb.service.LessonMutationResult;
import vn.edu.hcmute.englishweb.service.LessonService;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.SrtUploadStorage;

final class LessonManagementSupport {
    private LessonManagementSupport() { }

    static LessonService service(HttpServlet servlet) throws ServletException {
        Object database = servlet.getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) throw new ServletException("Database is unavailable");
        try {
            return new LessonService(db, SrtUploadStorage.fromEnvironment(servlet.getServletContext().getRealPath("/")));
        } catch (IOException failure) {
            throw new ServletException("Cannot initialize private lesson upload storage", failure);
        }
    }

    static String userId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        try {
            if (session != null && session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String id) return id;
        } catch (IllegalStateException expired) {
            // A concurrent logout invalidated this request's session.
        }
        throw new LessonManagementException(401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
    }

    static void render(HttpServletRequest request, HttpServletResponse response, String view, String title)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("pageTitle", "ListenLab | " + title);
        request.setAttribute("activePage", "my-lessons");
        request.setAttribute("previewMode", Boolean.FALSE);
        request.getRequestDispatcher("/WEB-INF/views/lesson/" + view + ".jsp").forward(request, response);
    }

    static void fail(HttpServletRequest request, HttpServletResponse response, int status, String code, String message)
            throws IOException, ServletException {
        if (wantsJson(request)) {
            LessonServletSupport.writeError(response, status, code, message);
        } else {
            response.setStatus(status);
            request.setAttribute("formError", message);
            render(request, response, "management-error", "Không thể xử lý bài nghe");
        }
    }

    static boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase(Locale.ROOT).contains("application/json");
    }

    static void saved(HttpServletRequest request, HttpServletResponse response,
                      LessonMutationResult result, String message) throws IOException {
        if (result.cleanupPending()) {
            message += " Tệp SRT cũ chưa dọn xong; quản trị viên cần kiểm tra log và dọn lại tệp không còn được tham chiếu.";
        }
        String redirect = request.getContextPath() + "/lessons/mine";
        if (wantsJson(request)) {
            LessonServletSupport.writeSuccess(response, message, redirect);
            return;
        }
        HttpSession session = request.getSession(false);
        try {
            if (session == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            session.setAttribute("lessonManagementMessage", message);
            session.setAttribute("lessonManagementWarning", result.cleanupPending());
        } catch (IllegalStateException expired) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        response.sendRedirect(redirect);
    }
}
