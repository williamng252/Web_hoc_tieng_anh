package vn.edu.hcmute.englishweb.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import vn.edu.hcmute.englishweb.service.SessionAuth;

public final class AuthFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(SessionAuth.ATTR_USER_ID) instanceof String)) {
            if ("GET".equals(request.getMethod()) && !FilterResponse.wantsJson(request)) {
                response.sendRedirect(request.getContextPath() + "/login");
            } else {
                FilterResponse.reject(request, response, 401, "LOGIN_REQUIRED", "Phiên đăng nhập đã hết hoặc bạn chưa đăng nhập.");
            }
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }
}
