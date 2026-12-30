package vn.edu.hcmute.englishweb.controllers;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.service.SessionAuth;
import vn.edu.hcmute.englishweb.service.Transactions;
import vn.edu.hcmute.englishweb.service.UserService;

@EnabledIfEnvironmentVariable(named = "PROFILE_DB_TESTS", matches = "true")
class ProfileServletDatabaseTest {
    @Test
    void refreshesNameOnGetAndDoesNotReportCommittedSaveAsFailureAfterLogout() throws Exception {
        String id = UUID.randomUUID().toString();
        try (DBUtil database = DBUtil.start()) {
            Transactions transactions = new Transactions(database);
            try {
                transactions.run(manager -> {
                    User fixture = new User();
                    fixture.setId(id);
                    fixture.setFullName("Original");
                    fixture.setEmail("profile-session-" + id + "@example.test");
                    fixture.setPasswordHash("PROFILE_SESSION_TEST_HASH");
                    manager.persist(fixture);
                    return null;
                });
                ServletContext context = proxy(ServletContext.class, (method, args) -> switch (method) {
                    case "getAttribute" -> database;
                    case "log" -> null;
                    default -> throw new UnsupportedOperationException(method);
                });
                ServletConfig config = proxy(ServletConfig.class, (method, args) -> switch (method) {
                    case "getServletContext" -> context;
                    case "getInitParameter" -> null;
                    default -> throw new UnsupportedOperationException(method);
                });
                ProfileServlet servlet = new ProfileServlet();
                servlet.init(config);

                Exchange otherSession = new Exchange(id);
                new UserService(database).updateFullName(id, "Changed in another session");
                servlet.doGet(otherSession.request, otherSession.response);
                assertEquals("Changed in another session", otherSession.sessionAttributes.get(SessionAuth.ATTR_USER_NAME));
                assertTrue(otherSession.forwarded);

                Exchange concurrentLogout = new Exchange(id);
                concurrentLogout.invalidateOnNameWrite = true;
                servlet.doPost(concurrentLogout.request, concurrentLogout.response);
                assertEquals("/english-web/login", concurrentLogout.redirect);
                assertFalse(concurrentLogout.forwarded);
                assertNotEquals(500, concurrentLogout.status);
                assertEquals("Saved before logout", new UserService(database).getProfile(id).orElseThrow().getFullName());
            } finally {
                transactions.run(manager -> {
                    User fixture = manager.find(User.class, UUID.fromString(id));
                    if (fixture != null) manager.remove(fixture);
                    return null;
                });
            }
        }
    }

    private static final class Exchange {
        final Map<String, Object> sessionAttributes = new HashMap<>();
        final Map<String, Object> requestAttributes = new HashMap<>();
        boolean invalidateOnNameWrite;
        boolean forwarded;
        int status = 200;
        String redirect;
        final HttpServletRequest request;
        final HttpServletResponse response;

        Exchange(String id) {
            sessionAttributes.put(SessionAuth.ATTR_USER_ID, id);
            sessionAttributes.put(SessionAuth.ATTR_USER_NAME, "Old cached name");
            sessionAttributes.put(SessionAuth.ATTR_CSRF_TOKEN, "test-token");
            HttpSession session = proxy(HttpSession.class, (method, args) -> switch (method) {
                case "getAttribute" -> sessionAttributes.get(args[0]);
                case "setAttribute" -> {
                    if (invalidateOnNameWrite && SessionAuth.ATTR_USER_NAME.equals(args[0])) {
                        throw new IllegalStateException("Session invalidated by concurrent logout");
                    }
                    sessionAttributes.put((String) args[0], args[1]);
                    yield null;
                }
                case "removeAttribute" -> sessionAttributes.remove(args[0]);
                default -> throw new UnsupportedOperationException(method);
            });
            RequestDispatcher dispatcher = proxy(RequestDispatcher.class, (method, args) -> {
                if (!method.equals("forward")) throw new UnsupportedOperationException(method);
                forwarded = true;
                return null;
            });
            request = proxy(HttpServletRequest.class, (method, args) -> switch (method) {
                case "getSession" -> session;
                case "getContextPath" -> "/english-web";
                case "getParameter" -> "Saved before logout";
                case "setCharacterEncoding" -> null;
                case "setAttribute" -> requestAttributes.put((String) args[0], args[1]);
                case "getRequestDispatcher" -> dispatcher;
                default -> throw new UnsupportedOperationException(method);
            });
            response = proxy(HttpServletResponse.class, (method, args) -> switch (method) {
                case "setHeader", "setContentType" -> null;
                case "setStatus", "sendError" -> { status = (int) args[0]; yield null; }
                case "sendRedirect" -> { redirect = (String) args[0]; status = 302; yield null; }
                default -> throw new UnsupportedOperationException(method);
            });
        }
    }

    @FunctionalInterface
    private interface Call { Object invoke(String method, Object[] args); }

    private static <T> T proxy(Class<T> type, Call call) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (instance, method, args) -> call.invoke(method.getName(), args)));
    }
}
