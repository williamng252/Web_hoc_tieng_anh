package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.service.Transactions;

/** GET /lessons renders the community lesson library with optional topic and level filters. */
@WebServlet("/lessons")
public class LessonListServlet extends HttpServlet {
    private static final List<String> LEVELS = List.of("A1", "A2", "B1", "B2", "C1", "C2");
    private static final String VIEW = "/WEB-INF/views/lesson/list.jsp";

    private final LessonDB lessonDB = new LessonDB();
    private transient Transactions transactions;

    @Override
    public void init() throws ServletException {
        Object database = getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        if (!(database instanceof DBUtil db)) {
            throw new ServletException("Database is unavailable");
        }
        this.transactions = new Transactions(db);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String topic = request.getParameter("topic");
        String level = request.getParameter("level");
        String selectedTopic = topic == null ? "" : topic.strip();
        String selectedLevel = level == null ? "" : level.strip().toUpperCase(Locale.ROOT);

        String search = parameter(request, "q");
        String author = parameter(request, "author");
        String duration = option(request, "duration", Set.of("short", "medium", "long"));
        String subtitles = option(request, "subtitles", Set.of("with", "without"));
        String sort = option(request, "sort", Set.of("oldest", "shortest", "longest", "title"));
        LibraryData data = transactions.run(manager -> new LibraryData(
                lessonDB.findCommunityLessons(manager, selectedTopic, selectedLevel, search, author,
                        duration, subtitles, sort),
                lessonDB.findDistinctTopics(manager)));

        Map.of("q", search, "author", author, "duration", duration, "subtitles", subtitles,
                "sort", sort).forEach(request::setAttribute);
        request.setAttribute("lessons", data.lessons());
        request.setAttribute("topics", data.topics());
        request.setAttribute("levels", LEVELS);
        request.setAttribute("selectedTopic", selectedTopic);
        request.setAttribute("selectedLevel", selectedLevel);
        getServletContext().getRequestDispatcher(VIEW).forward(request, response);
    }

    private static String parameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.strip();
    }

    private static String option(HttpServletRequest request, String name, Set<String> options) {
        String value = parameter(request, name);
        return options.contains(value) ? value : "";
    }

    private record LibraryData(List<Lesson> lessons, List<String> topics) {
    }
}
