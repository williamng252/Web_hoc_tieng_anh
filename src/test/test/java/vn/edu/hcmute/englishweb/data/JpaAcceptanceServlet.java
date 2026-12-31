package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.hibernate.exception.ConstraintViolationException;
import vn.edu.hcmute.englishweb.business.AttemptAnswer;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.Pet;
import vn.edu.hcmute.englishweb.business.StudyStreak;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.business.VocabularyCard;
import vn.edu.hcmute.englishweb.controllers.PersistenceListener;
import vn.edu.hcmute.englishweb.service.Transactions;

/** Deploy only into a local test copy of the WAR. Use a fresh test database. */
@WebServlet("/jpa-acceptance")
public class JpaAcceptanceServlet extends HttpServlet {
    private static final String LESSON_ID = "20000000-0000-0000-0000-000000000001";
    private static final String ATTEMPT_ID = "40000000-0000-0000-0000-000000000001";
    private static final LocalDateTime UTC_TIME = LocalDateTime.of(2026, 1, 3, 18, 30);
    private static final String TITLE = "Café practice";
    private static final String VIDEO = "https://www.youtube.com/watch?v=abcdefghijk";
    private final UserDB users = new UserDB();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DBUtil database = (DBUtil) getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        Transactions transactions = new Transactions(database);
        verifySavedFixture(transactions);
        verifyUpdatedAnswer(transactions);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println("JPA fixture, UTC time and resume verified.");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DBUtil database = (DBUtil) getServletContext().getAttribute(PersistenceListener.DATABASE_ATTRIBUTE);
        Transactions transactions = new Transactions(database);
        createFixture(transactions);
        verifyCrud(transactions);
        verifyConstraints(transactions);
        verifyAnswerWrites(transactions);
        verifySavedFixture(transactions);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println("JPA CRUD, UUID, relationships, constraints, rollback and resume verified.");
    }

    private void createFixture(Transactions transactions) {
        transactions.run(manager -> {
            User author = user("author@example.test");
            User learner = user("learner@example.test");
            users.insert(manager, author);
            users.insert(manager, learner);

            Lesson lesson = lesson(author, TITLE);
            lesson.setId(LESSON_ID);
            lesson.addSegment(segment(0, "Good morning. Welcome."));
            lesson.addSegment(segment(1, "One cup of tea."));
            lesson.addSegment(segment(2, "Thank you."));
            manager.persist(lesson);

            ListeningAttempt attempt = attempt(learner, lesson);
            attempt.setId(ATTEMPT_ID);
            attempt.setCurrentWordIndex(2);
            attempt.setCorrectWordCount(1);
            attempt.setRevealedWordCount(1);
            AttemptAnswer answer = attempt.addSegmentAnswer(lesson.getSegments().get(0));
            answer.openWord(0, "Good", AttemptAnswer.Source.CORRECT);
            answer.openWord(1, "morning.", AttemptAnswer.Source.HINT);
            manager.persist(attempt);
            manager.persist(attempt(learner, lesson));
            manager.persist(attempt(author, lesson));

            Pet pet = new Pet();
            pet.setName("Bee");
            pet.setUserId(learner.getId());
            manager.persist(pet);
            StudyStreak streak = new StudyStreak();
            streak.setUserId(learner.getId());
            streak.setShieldCount(2);
            streak.setLastStudyDate(LocalDate.of(2026, 1, 4));
            manager.persist(streak);
            VocabularyCard card = new VocabularyCard();
            card.setUserId(learner.getId());
            card.setWord("morning");
            card.setMeaning("Early part of the day");
            manager.persist(card);
            return null;
        });
    }

    private void verifyCrud(Transactions transactions) {
        User disposable = user("crud@example.test");
        EntityManager[] used = new EntityManager[1];
        transactions.run(manager -> {
            used[0] = manager;
            users.insert(manager, disposable);
            return null;
        });
        check(!used[0].isOpen(), "EntityManager still open after commit");
        disposable.setFullName("Updated fixture");
        transactions.run(manager -> {
            users.update(manager, disposable);
            return null;
        });
        transactions.run(manager -> {
            check(users.find(manager, disposable.getId()).orElseThrow().getFullName().equals("Updated fixture"), "merge/find failed");
            check(users.delete(manager, disposable.getId()), "remove failed");
            return null;
        });
        transactions.run(manager -> {
            check(users.findByEmail(manager, "CRUD@example.test").isEmpty(), "deleted user still exists");
            return null;
        });
    }

    private void verifyConstraints(Transactions transactions) {
        rejects(transactions, "23505", "users_email_ci_uq", manager -> {
            manager.find(Lesson.class, UUID.fromString(LESSON_ID)).setTitle("Rollback marker");
            manager.flush();
            users.insert(manager, user("AUTHOR@EXAMPLE.TEST"));
        });
        rejects(transactions, "23505", "segments_lesson_position_uq", manager -> {
            Lesson lesson = manager.find(Lesson.class, UUID.fromString(LESSON_ID));
            lesson.addSegment(segment(0, "Duplicate"));
        });
        rejects(transactions, "23505", null, manager -> {
            Pet pet = new Pet();
            pet.setName("Second pet");
            pet.setUserId(learner(manager).getId());
            manager.persist(pet);
        });
        rejects(transactions, "23505", null, manager -> {
            StudyStreak streak = new StudyStreak();
            streak.setUserId(learner(manager).getId());
            manager.persist(streak);
        });
        rejects(transactions, "23514", null, manager ->
            manager.find(StudyStreak.class, UUID.fromString(learner(manager).getId())).setShieldCount(3));
        rejects(transactions, "23514", null, manager ->
            manager.find(StudyStreak.class, UUID.fromString(learner(manager).getId())).setShieldCount(-1));
        rejects(transactions, "23503", null, manager ->
            manager.remove(manager.find(Lesson.class, UUID.fromString(LESSON_ID))));
        rejects(transactions, "23503", "answers_segment_lesson_fk", manager -> {
            User learner = learner(manager);
            Lesson other = lesson(learner, "Same video");
            other.addSegment(segment(0, "Other lesson"));
            manager.persist(other);
            manager.flush();
            UUID segmentId = UUID.fromString(other.getSegments().get(0).getId());
            // Bypass model validation to exercise the PostgreSQL composite FK itself.
            manager.createNativeQuery("insert into attempt_answers (attempt_id, segment_id, lesson_id, current_word_index, revealed_word_count) values (?1, ?2, ?3, 0, 0)")
                    .setParameter(1, UUID.fromString(ATTEMPT_ID)).setParameter(2, segmentId)
                    .setParameter(3, UUID.fromString(LESSON_ID)).executeUpdate();
        });
        rejects(transactions, "23503", "answers_attempt_lesson_fk", manager -> {
            Lesson other = lesson(learner(manager), "Second upload");
            other.addSegment(segment(0, "Other lesson"));
            manager.persist(other);
            manager.flush();
            manager.createNativeQuery("insert into attempt_answers (attempt_id, segment_id, lesson_id, current_word_index, revealed_word_count) values (?1, ?2, ?3, 0, 0)")
                    .setParameter(1, UUID.fromString(ATTEMPT_ID))
                    .setParameter(2, UUID.fromString(other.getSegments().get(0).getId()))
                    .setParameter(3, UUID.fromString(other.getId())).executeUpdate();
        });
        transactions.run(manager -> {
            Lesson unused = lesson(learner(manager), "Remove this unused lesson");
            unused.addSegment(segment(0, "Other lesson"));
            manager.persist(unused);
            manager.flush();
            UUID segmentId = UUID.fromString(unused.getSegments().get(0).getId());
            manager.remove(unused);
            manager.flush();
            manager.clear();
            check(manager.find(ListeningSegment.class, segmentId) == null, "Removing an unused lesson left segments");
            return null;
        });
    }

    private void verifySavedFixture(Transactions transactions) {
        transactions.run(manager -> {
            check(users.findByEmail(manager, " AUTHOR@example.test ").isPresent(), "parameterized user lookup failed");
            User learner = learner(manager);
            Lesson lesson = manager.find(Lesson.class, UUID.fromString(LESSON_ID));
            check(lesson.getTitle().equals(TITLE), "rollback failed or title changed");
            check(lesson.getCreatedAt().equals(UTC_TIME), "UTC round trip failed");
            check(lesson.getSegments().stream().map(ListeningSegment::getPosition).toList().equals(List.of(0, 1, 2)),
                    "segment order failed");
            check(lesson.getSegments().get(0).getStartSeconds() == 0.5, "millisecond mapping failed");
            List<ListeningAttempt> attempts = manager.createQuery(
                    "select a from ListeningAttempt a where a.lesson = :lesson", ListeningAttempt.class)
                    .setParameter("lesson", lesson).getResultList();
            check(attempts.size() == 3 && attempts.stream().filter(a -> a.getUser().getId().equals(learner.getId())).count() == 2,
                    "separate attempts or replay failed");
            ListeningAttempt attempt = manager.find(ListeningAttempt.class, UUID.fromString(ATTEMPT_ID));
            AttemptAnswer answer = attempt.getSegmentAnswers().get(0);
            check(attempt.getAnswers().equals(Arrays.asList("Good morning.", null, null)), "opened text/null slots failed");
            check(answer.getOpenedWords().get(0).getSource() == AttemptAnswer.Source.CORRECT
                    && answer.getOpenedWords().get(1).getSource() == AttemptAnswer.Source.HINT
                    && answer.getCurrentWordIndex() == 2 && answer.getRevealedWordCount() == 1
                    && attempt.getCurrentWordIndex() == 2 && attempt.getCorrectWordCount() == 1
                    && attempt.getRevealedWordCount() == 1 && attempt.getTotalWordCount() == 9, "word cursor or point data failed");
            return null;
        });
    }

    private void rejects(Transactions transactions, String state, String constraint, Consumer<EntityManager> write) {
        EntityManager[] used = new EntityManager[1];
        try {
            transactions.run(manager -> {
                used[0] = manager;
                write.accept(manager);
                manager.flush();
                return null;
            });
            throw new IllegalStateException("Expected PostgreSQL rejection " + state + " " + constraint);
        } catch (RuntimeException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && state.equals(violation.getSQLState())
                        && (constraint == null || constraint.equals(violation.getConstraintName()))) {
                    check(used[0] != null && !used[0].isOpen(), "EntityManager still open after rollback");
                    return;
                }
            }
            throw failure;
        }
    }

    private void verifyAnswerWrites(Transactions transactions) {
        transactions.run(manager -> {
            ListeningAttempt attempt = authorAttempt(manager);
            check(attempt.getAnswers().equals(Arrays.asList(null, null, null)), "new attempt has answers");
            ListeningSegment segment = attempt.getLesson().getSegments().get(0);
            AttemptAnswer answer = attempt.addSegmentAnswer(segment);
            manager.persist(answer);
            answer.openWord(0, "Good", AttemptAnswer.Source.CORRECT);
            attempt.setCurrentWordIndex(1);
            attempt.setCorrectWordCount(1);
            return null;
        });
        transactions.run(manager -> {
            ListeningAttempt attempt = authorAttempt(manager);
            check(attempt.getAnswers().get(0).equals("Good"), "new answer was not persisted");
            AttemptAnswer answer = attempt.getSegmentAnswers().get(0);
            answer.openWord(1, "morning.", AttemptAnswer.Source.HINT);
            attempt.setCurrentWordIndex(2);
            attempt.setRevealedWordCount(1);
            return null;
        });
        RuntimeException rollback = new IllegalStateException("Intentional answer rollback");
        try {
            transactions.run(manager -> {
                ListeningAttempt attempt = authorAttempt(manager);
                AttemptAnswer answer = attempt.getSegmentAnswers().get(0);
                answer.openWord(2, "Welcome.", AttemptAnswer.Source.CORRECT);
                attempt.setCurrentWordIndex(3);
                attempt.setCorrectWordCount(2);
                manager.flush();
                throw rollback;
            });
            throw new IllegalStateException("answer rollback was not exercised");
        } catch (RuntimeException failure) {
            if (failure != rollback) {
                throw failure;
            }
        }
        verifyUpdatedAnswer(transactions);
    }

    private void verifyUpdatedAnswer(Transactions transactions) {
        transactions.run(manager -> {
            ListeningAttempt attempt = authorAttempt(manager);
            check(attempt.getSegmentAnswers().size() == 1, "duplicate persisted segment answer");
            AttemptAnswer answer = attempt.getSegmentAnswers().get(0);
            check(attempt.getAnswers().equals(Arrays.asList("Good morning.", null, null)), "answer projection/reload failed");
            check(answer.getOpenedWords().size() == 2 && answer.getCurrentWordIndex() == 2
                    && answer.getRevealedWordCount() == 1 && attempt.getCurrentWordIndex() == 2
                    && attempt.getCorrectWordCount() == 1 && attempt.getRevealedWordCount() == 1,
                    "answer update or rollback failed");
            check(answer.getOpenedWords().get(0).getSource() == AttemptAnswer.Source.CORRECT
                    && answer.getOpenedWords().get(1).getSource() == AttemptAnswer.Source.HINT,
                    "answer sources did not persist");
            try {
                attempt.getAnswers().set(0, "Discarded edit");
                throw new IllegalStateException("answer projection must be read-only");
            } catch (UnsupportedOperationException expected) {
                // A display projection must not pretend to persist edits.
            }
            return null;
        });
    }

    private ListeningAttempt authorAttempt(EntityManager manager) {
        return manager.createQuery("select a from ListeningAttempt a where a.user.email = :email and a.lesson.id = :lesson", ListeningAttempt.class)
                .setParameter("email", "author@example.test")
                .setParameter("lesson", UUID.fromString(LESSON_ID))
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getSingleResult();
    }

    private User learner(EntityManager manager) {
        return users.findByEmail(manager, "learner@example.test").orElseThrow();
    }

    private static User user(String email) {
        User user = new User();
        user.setFullName("Fixture user");
        user.setEmail(email);
        user.setPasswordHash("FIXTURE_LOGIN_DISABLED");
        return user;
    }

    private static Lesson lesson(User author, String title) {
        Lesson lesson = new Lesson();
        lesson.setCreatedBy(author);
        lesson.setTitle(title);
        lesson.setYoutubeUrl(VIDEO);
        lesson.setTopic("English");
        lesson.setLevel("A1");
        lesson.setSubtitleFileName("fixture.srt");
        lesson.setDurationSeconds(12);
        lesson.setCreatedAt(UTC_TIME);
        return lesson;
    }

    private static ListeningSegment segment(int position, String transcript) {
        ListeningSegment segment = new ListeningSegment();
        segment.setPosition(position);
        segment.setStartSeconds(position * 3 + 0.5);
        segment.setEndSeconds(position * 3 + 2.5);
        segment.setTranscript(transcript);
        return segment;
    }

    private static ListeningAttempt attempt(User learner, Lesson lesson) {
        ListeningAttempt attempt = new ListeningAttempt();
        attempt.setUser(learner);
        attempt.setLesson(lesson);
        attempt.setStartedAt(UTC_TIME);
        attempt.setTotalWordCount(9);
        return attempt;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
