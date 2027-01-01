package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.hcmute.englishweb.business.*;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;

/** Creates/deletes only its own fixtures; never resets a shared local schema. */
@EnabledIfEnvironmentVariable(named = "LESSON_DB_TESTS", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LessonManagementDatabaseTest {
    private static final String VIDEO = "https://www.youtube.com/watch?v=abcDEF12345";
    private static final byte[] SRT = bytes("1\n00:00:00,000 --> 00:00:01,000\nOriginal words.\n\n2\n00:00:01,000 --> 00:00:02,500\nSecond sentence.\n");
    private static final byte[] REPLACEMENT = bytes("1\n00:00:00,000 --> 00:00:05,200\nReplacement sentence.\n");
    @TempDir Path temporary;
    private DBUtil database;
    private Transactions transactions;
    private LessonService service;
    private SrtUploadStorage storage;
    private String owner, stranger, admin;
    private final List<String> lessonIds = new ArrayList<>();
    private final List<String> userIds = new ArrayList<>();

    @BeforeAll void connect() { database = DBUtil.start(); transactions = new Transactions(database); }
    @AfterAll void disconnect() { if (database != null) database.close(); }

    @BeforeEach void prepare() throws IOException {
        Path area = Files.createTempDirectory(temporary, "case-");
        Path publicRoot = Files.createDirectory(area.resolve("web"));
        storage = SrtUploadStorage.forDirectory(area.resolve("private"), publicRoot.toString());
        service = new LessonService(database, storage);
        owner = addUser("USER"); stranger = addUser("USER"); admin = addUser("ADMIN");
    }

    @AfterEach void cleanup() {
        transactions.run(manager -> {
            for (String id : lessonIds) {
                // Fixture teardown only: clear children before attempts, without cascading persist
                // back through a managed bidirectional answer collection.
                manager.createNativeQuery("delete from attempt_answer_words where attempt_id in "
                        + "(select id from listening_attempts where lesson_id = :id)")
                        .setParameter("id", UUID.fromString(id)).executeUpdate();
                manager.createQuery("delete from AttemptAnswer a where a.attempt.id in "
                        + "(select t.id from ListeningAttempt t where t.lesson.id = :id)")
                        .setParameter("id", UUID.fromString(id)).executeUpdate();
                manager.createQuery("delete from ListeningAttempt a where a.lesson.id = :id")
                        .setParameter("id", UUID.fromString(id)).executeUpdate();
                Lesson lesson = manager.find(Lesson.class, UUID.fromString(id));
                if (lesson != null) manager.remove(lesson);
                manager.flush();
            }
            manager.flush();
            for (String id : userIds) {
                User user = manager.find(User.class, UUID.fromString(id));
                if (user != null) manager.remove(user);
            }
            return null;
        });
        lessonIds.clear(); userIds.clear();
    }

    @Test void filtersMineAndChecksOwnerOrDatabaseAdminEvenForDirectIds() {
        String mine = addLesson(owner);
        String theirs = addLesson(stranger);
        assertEquals(List.of(mine), service.listMine(owner, 1).getLessons().stream().map(ManagedLesson::getId).toList());
        assertTrue(service.listMine(admin, 1).getLessons().isEmpty());
        assertFailure(403, () -> service.getForManagement(owner, theirs));
        assertFailure(403, () -> service.update(stranger, mine, "Hacked", "Travel", "A1", null, null));
        assertFailure(403, () -> service.delete(stranger, mine));
        assertFailure(400, () -> service.getForManagement(owner, "not-a-uuid"));
        assertFailure(404, () -> service.getForManagement(owner, UUID.randomUUID().toString()));
        assertFailure(401, () -> service.listMine(UUID.randomUUID().toString(), 1));
        service.update(admin, mine, "Admin permitted edit", "Travel", "B1", null, null);
        assertEquals("Admin permitted edit", service.getForManagement(owner, mine).getTitle());
        transactions.run(manager -> { manager.find(User.class, UUID.fromString(admin)).setRole("USER"); return null; });
        assertFailure(403, () -> service.delete(admin, mine));
    }

    @Test void preservesAttemptsAnswersMediaAndFilesWhenLessonHasHistory() throws IOException {
        String id = addLesson(owner);
        addAttempt(id);
        String before = historySnapshot(id);
        String file = filename(id);
        byte[] originalFile = Files.readAllBytes(storage.getDirectory().resolve(file));
        assertTrue(service.getForManagement(owner, id).isHistoryProtected());
        service.update(owner, id, "Tên bài mới", "Giáo dục", "b2", null, null);
        assertEquals("Tên bài mới", service.getForManagement(owner, id).getTitle());
        assertEquals(before, historySnapshot(id));
        assertFailure(409, () -> service.update(owner, id, "Title", "Topic", "A1", VIDEO, REPLACEMENT));
        assertFailure(409, () -> service.update(admin, id, "Title", "Topic", "A1", "https://youtu.be/zyxWVU98765", null));
        assertFailure(409, () -> service.delete(owner, id));
        assertFailure(409, () -> service.delete(admin, id));
        assertEquals(before, historySnapshot(id));
        assertArrayEquals(originalFile, Files.readAllBytes(storage.getDirectory().resolve(file)));
    }

    @Test void replacesSrtOnlyWithoutHistoryAndCleansOnlyTheOldUnreferencedSource() throws IOException {
        String id = addLesson(owner);
        String otherId = addLesson(stranger);
        String oldFile = filename(id);
        String otherFile = filename(otherId);
        String beforeOwner = transactions.run(manager -> manager.find(Lesson.class, UUID.fromString(id)).getCreatedBy().getId());
        var result = service.update(owner, id, "Updated", "Travel", "A2", "https://youtu.be/zyxWVU98765", REPLACEMENT);
        assertFalse(result.cleanupPending());
        assertFalse(Files.exists(storage.getDirectory().resolve(oldFile)));
        assertTrue(Files.exists(storage.getDirectory().resolve(otherFile)));
        assertArrayEquals(REPLACEMENT, Files.readAllBytes(storage.getDirectory().resolve(filename(id))));
        transactions.run(manager -> {
            Lesson stored = manager.find(Lesson.class, UUID.fromString(id));
            assertEquals(beforeOwner, stored.getCreatedBy().getId());
            assertEquals("https://www.youtube.com/watch?v=zyxWVU98765", stored.getYoutubeUrl());
            assertEquals(6, stored.getDurationSeconds());
            assertEquals(1, stored.getSegments().size());
            assertEquals(0, stored.getSegments().get(0).getPosition());
            assertEquals("Replacement sentence.", stored.getSegments().get(0).getTranscript());
            return null;
        });
    }

    @Test void rollsBackDatabaseAndNewFileWhenPersistenceFailsAfterPublishing() throws IOException {
        String id = addLesson(owner);
        String before = historySnapshot(id);
        String oldFile = filename(id);
        long beforeFiles;
        try (var paths = Files.list(storage.getDirectory())) { beforeFiles = paths.count(); }
        // PostgreSQL rejects NUL in text. Parsing accepts these bytes, so failure occurs after publish.
        byte[] invalidDatabaseText = bytes("1\n00:00:00,000 --> 00:00:01,000\nBad\u0000text\n");
        assertThrows(RuntimeException.class, () -> service.update(owner, id, "Must roll back", "Travel", "A1", VIDEO, invalidDatabaseText));
        assertEquals(before, historySnapshot(id));
        assertEquals(oldFile, filename(id));
        assertArrayEquals(SRT, Files.readAllBytes(storage.getDirectory().resolve(oldFile)));
        try (var paths = Files.list(storage.getDirectory())) { assertEquals(beforeFiles, paths.count()); }
    }

    @Test void invalidInputDoesNotChangeDatabaseOrSourceAndTitleOnlyEditKeepsSegments() throws IOException {
        String id = addLesson(owner);
        String before = historySnapshot(id);
        assertThrows(IllegalArgumentException.class, () -> service.update(owner, id, " ", "Travel", "A1", null, null));
        assertThrows(IllegalArgumentException.class, () -> service.update(owner, id, "Title", "Travel", "A1", VIDEO, bytes("bad SRT")));
        assertEquals(before, historySnapshot(id));
        String oldFile = filename(id);
        service.update(owner, id, "Only title", "Travel", "A1", null, null);
        assertEquals(before, historySnapshot(id));
        assertEquals(oldFile, filename(id));
        assertArrayEquals(SRT, Files.readAllBytes(storage.getDirectory().resolve(oldFile)));
    }

    @Test void deleteRemovesOnlyTargetLessonSegmentsAndSourceAndAdminCanDeleteUnusedLesson() {
        String first = addLesson(owner);
        String untouched = addLesson(stranger);
        String firstFile = filename(first);
        String untouchedFile = filename(untouched);
        assertFalse(service.delete(owner, first).cleanupPending());
        assertFalse(Files.exists(storage.getDirectory().resolve(firstFile)));
        assertTrue(Files.exists(storage.getDirectory().resolve(untouchedFile)));
        assertEquals(untouched, service.getForManagement(stranger, untouched).getId());
        transactions.run(manager -> {
            assertNull(manager.find(Lesson.class, UUID.fromString(first)));
            assertEquals(0L, manager.createQuery("select count(s) from ListeningSegment s where s.lesson.id = :id", Long.class)
                    .setParameter("id", UUID.fromString(first)).getSingleResult());
            return null;
        });
        assertFalse(service.delete(admin, untouched).cleanupPending());
        assertFalse(Files.exists(storage.getDirectory().resolve(untouchedFile)));
    }

    @Test void cleanupFailureReportsCommittedResultAndDoesNotDeleteOtherFiles() throws IOException {
        String id = addLesson(owner);
        Path old = storage.getDirectory().resolve(filename(id));
        Files.delete(old);
        Files.createDirectory(old);
        Files.writeString(old.resolve("do-not-delete.txt"), "unrelated");
        assertTrue(service.delete(owner, id).cleanupPending());
        assertTrue(Files.exists(old.resolve("do-not-delete.txt")));
        assertFailure(404, () -> service.getForManagement(owner, id));
    }

    @Test void staleEditCannotReplaceMediaAfterANewAttemptAppears() {
        String id = addLesson(owner);
        assertFalse(service.getForManagement(owner, id).isHistoryProtected());
        addAttempt(id);
        assertFailure(409, () -> service.update(owner, id, "Stale form", "Travel", "A1", VIDEO, REPLACEMENT));
    }

    @Test void paginationStaysBoundedAndNeverIncludesAnotherCreatorsLesson() {
        for (int i = 0; i < 21; i++) addLesson(owner);
        addLesson(stranger);
        MyLessonsPage first = service.listMine(owner, 1);
        MyLessonsPage second = service.listMine(owner, 2);
        assertEquals(21, first.getTotalElements());
        assertEquals(20, first.getLessons().size());
        assertTrue(first.isHasNext());
        assertEquals(1, second.getLessons().size());
        assertFalse(second.isHasNext());
        assertEquals(2, service.listMine(owner, Integer.MAX_VALUE).getNumber());
        assertFalse(first.getLessons().stream().map(ManagedLesson::getId).toList().contains(second.getLessons().get(0).getId()));
    }

    @Test @Timeout(20)
    void postgresForeignKeyInsertWaitsForTheLessonManagementRowLock() throws Exception {
        String id = addLesson(owner);
        AtomicInteger writerPid = new AtomicInteger();
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch inserting = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var holder = executor.submit(() -> transactions.run(manager -> {
                new LessonDB().findForUpdate(manager, UUID.fromString(id)).orElseThrow();
                locked.countDown();
                await(release);
                return null;
            }));
            assertTrue(locked.await(5, TimeUnit.SECONDS));
            var writer = executor.submit(() -> transactions.run(manager -> {
                writerPid.set(((Number) manager.createNativeQuery("select pg_backend_pid()").getSingleResult()).intValue());
                ListeningAttempt attempt = new ListeningAttempt();
                attempt.setUser(manager.find(User.class, UUID.fromString(stranger)));
                attempt.setLesson(manager.find(Lesson.class, UUID.fromString(id)));
                attempt.setTotalWordCount(4);
                manager.persist(attempt);
                inserting.countDown();
                manager.flush();
                return null;
            }));
            assertTrue(inserting.await(5, TimeUnit.SECONDS));
            boolean waiting = false;
            for (int retry = 0; retry < 30 && !waiting; retry++) {
                waiting = transactions.run(manager -> ((Number) manager.createNativeQuery(
                        "select count(*) from pg_stat_activity where pid = :pid and wait_event_type = 'Lock'")
                        .setParameter("pid", writerPid.get()).getSingleResult()).longValue() > 0);
                if (!waiting) Thread.sleep(50);
            }
            if (!waiting && writer.isDone()) writer.get();
            assertTrue(waiting, "A new attempt must wait for the lesson lock; writerDone=" + writer.isDone());
            release.countDown();
            holder.get(5, TimeUnit.SECONDS);
            writer.get(5, TimeUnit.SECONDS);
            assertFailure(409, () -> service.update(owner, id, "Title", "Travel", "A1", VIDEO, REPLACEMENT));
        } finally {
            release.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(8, TimeUnit.SECONDS));
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(8, TimeUnit.SECONDS)) throw new AssertionError("Timed out waiting for test lock release");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        }
    }

    @Test void practiceCreatesSeparateAttemptsAndRejectsPunctuationOnlyLessons() {
        String lessonId = addLesson(owner);
        PracticeService practice = new PracticeService(database);
        var first = practice.start(owner, lessonId);
        var replay = practice.start(owner, lessonId);
        var otherUser = practice.start(stranger, lessonId);
        assertNotEquals(first.attemptId(), replay.attemptId());
        assertNotEquals(first.attemptId(), otherUser.attemptId());
        assertEquals(4, first.totalWordCount());
        transactions.run(manager -> {
            assertEquals(owner, manager.find(ListeningAttempt.class,
                    UUID.fromString(first.attemptId())).getUser().getId());
            assertEquals(stranger, manager.find(ListeningAttempt.class,
                    UUID.fromString(otherUser.attemptId())).getUser().getId());
            return null;
        });

        var missing = assertThrows(PracticeService.PracticeFailure.class,
                () -> practice.start(owner, UUID.randomUUID().toString()));
        assertEquals(404, missing.status());

        byte[] punctuation = bytes("1\n00:00:00,000 --> 00:00:02,000\n... !\n");
        String noWords = service.create(owner, "Punctuation only", VIDEO, "Travel", "A1", punctuation);
        lessonIds.add(noWords);
        var empty = assertThrows(PracticeService.PracticeFailure.class, () -> practice.start(owner, noWords));
        assertEquals("NO_PRACTICE_WORDS", empty.code());
        assertEquals(0L, transactions.run(manager ->
                new LessonDB().countAttempts(manager, UUID.fromString(noWords))).longValue());
    }

    @Test void practiceAnswersLockTheCursorAndPersistHintsAcrossSessions() throws Exception {
        byte[] withGap = bytes("1\n00:00:00,000 --> 00:00:01,000\nOriginal words.\n\n"
                + "2\n00:00:01,000 --> 00:00:02,000\n...\n\n"
                + "3\n00:00:02,000 --> 00:00:03,000\nSecond sentence.\n");
        String lessonId = service.create(owner, "Practice with a gap", VIDEO, "Travel", "A1", withGap);
        lessonIds.add(lessonId);
        PracticeService practice = new PracticeService(database);
        var start = practice.start(owner, lessonId);
        String first = start.segments().get(0).id();
        String second = start.segments().get(1).id();
        String attempt = start.attemptId();
        var other = practice.start(stranger, addLesson(stranger));

        assertEquals(404, assertThrows(PracticeService.PracticeFailure.class,
                () -> practice.submit(stranger, attempt, first, 0, PracticeService.Action.WORD, null)).status());
        assertEquals(400, assertThrows(PracticeService.PracticeFailure.class,
                () -> practice.submit(owner, attempt, other.segments().get(0).id(), 0,
                        PracticeService.Action.WORD, null)).status());

        var wrong = practice.submit(owner, attempt, first, 0, PracticeService.Action.ANSWER, "different");
        assertEquals(Boolean.FALSE, wrong.correct());
        assertEquals(0, wrong.currentWordIndex());
        assertEquals(start.maskedWords(), wrong.maskedWords());

        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch startTogether = new CountDownLatch(1);
        try {
            java.util.concurrent.Callable<vn.edu.hcmute.englishweb.dto.PracticeProgress> answer = () -> {
                ready.countDown();
                if (!startTogether.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test start timed out");
                return practice.submit(owner, attempt, first, 0, PracticeService.Action.ANSWER, "original!");
            };
            var left = pool.submit(answer);
            var right = pool.submit(answer);
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            startTogether.countDown();
            var results = List.of(left.get(10, TimeUnit.SECONDS), right.get(10, TimeUnit.SECONDS));
            assertEquals(List.of(200, 409), results.stream().map(r -> r.status()).sorted().toList());
            for (var result : results) {
                assertEquals(1, result.correctWordCount());
                assertEquals(List.of("Original", "*****"), result.maskedWords());
            }
        } finally {
            pool.shutdownNow();
        }

        var early = practice.submit(owner, attempt, second, 0, PracticeService.Action.BATCH, "second incorrect");
        assertEquals(1, early.currentSegmentIndex());
        assertEquals(1, early.currentWordIndex());
        assertFalse(early.correct());
        assertEquals(List.of("Second", "********"), early.maskedWords());
        assertEquals(2, early.correctWordCount());
        assertEquals(List.of("CORRECT", "HIDDEN"), early.wordStates());

        var resumed = practice.readSegment(owner, attempt, first);
        assertEquals(List.of("Original", "*****"), resumed.maskedWords());
        assertEquals(1, resumed.currentWordIndex());

        var next = practice.submit(owner, attempt, first, 1, PracticeService.Action.WORD, null);
        assertEquals(List.of("Original", "words."), next.maskedWords());
        assertEquals(0, next.currentSegmentIndex());
        assertTrue(next.segmentCompleted());
        assertEquals(List.of(first), next.completedSegmentIds());
        assertEquals(1, next.revealedWordCount());
        assertEquals(409, practice.submit(owner, attempt, first, 1, PracticeService.Action.WORD, null).status());

        var last = practice.submit(owner, attempt, second, 1, PracticeService.Action.SEGMENT, null);
        assertTrue(last.segmentCompleted());
        assertEquals(List.of("Second", "sentence."), last.maskedWords());
        assertEquals(2, last.revealedWordCount());
        assertEquals(2, last.correctWordCount());
        assertEquals(List.of(first, second), last.completedSegmentIds());

        try (DBUtil reconnected = DBUtil.start()) {
            var stale = new PracticeService(reconnected)
                    .submit(owner, attempt, second, 0, PracticeService.Action.SEGMENT, null);
            assertEquals(409, stale.status());
            assertEquals(last.maskedWords(), stale.maskedWords());
            assertEquals(2, stale.revealedWordCount());
            new Transactions(reconnected).run(manager -> {
                ListeningAttempt stored = manager.find(ListeningAttempt.class, UUID.fromString(attempt));
                assertEquals(2, stored.getSegmentAnswers().size());
                var saved = stored.getSegmentAnswers().stream()
                        .filter(segment -> segment.getSegment().getId().equals(first)).findFirst().orElseThrow();
                assertEquals(AttemptAnswer.Source.CORRECT, saved.getOpenedWords().get(0).getSource());
                assertEquals(AttemptAnswer.Source.HINT, saved.getOpenedWords().get(1).getSource());
                return null;
            });
        }
    }

    private String addUser(String role) {
        String id = UUID.randomUUID().toString(); userIds.add(id);
        transactions.run(manager -> {
            User user = new User(); user.setId(id); user.setFullName("LESS04 test");
            user.setEmail("less04-" + id + "@example.test"); user.setPasswordHash("LESS04_TEST_ONLY"); user.setRole(role);
            manager.persist(user); return null;
        });
        return id;
    }

    private String addLesson(String creator) {
        String id = service.create(creator, "Lesson " + UUID.randomUUID(), VIDEO, "Travel", "A1", SRT);
        lessonIds.add(id); return id;
    }

    private void addAttempt(String id) {
        transactions.run(manager -> {
            Lesson lesson = manager.find(Lesson.class, UUID.fromString(id));
            ListeningAttempt attempt = new ListeningAttempt();
            attempt.setUser(manager.find(User.class, UUID.fromString(stranger)));
            attempt.setLesson(lesson); attempt.setTotalWordCount(4); attempt.setCorrectWordCount(1);
            attempt.setCurrentWordIndex(1); attempt.setStudySeconds(7);
            manager.persist(attempt);
            AttemptAnswer answer = attempt.addSegmentAnswer(lesson.getSegments().get(0));
            answer.openWord(0, "Original", AttemptAnswer.Source.CORRECT);
            manager.persist(answer); return null;
        });
    }

    private String filename(String id) {
        return transactions.run(manager -> manager.find(Lesson.class, UUID.fromString(id)).getSubtitleFileName());
    }

    private String historySnapshot(String id) {
        return transactions.run(manager -> {
            Lesson lesson = manager.find(Lesson.class, UUID.fromString(id));
            StringBuilder text = new StringBuilder(lesson.getYoutubeUrl()).append('|').append(lesson.getDurationSeconds());
            for (ListeningSegment segment : lesson.getSegments()) {
                text.append('|').append(segment.getId()).append(':').append(segment.getPosition()).append(':')
                    .append(segment.getStartSeconds()).append(':').append(segment.getEndSeconds()).append(':').append(segment.getTranscript());
            }
            var attempts = manager.createQuery("select a from ListeningAttempt a where a.lesson.id = :id order by a.id", ListeningAttempt.class)
                    .setParameter("id", UUID.fromString(id)).getResultList();
            for (ListeningAttempt attempt : attempts) {
                text.append('|').append(attempt.getId()).append(':').append(attempt.getCorrectWordCount()).append(':')
                    .append(attempt.getTotalWordCount()).append(':').append(attempt.getCurrentWordIndex()).append(':')
                    .append(attempt.getStudySeconds()).append(':').append(attempt.getAnswers());
            }
            return text.toString();
        });
    }

    private static void assertFailure(int status, org.junit.jupiter.api.function.Executable work) {
        assertEquals(status, assertThrows(LessonManagementException.class, work).getStatus());
    }
    private static byte[] bytes(String text) { return text.getBytes(StandardCharsets.UTF_8); }
}
