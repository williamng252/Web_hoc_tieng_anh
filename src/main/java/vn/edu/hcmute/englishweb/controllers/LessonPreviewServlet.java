package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.LessonPreview;
import vn.edu.hcmute.englishweb.service.LessonService;
import vn.edu.hcmute.englishweb.service.SessionAuth;

/** POST /lessons/preview validates the submitted form and returns SRT segments as JSON. */
@WebServlet("/lessons/preview")
@MultipartConfig(fileSizeThreshold = 65_536,
        maxFileSize = 2L * 1024 * 1024,
        maxRequestSize = 2L * 1024 * 1024 + 65_536)
public class LessonPreviewServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String)) {
            LessonServletSupport.writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "LOGIN_REQUIRED", "Vui lòng đăng nhập lại trước khi xem trước bài nghe.");
            return;
        }

        // An invalid/new preview invalidates any earlier ticket in this session.
        session.removeAttribute(SessionAuth.ATTR_LESSON_PREVIEW_FINGERPRINT);
        LessonServletSupport.UploadedSrt upload = null;
        try {
            upload = LessonServletSupport.readSrtPart(request);
            String title = request.getParameter("title");
            String youtubeUrl = request.getParameter("youtubeUrl");
            String topic = request.getParameter("topic");
            String level = request.getParameter("level");

            // Validate all fields required by Save, not only the SRT file.
            LessonService.normalizeTitle(title);
            LessonService.normalizeTopic(topic);
            LessonService.normalizeLevel(level);
            LessonPreview preview = LessonService.preview(youtubeUrl, upload.bytes());

            String fingerprint = LessonServletSupport.fingerprint(
                    title, youtubeUrl, topic, level, upload.bytes());
            session.setAttribute(SessionAuth.ATTR_LESSON_PREVIEW_FINGERPRINT, fingerprint);
            LessonServletSupport.writePreview(response, preview);
        } catch (LessonServletSupport.UploadTooLargeException tooLarge) {
            LessonServletSupport.writeError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "FILE_TOO_LARGE", tooLarge.getMessage());
        } catch (IllegalArgumentException invalid) {
            LessonServletSupport.writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "INVALID_INPUT", invalid.getMessage());
        } finally {
            if (upload != null) {
                LessonServletSupport.deletePart(upload.part());
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
