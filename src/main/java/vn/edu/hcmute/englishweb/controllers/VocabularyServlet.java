package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.dto.VocabularyCardView;
import vn.edu.hcmute.englishweb.dto.VocabularySourceView;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.VocabularyService;

/** Route cá nhân cho VOC-01: GET/POST /vocabulary và /vocabulary/from-practice. */
@WebServlet(urlPatterns = {"/vocabulary", "/vocabulary/from-practice"})
public class VocabularyServlet extends HttpServlet {
    private static final String INDEX_VIEW = "/WEB-INF/views/vocabulary/index.jsp";
    private static final String SOURCE_VIEW = "/WEB-INF/views/vocabulary/from-practice.jsp";
    private transient VocabularyService vocabulary;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        vocabulary = new VocabularyService(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String userId = currentUserId(request, response);
        if (userId == null) return;

        if ("/vocabulary/from-practice".equals(request.getServletPath())) {
            showSourceForm(request, response, userId, null);
            return;
        }
        showIndex(request, response, userId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        String userId = currentUserId(request, response);
        if (userId == null) return;

        if ("/vocabulary/from-practice".equals(request.getServletPath())) {
            createFromPractice(request, response, userId);
        } else {
            updateOrDelete(request, response, userId);
        }
    }

    private void createFromPractice(HttpServletRequest request, HttpServletResponse response, String userId)
            throws ServletException, IOException {
        String attemptId = request.getParameter("attemptId");
        String segmentId = request.getParameter("segmentId");
        try {
            vocabulary.createFromPractice(userId, attemptId, segmentId,
                    request.getParameter("word"), request.getParameter("meaning"));
            response.sendRedirect(response.encodeRedirectURL(
                    request.getContextPath() + "/vocabulary?status=saved"));
        } catch (VocabularyService.VocabularyFailure failure) {
            if (failure.status() == HttpServletResponse.SC_NOT_FOUND) {
                response.sendError(failure.status(), failure.getMessage());
                return;
            }
            request.setAttribute("wordValue", request.getParameter("word"));
            request.setAttribute("meaningValue", request.getParameter("meaning"));
            response.setStatus(failure.status());
            showSourceForm(request, response, userId, failure.getMessage());
        } catch (RuntimeException failure) {
            getServletContext().log("Vocabulary creation failed", failure);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Chưa thể lưu thẻ từ vựng. Vui lòng thử lại sau.");
        }
    }

    private void updateOrDelete(HttpServletRequest request, HttpServletResponse response, String userId)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String cardId = request.getParameter("cardId");
        try {
            if ("updateMeaning".equals(action)) {
                vocabulary.updateMeaning(userId, cardId, request.getParameter("meaning"));
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/vocabulary?status=updated"));
            } else if ("delete".equals(action)) {
                vocabulary.deleteCard(userId, cardId);
                response.sendRedirect(response.encodeRedirectURL(
                        request.getContextPath() + "/vocabulary?status=deleted"));
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thao tác từ vựng không hợp lệ.");
            }
        } catch (VocabularyService.VocabularyFailure failure) {
            if (failure.status() == HttpServletResponse.SC_NOT_FOUND) {
                // Không tiết lộ thẻ có tồn tại nhưng thuộc tài khoản khác hay không.
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy thẻ từ vựng.");
                return;
            }
            request.setAttribute("errorMessage", failure.getMessage());
            request.setAttribute("editingCardId", cardId);
            request.setAttribute("meaningValue", request.getParameter("meaning"));
            response.setStatus(failure.status());
            showIndex(request, response, userId);
        } catch (RuntimeException failure) {
            getServletContext().log("Vocabulary mutation failed", failure);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Chưa thể cập nhật thẻ từ vựng. Vui lòng thử lại sau.");
        }
    }

    private void showIndex(HttpServletRequest request, HttpServletResponse response, String userId)
            throws ServletException, IOException {
        List<VocabularyCardView> cards = vocabulary.listCards(userId);
        request.setAttribute("cards", cards);
        request.setAttribute("pageTitle", "ListenLab | Từ vựng của tôi");
        request.setAttribute("successMessage", successMessage(request.getParameter("status")));
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher(INDEX_VIEW).forward(request, response);
    }

    private void showSourceForm(HttpServletRequest request, HttpServletResponse response, String userId,
                                String errorMessage) throws ServletException, IOException {
        try {
            VocabularySourceView source = vocabulary.getSaveSource(userId,
                    request.getParameter("attemptId"), request.getParameter("segmentId"));
            request.setAttribute("source", source);
            request.setAttribute("pageTitle", "ListenLab | Lưu từ vựng");
            request.setAttribute("errorMessage", errorMessage);
            response.setContentType("text/html;charset=UTF-8");
            request.getRequestDispatcher(SOURCE_VIEW).forward(request, response);
        } catch (VocabularyService.VocabularyFailure failure) {
            response.sendError(failure.status(), failure.getMessage());
        }
    }

    private static String successMessage(String status) {
        if ("saved".equals(status)) return "Đã lưu thẻ từ vựng vào tài khoản của bạn.";
        if ("updated".equals(status)) return "Đã cập nhật nghĩa của thẻ từ.";
        if ("deleted".equals(status)) return "Đã xóa thẻ từ vựng.";
        return null;
    }

    private static String currentUserId(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        try {
            Object value = session == null ? null : session.getAttribute(SessionAuth.ATTR_USER_ID);
            if (value instanceof String userId && !userId.isBlank()) {
                SessionAuth.ensureCsrfToken(session);
                return userId;
            }
        } catch (IllegalStateException expired) {
            // Session may be invalidated by a concurrent logout.
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return null;
    }
}
