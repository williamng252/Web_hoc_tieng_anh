package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.LessonManagementException;
import vn.edu.hcmute.englishweb.service.LessonService;

@WebServlet("/lessons/delete")
public class LessonDeleteServlet extends HttpServlet {
    private transient LessonService lessons;

    @Override public void init() throws ServletException { lessons = LessonManagementSupport.service(this); }

    /** Read-only confirmation page: navigating to this URL never deletes a lesson. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("lesson", lessons.getForManagement(LessonManagementSupport.userId(request), request.getParameter("lessonId")));
            LessonManagementSupport.render(request, response, "delete", "Xác nhận xóa bài nghe");
        } catch (LessonManagementException failure) {
            LessonManagementSupport.fail(request, response, failure.getStatus(), failure.getCode(), failure.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            var result = lessons.delete(LessonManagementSupport.userId(request), request.getParameter("lessonId"));
            LessonManagementSupport.saved(request, response, result, "Đã xóa bài nghe chưa có lượt luyện.");
        } catch (LessonManagementException failure) {
            LessonManagementSupport.fail(request, response, failure.getStatus(), failure.getCode(), failure.getMessage());
        } catch (RuntimeException failure) {
            getServletContext().log("Lesson deletion failed", failure);
            LessonManagementSupport.fail(request, response, 500, "LESSON_DELETE_ERROR", "Chưa thể xóa bài nghe. Vui lòng thử lại.");
        }
    }
}
