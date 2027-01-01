package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.LessonManagementException;
import vn.edu.hcmute.englishweb.service.LessonService;

@WebServlet("/lessons/mine")
public class MyLessonsServlet extends HttpServlet {
    private transient LessonService lessons;

    @Override public void init() throws ServletException { lessons = LessonManagementSupport.service(this); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int page = 1;
            String value = request.getParameter("page");
            if (value != null) {
                try { page = Integer.parseInt(value); }
                catch (NumberFormatException invalid) { throw new IllegalArgumentException("Số trang không hợp lệ."); }
                if (page < 1) throw new IllegalArgumentException("Số trang phải lớn hơn 0.");
            }
            request.setAttribute("lessonPage", lessons.listMine(LessonManagementSupport.userId(request), page));
            HttpSession session = request.getSession(false);
            try {
                if (session != null) {
                    request.setAttribute("successMessage", session.getAttribute("lessonManagementMessage"));
                    request.setAttribute("cleanupWarning", session.getAttribute("lessonManagementWarning"));
                    session.removeAttribute("lessonManagementMessage");
                    session.removeAttribute("lessonManagementWarning");
                }
            } catch (IllegalStateException expired) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            LessonManagementSupport.render(request, response, "mine", "Bài nghe của tôi");
        } catch (LessonManagementException failure) {
            LessonManagementSupport.fail(request, response, failure.getStatus(), failure.getCode(), failure.getMessage());
        } catch (IllegalArgumentException invalid) {
            LessonManagementSupport.fail(request, response, 400, "INVALID_PAGE", invalid.getMessage());
        }
    }
}
