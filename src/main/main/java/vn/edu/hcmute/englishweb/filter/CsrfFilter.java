package vn.edu.hcmute.englishweb.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.SessionAuth;

public final class CsrfFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        boolean readOnly = switch (request.getMethod()) {
            case "GET", "HEAD", "OPTIONS" -> true;
            default -> false;
        };
        if (!readOnly && !SessionAuth.isValidCsrf(request)) {
            FilterResponse.reject(request, response, 403, "INVALID_CSRF", "Phiên biểu mẫu đã hết hạn hoặc token không hợp lệ. Hãy tải lại trang.");
            return;
        }
        chain.doFilter(request, response);
    }
}
