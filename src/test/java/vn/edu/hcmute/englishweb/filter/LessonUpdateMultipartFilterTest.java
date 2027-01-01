package vn.edu.hcmute.englishweb.filter;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class LessonUpdateMultipartFilterTest {
    @Test void oversizedBodyGetsFileErrorBeforeCsrfInsteadOfMisleadingTokenError() throws Exception {
        AtomicBoolean called = new AtomicBoolean();
        AtomicInteger status = new AtomicInteger();
        StringWriter body = new StringWriter();
        HttpServletRequest request = request(true);
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "setStatus" -> { status.set((int) args[0]); yield null; }
                    case "setHeader", "setContentType" -> null;
                    case "getWriter" -> new PrintWriter(body);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        new LessonUpdateMultipartFilter().doFilter(request, response, (req, res) -> called.set(true));
        assertEquals(413, status.get());
        assertFalse(called.get());
        assertTrue(body.toString().contains("FILE_TOO_LARGE"));
    }

    @Test void validMultipartContinuesToCsrfRatherThanBypassingIt() throws Exception {
        AtomicBoolean called = new AtomicBoolean();
        FilterChain chain = (req, res) -> called.set(true);
        new LessonUpdateMultipartFilter().doFilter(request(false), null, chain);
        assertTrue(called.get());
    }

    private static HttpServletRequest request(boolean oversized) {
        return (HttpServletRequest) Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getContentType" -> "multipart/form-data; boundary=test";
                    case "getMethod" -> "POST";
                    case "getParts" -> { if (oversized) throw new IllegalStateException("size limit"); yield List.of(); }
                    case "getHeader" -> "application/json";
                    case "getServletPath" -> "/lessons/update";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
