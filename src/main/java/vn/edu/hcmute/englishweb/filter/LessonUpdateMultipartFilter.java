package vn.edu.hcmute.englishweb.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

/** Runs after authentication and before CSRF, only for the new multipart edit endpoint. */
public final class LessonUpdateMultipartFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String type = request.getContentType();
        if ("POST".equals(request.getMethod()) && type != null
                && type.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
            try {
                // Uses LessonUpdateServlet's @MultipartConfig limits. Fields are cached for CSRF.
                request.getParts();
            } catch (IllegalStateException tooLarge) {
                FilterResponse.reject(request, response, 413, "FILE_TOO_LARGE",
                        "Tệp SRT tối đa 2 MiB; biểu mẫu quá lớn. Hãy chọn tệp nhỏ hơn và thử lại.");
                return;
            } catch (ServletException malformed) {
                FilterResponse.reject(request, response, 400, "INVALID_MULTIPART", "Biểu mẫu tải tệp không hợp lệ.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
