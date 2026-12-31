package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UncheckedIOException;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.LessonService;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.SrtUploadStorage;

/** GET/POST /lessons/create publishes a community lesson for the authenticated user. */
@WebServlet("/lessons/create")
@MultipartConfig(fileSizeThreshold = 65_536,
        maxFileSize = 2L * 1024 * 1024,
        maxRequestSize = 2L * 1024 * 1024 + 65_536)
public class LessonCreateServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/lesson/create.jsp";
    private static final String SUCCESS_MESSAGE = "lessonCreatedMessage";
    private transient LessonService lessons;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        try {
            SrtUploadStorage storage = SrtUploadStorage.fromEnvironment(getServletContext().getRealPath("/"));
            lessons = new LessonService(db, storage);
        } catch (IOException failure) {
            getServletContext().log("Lesson SRT upload storage initialization failed", failure);
            throw new ServletException("Cannot initialize private lesson upload storage");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        noStore(response);
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("successMessage", session.getAttribute(SUCCESS_MESSAGE));
            session.removeAttribute(SUCCESS_MESSAGE);
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        noStore(response);

        HttpSession session = request.getSession(false);
        String previewFingerprint = null;
        if (session != null) {
            // Read and remove the one-time preview ticket atomically.
            // Concurrent save requests using this session cannot both consume the same ticket.
            synchronized (session) {
                Object ticket = session.getAttribute(SessionAuth.ATTR_LESSON_PREVIEW_FINGERPRINT);
                session.removeAttribute(SessionAuth.ATTR_LESSON_PREVIEW_FINGERPRINT);
                if (ticket instanceof String fingerprint) {
                    previewFingerprint = fingerprint;
                }
            }
        }

        String title = null;
        String youtubeUrl = null;
        String topic = null;
        String level = null;
        LessonServletSupport.UploadedSrt upload = null;
        try {
            // The Servlet multipart parser makes ordinary fields available after getPart().
            upload = LessonServletSupport.readSrtPart(request);
            title = request.getParameter("title");
            youtubeUrl = request.getParameter("youtubeUrl");
            topic = request.getParameter("topic");
            level = request.getParameter("level");
            keepFormValues(request, title, youtubeUrl, topic, level);

            Object sessionUserId = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
            if (!(sessionUserId instanceof String userId)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            String currentFingerprint = LessonServletSupport.fingerprint(
                    title, youtubeUrl, topic, level, upload.bytes());
            if (!LessonServletSupport.matchesFingerprint(previewFingerprint, currentFingerprint)) {
                throw new IllegalArgumentException(
                        "Bạn cần xem trước và xác thực đúng thông tin hiện tại trước khi lưu bài nghe.");
            }

            String lessonId = lessons.create(userId, title, youtubeUrl, topic, level, upload.bytes());
            String successMessage = "Đăng bài nghe thành công. Mã bài: " + lessonId;
            session.setAttribute(SUCCESS_MESSAGE, successMessage);
            String redirectUrl = request.getContextPath() + "/lessons/create";
            if (wantsJson(request)) {
                LessonServletSupport.writeSuccess(response, successMessage, response.encodeRedirectURL(redirectUrl));
            } else {
                response.sendRedirect(response.encodeRedirectURL(redirectUrl));
            }
        } catch (LessonServletSupport.UploadTooLargeException tooLarge) {
            if (wantsJson(request)) {
                LessonServletSupport.writeError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                        "FILE_TOO_LARGE", tooLarge.getMessage());
            } else {
                response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
                request.setAttribute("formError", tooLarge.getMessage());
                keepFormValues(request, title, youtubeUrl, topic, level);
                showForm(request, response);
            }
        } catch (IllegalArgumentException invalid) {
            if (wantsJson(request)) {
                LessonServletSupport.writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                        "INVALID_INPUT", invalid.getMessage());
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                request.setAttribute("formError", invalid.getMessage());
                keepFormValues(request, title, youtubeUrl, topic, level);
                showForm(request, response);
            }
        } catch (UncheckedIOException storageFailure) {
            getServletContext().log("Lesson SRT upload failed", storageFailure);
            String message = "Chưa thể lưu bài nghe. Vui lòng kiểm tra thư mục upload và thử lại.";
            if (wantsJson(request)) {
                LessonServletSupport.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "UPLOAD_STORAGE_ERROR", message);
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                request.setAttribute("formError", message);
                keepFormValues(request, title, youtubeUrl, topic, level);
                showForm(request, response);
            }
        } catch (RuntimeException failure) {
            getServletContext().log("Lesson creation failed", failure);
            String message = "Chưa thể lưu bài nghe. Vui lòng thử lại sau.";
            if (wantsJson(request)) {
                LessonServletSupport.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "LESSON_CREATE_ERROR", message);
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                request.setAttribute("formError", message);
                keepFormValues(request, title, youtubeUrl, topic, level);
                showForm(request, response);
            }
        } finally {
            if (upload != null) {
                LessonServletSupport.deletePart(upload.part());
            }
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pageTitle", "ListenLab | Đăng bài nghe");
        request.setAttribute("activePage", "upload");
        request.setAttribute("previewMode", Boolean.FALSE);
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private static void keepFormValues(HttpServletRequest request, String title, String youtubeUrl,
                                       String topic, String level) {
        request.setAttribute("titleValue", title == null ? "" : title);
        request.setAttribute("youtubeUrlValue", youtubeUrl == null ? "" : youtubeUrl);
        request.setAttribute("topicValue", topic == null ? "" : topic);
        request.setAttribute("levelValue", level == null ? "" : level);
    }

    private static boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.toLowerCase(java.util.Locale.ROOT).contains("application/json");
    }

    private static void noStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }
}
