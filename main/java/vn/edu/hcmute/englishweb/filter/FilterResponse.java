package vn.edu.hcmute.englishweb.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

final class FilterResponse {
    private FilterResponse() { }

    static boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String path = request.getServletPath();
        return path.equals("/api") || path.startsWith("/api/") || (accept != null && accept.contains("application/json"));
    }

    static void reject(HttpServletRequest request, HttpServletResponse response, int status,
                       String code, String message) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        response.setStatus(status);
        if (wantsJson(request)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().printf("{\"code\":\"%s\",\"message\":\"%s\"}", code, message);
        } else {
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(message);
        }
    }
}
