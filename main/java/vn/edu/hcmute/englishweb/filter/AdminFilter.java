package vn.edu.hcmute.englishweb.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.SessionAuth;

public final class AdminFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute(SessionAuth.ATTR_USER_ROLE))) {
            FilterResponse.reject(request, response, 403, "FORBIDDEN", "Bạn cần quyền quản trị.");
            return;
        }
        chain.doFilter(request, response);
    }
}
