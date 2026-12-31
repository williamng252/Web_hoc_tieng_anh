package vn.edu.hcmute.englishweb.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class SessionAuth {
    public static final String ATTR_USER_ID = "currentUserId";
    public static final String ATTR_USER_ROLE = "currentUserRole";
    public static final String ATTR_USER_NAME = "currentUserName";
    public static final String ATTR_CSRF_TOKEN = "csrfToken";
    public static final String ATTR_LESSON_PREVIEW_FINGERPRINT = "lessonPreviewFingerprint";
    private static final SecureRandom RANDOM = new SecureRandom();

    private SessionAuth() {
    }

    public static String ensureCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(ATTR_CSRF_TOKEN);
        if (existing instanceof String token && !token.isBlank()) {
            return token;
        }
        String token = newCsrfToken();
        session.setAttribute(ATTR_CSRF_TOKEN, token);
        return token;
    }

    public static boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object stored = session.getAttribute(ATTR_CSRF_TOKEN);
        if (!(stored instanceof String expected) || expected.isBlank()) {
            return false;
        }
        // Prefer the header so AJAX multipart previews do not force the container
        // to parse the uploaded file in the CSRF filter before the servlet handles it.
        String supplied = request.getHeader("X-CSRF-Token");
        if (supplied == null) {
            try {
                supplied = request.getParameter(ATTR_CSRF_TOKEN);
            } catch (IllegalStateException malformedOrOversizedMultipart) {
                return false;
            }
        }
        return supplied != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }

    public static void establishLoginSession(HttpServletRequest request, AuthenticatedUser user) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(ATTR_USER_ID, user.id());
        session.setAttribute(ATTR_USER_ROLE, user.role());
        session.setAttribute(ATTR_USER_NAME, user.fullName());
        session.setAttribute(ATTR_CSRF_TOKEN, newCsrfToken());
    }

    private static String newCsrfToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
