package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/**
 * Điều hướng các màn hình prototype dùng cho review giao diện.
 * Các view chỉ chứa dữ liệu minh họa, không thay thế các chức năng nghiệp vụ.
 */
@WebServlet("/ui-preview")
public class UiPreviewServlet extends HttpServlet {

    private static final String DEFAULT_SCREEN = "library";

    private static final Map<String, String> VIEWS = Map.ofEntries(
            Map.entry("login", "auth-login"),
            Map.entry("register", "auth-register"),
            Map.entry("library", "library"),
            Map.entry("lesson", "lesson-detail"),
            Map.entry("my-lessons", "my-lessons"),
            Map.entry("result", "result"),
            Map.entry("history", "history"),
            Map.entry("profile", "profile"),
            Map.entry("vocabulary", "vocabulary"),
            Map.entry("review", "vocabulary-review"),
            Map.entry("study", "study-dashboard"),
            Map.entry("admin-users", "admin-users"),
            Map.entry("admin-lessons", "admin-lessons")
    );

    private static final Map<String, String> TITLES = Map.ofEntries(
            Map.entry("login", "Đăng nhập"),
            Map.entry("register", "Tạo tài khoản"),
            Map.entry("library", "Thư viện bài nghe"),
            Map.entry("lesson", "Chi tiết bài nghe"),
            Map.entry("my-lessons", "Bài nghe của tôi"),
            Map.entry("result", "Kết quả luyện tập"),
            Map.entry("history", "Lịch sử luyện tập"),
            Map.entry("profile", "Hồ sơ cá nhân"),
            Map.entry("vocabulary", "Sổ từ vựng"),
            Map.entry("review", "Ôn từ vựng"),
            Map.entry("study", "Góc học tập"),
            Map.entry("admin-users", "Quản trị tài khoản"),
            Map.entry("admin-lessons", "Quản trị bài nghe")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // Không gọi Map.get(null): /ui-preview không có query parameter sẽ mở thư viện mặc định.
        String requestedScreen = request.getParameter("screen");
        String screen = requestedScreen == null || requestedScreen.isBlank()
                ? DEFAULT_SCREEN
                : requestedScreen.trim().toLowerCase(Locale.ROOT);

        // UI-01 sample upload screen now opens the real LESS-02 workflow.
        // Keep legacy aliases working; never present disabled mock inputs as an active form.
        if ("upload".equals(screen) || "lesson-create".equals(screen) || "create-lesson".equals(screen)) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/lessons/create"));
            return;
        }

        if ("my-lessons".equals(screen)) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/lessons/mine"));
            return;
        }

        if ("history".equals(screen)) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/attempts/history"));
            return;
        }

        if ("practice".equals(screen)) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/practice-demo"));
            return;
        }

        String view = VIEWS.get(screen);
        if (view == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Màn hình xem trước không tồn tại.");
            return;
        }

        request.setAttribute("pageTitle", "ListenLab | " + TITLES.get(screen));
        request.setAttribute("activePage", screen);
        request.setAttribute("previewMode", Boolean.TRUE);
        request.setAttribute("guestPreview", Boolean.TRUE);
        request.setAttribute("previewScreen", screen);

        request.getRequestDispatcher("/WEB-INF/views/prototype/" + view + ".jsp")
                .forward(request, response);
    }
}
