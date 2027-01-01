package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.LessonManagementException;
import vn.edu.hcmute.englishweb.service.LessonMutationResult;
import vn.edu.hcmute.englishweb.service.LessonService;
import vn.edu.hcmute.englishweb.service.ManagedLesson;

@WebServlet("/lessons/update")
@MultipartConfig(fileSizeThreshold = 65_536, maxFileSize = 2L * 1024 * 1024,
        maxRequestSize = 2L * 1024 * 1024 + 65_536)
public class LessonUpdateServlet extends HttpServlet {
    private transient LessonService lessons;

    @Override public void init() throws ServletException { lessons = LessonManagementSupport.service(this); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            ManagedLesson lesson = lessons.getForManagement(LessonManagementSupport.userId(request), request.getParameter("lessonId"));
            request.setAttribute("lesson", lesson);
            keepValues(request, lesson.getTitle(), lesson.getTopic(), lesson.getLevel(), lesson.getYoutubeUrl());
            LessonManagementSupport.render(request, response, "edit", "Sửa bài nghe");
        } catch (LessonManagementException failure) {
            LessonManagementSupport.fail(request, response, failure.getStatus(), failure.getCode(), failure.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        ManagedLesson current = null;
        LessonServletSupport.UploadedSrt upload = null;
        try {
            String userId = LessonManagementSupport.userId(request);
            String contentType = request.getContentType();
            boolean multipart = contentType != null && contentType.toLowerCase(java.util.Locale.ROOT).startsWith("multipart/form-data");
            if (multipart) {
                try { request.getParts(); }
                catch (IllegalStateException oversized) { throw new LessonServletSupport.UploadTooLargeException(); }
                catch (ServletException malformed) { throw new IllegalArgumentException("Biểu mẫu tải tệp không hợp lệ."); }
            }
            String lessonId = request.getParameter("lessonId");
            current = lessons.getForManagement(userId, lessonId);
            request.setAttribute("lesson", current);
            keepValues(request, request.getParameter("title"), request.getParameter("topic"),
                    request.getParameter("level"), request.getParameter("youtubeUrl"));
            if (multipart) {
                Part part = request.getPart("subtitleFile");
                if (part != null && (part.getSize() > 0 || (part.getSubmittedFileName() != null && !part.getSubmittedFileName().isBlank()))) {
                    upload = LessonServletSupport.readSrtPart(request);
                } else {
                    LessonServletSupport.deletePart(part);
                }
            }
            LessonMutationResult result = lessons.update(userId, lessonId, request.getParameter("title"),
                    request.getParameter("topic"), request.getParameter("level"), request.getParameter("youtubeUrl"),
                    upload == null ? null : upload.bytes());
            LessonManagementSupport.saved(request, response, result, "Đã lưu thay đổi bài nghe.");
        } catch (LessonManagementException failure) {
            if (failure.getStatus() == 409 && current != null && !LessonManagementSupport.wantsJson(request)) {
                showError(request, response, current, 409, failure.getMessage());
            } else {
                LessonManagementSupport.fail(request, response, failure.getStatus(), failure.getCode(), failure.getMessage());
            }
        } catch (IllegalArgumentException invalid) {
            int status = invalid instanceof LessonServletSupport.UploadTooLargeException ? 413 : 400;
            if (current != null && !LessonManagementSupport.wantsJson(request)) {
                showError(request, response, current, status, invalid.getMessage());
            } else {
                LessonManagementSupport.fail(request, response, status, "INVALID_INPUT", invalid.getMessage());
            }
        } catch (RuntimeException failure) {
            getServletContext().log("Lesson update failed", failure);
            if (current != null && !LessonManagementSupport.wantsJson(request)) {
                showError(request, response, current, 500, "Chưa thể lưu bài nghe. Dữ liệu cũ được giữ nguyên; vui lòng thử lại.");
            } else {
                LessonManagementSupport.fail(request, response, 500, "LESSON_UPDATE_ERROR", "Chưa thể lưu bài nghe. Vui lòng thử lại.");
            }
        } finally {
            if (upload != null) LessonServletSupport.deletePart(upload.part());
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           ManagedLesson fallback, int status, String message) throws ServletException, IOException {
        // Attempts may have appeared after the edit form was opened. Refresh the server restrictions.
        ManagedLesson latest;
        try { latest = lessons.getForManagement(LessonManagementSupport.userId(request), fallback.getId()); }
        catch (RuntimeException unavailable) { latest = fallback; }
        request.setAttribute("lesson", latest);
        request.setAttribute("formError", message);
        response.setStatus(status);
        LessonManagementSupport.render(request, response, "edit", "Sửa bài nghe");
    }

    private static void keepValues(HttpServletRequest request, String title, String topic, String level, String youtubeUrl) {
        request.setAttribute("titleValue", title);
        request.setAttribute("topicValue", topic);
        request.setAttribute("levelValue", level);
        request.setAttribute("youtubeUrlValue", youtubeUrl);
    }
}
