package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SessionAuthTest {
    @Test
    void twoSessionsStaySeparateAndLoginRotatesCsrfAndSessionId() {
        FakeSession first = new FakeSession();
        FakeSession second = new FakeSession();
        String previousToken = SessionAuth.ensureCsrfToken(first.session);
        String secondToken = SessionAuth.ensureCsrfToken(second.session);
        assertNotEquals(previousToken, secondToken);

        FakeRequest request = new FakeRequest(first.session);
        SessionAuth.establishLoginSession(request.request,
                new AuthenticatedUser("first-id", "First", "first@example.test", "USER"));

        assertEquals(1, request.rotations.get());
        assertEquals("first-id", first.attributes.get(SessionAuth.ATTR_USER_ID));
        assertEquals("USER", first.attributes.get(SessionAuth.ATTR_USER_ROLE));
        assertFalse(first.attributes.containsKey("password"));
        assertFalse(first.attributes.containsKey("passwordHash"));
        assertNotEquals(previousToken, first.attributes.get(SessionAuth.ATTR_CSRF_TOKEN));
        assertFalse(second.attributes.containsKey(SessionAuth.ATTR_USER_ID));
        assertEquals(secondToken, second.attributes.get(SessionAuth.ATTR_CSRF_TOKEN));

        request.token = previousToken;
        assertFalse(SessionAuth.isValidCsrf(request.request));
        request.token = (String) first.attributes.get(SessionAuth.ATTR_CSRF_TOKEN);
        assertTrue(SessionAuth.isValidCsrf(request.request));
    }

    private static final class FakeSession {
        final Map<String, Object> attributes = new HashMap<>();
        final HttpSession session = (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(), new Class<?>[] {HttpSession.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attributes.get(args[0]);
                    case "setAttribute" -> { attributes.put((String) args[0], args[1]); yield null; }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private static final class FakeRequest {
        final AtomicInteger rotations = new AtomicInteger();
        String token;
        final HttpServletRequest request;

        FakeRequest(HttpSession session) {
            request = (HttpServletRequest) Proxy.newProxyInstance(
                    HttpServletRequest.class.getClassLoader(), new Class<?>[] {HttpServletRequest.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "getSession" -> session;
                        case "changeSessionId" -> { rotations.incrementAndGet(); yield "rotated-id"; }
                        case "getParameter" -> token;
                        case "getHeader" -> null;
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }
    }
}
