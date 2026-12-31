package vn.edu.hcmute.englishweb.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;
import vn.edu.hcmute.englishweb.business.*;
import vn.edu.hcmute.englishweb.data.DBUtil;

/** Optional local development fixtures, persisted atomically through JPA. */
public final class DevelopmentData {
    private DevelopmentData() { }

    public static void initialize(DBUtil database) {
        String enabled = System.getenv().getOrDefault("DB_SEED_DEMO", "false");
        if (!enabled.equals("true") && !enabled.equals("false")) {
            throw new IllegalStateException("DB_SEED_DEMO must be true or false");
        }
        if (!Boolean.parseBoolean(enabled)) {
            return;
        }
        boolean inserted = new Transactions(database).run(manager -> {
            for (String entity : List.of("User", "Lesson", "ListeningSegment", "ListeningAttempt",
                    "AttemptAnswer", "VocabularyCard", "Pet", "StudyStreak")) {
                if (manager.createQuery("select count(e) from " + entity + " e", Long.class)
                        .getSingleResult() != 0) {
                    return false;
                }
            }
            User author = user("81000000-0000-0000-0000-000000000001", "Demo Author", "demo.author@example.test");
            User learner = user("81000000-0000-0000-0000-000000000002", "Demo Learner", "demo.learner@example.test");
            manager.persist(author);
            manager.persist(learner);

            Lesson lesson = new Lesson();
            lesson.setId("82000000-0000-0000-0000-000000000001");
            lesson.setCreatedBy(author);
            lesson.setTitle("Demo - At the café");
            // Placeholder media; these fixtures exercise persistence, not a playable lesson.
            lesson.setYoutubeUrl("https://www.youtube.com/watch?v=abcdefghijk");
            lesson.setDurationSeconds(12);
            lesson.setTopic("Daily conversation");
            lesson.setLevel("A1");
            lesson.setSubtitleFileName("demo-cafe.srt");
            lesson.setCreatedAt(LocalDateTime.of(2026, 1, 3, 18, 30));
            List<String> lines = List.of("Good morning. Welcome.", "One cup of tea.", "Thank you.");
            for (int i = 0; i < lines.size(); i++) {
                ListeningSegment segment = new ListeningSegment();
                segment.setPosition(i);
                segment.setStartSeconds(i * 3 + 0.5);
                segment.setEndSeconds(i * 3 + 2.5);
                segment.setTranscript(lines.get(i));
                lesson.addSegment(segment);
            }
            manager.persist(lesson);

            ListeningAttempt attempt = attempt(learner, lesson);
            attempt.setId("84000000-0000-0000-0000-000000000001");
            attempt.setCurrentWordIndex(2);
            attempt.setCorrectWordCount(1);
            attempt.setRevealedWordCount(1);
            attempt.setStudySeconds(15);
            AttemptAnswer answer = attempt.addSegmentAnswer(lesson.getSegments().get(0));
            answer.openWord(0, "Good", AttemptAnswer.Source.CORRECT);
            answer.openWord(1, "morning.", AttemptAnswer.Source.HINT);
            manager.persist(attempt);
            manager.persist(attempt(learner, lesson));
            manager.persist(attempt(author, lesson));

            Pet pet = new Pet();
            pet.setUserId(learner.getId());
            pet.setName("Bee");
            manager.persist(pet);
            StudyStreak streak = new StudyStreak();
            streak.setUserId(learner.getId());
            streak.setCurrentStreak(1);
            streak.setLongestStreak(1);
            streak.setShieldCount(2);
            streak.setLastStudyDate(LocalDate.of(2026, 1, 4));
            streak.setLastProcessedDate(LocalDate.of(2026, 1, 4));
            manager.persist(streak);
            VocabularyCard card = new VocabularyCard();
            card.setUserId(learner.getId());
            card.setWord("morning");
            card.setMeaning("Buổi sáng");
            card.setExampleSentence("Good morning!");
            card.setNextReviewDate(LocalDate.of(2026, 1, 5));
            manager.persist(card);
            return true;
        });
        Logger.getLogger(DevelopmentData.class.getName()).info(inserted
                ? "Development demo data inserted into all 9 tables"
                : "Development demo data skipped: existing business data preserved");
    }

    private static User user(String id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash("DEMO_LOGIN_DISABLED");
        return user;
    }

    private static ListeningAttempt attempt(User user, Lesson lesson) {
        ListeningAttempt attempt = new ListeningAttempt();
        attempt.setUser(user);
        attempt.setLesson(lesson);
        attempt.setStartedAt(LocalDateTime.of(2026, 1, 3, 18, 30));
        attempt.setTotalWordCount(9);
        return attempt;
    }
}
