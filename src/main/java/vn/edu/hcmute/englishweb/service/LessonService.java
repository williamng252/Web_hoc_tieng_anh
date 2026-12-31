package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.data.SegmentDB;
import vn.edu.hcmute.englishweb.util.ParsedSegment;
import vn.edu.hcmute.englishweb.util.SrtParser;
import vn.edu.hcmute.englishweb.util.YouTubeUrlParser;

/** Business rules for previewing and publishing one community lesson. */
public final class LessonService {
    public static final int MAX_TITLE_LENGTH = 120;
    public static final int MAX_TOPIC_LENGTH = 80;
    private static final Set<String> LEVELS = Set.of("A1", "A2", "B1", "B2", "C1", "C2");

    private final Transactions transactions;
    private final LessonDB lessons = new LessonDB();
    private final SegmentDB segments = new SegmentDB();
    private static final SrtParser SRT_PARSER = new SrtParser();
    private final SrtUploadStorage uploadStorage;

    public LessonService(DBUtil database, SrtUploadStorage uploadStorage) {
        this.transactions = new Transactions(database);
        this.uploadStorage = uploadStorage;
    }

    /** Validates the supplied media metadata and parses the SRT without network access. */
    public static LessonPreview preview(String youtubeUrl, byte[] srtContents) {
        String videoId = YouTubeUrlParser.parseVideoId(youtubeUrl);
        List<ParsedSegment> parsed = SRT_PARSER.parse(srtContents);
        long maximumEndMillis = parsed.stream().mapToLong(ParsedSegment::getEndMillis).max().orElseThrow();
        long duration = maximumEndMillis / 1_000L + (maximumEndMillis % 1_000L == 0 ? 0 : 1);
        if (duration < 1 || duration > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Thời lượng suy ra từ SRT vượt giới hạn hỗ trợ.");
        }
        return new LessonPreview(videoId, (int) duration, parsed);
    }

    /**
     * Creates Lesson and all ListeningSegment rows in one JPA transaction.
     * The owner is always loaded using the authenticated session ID.
     */
    public String create(String sessionUserId, String title, String youtubeUrl,
                         String topic, String level, byte[] srtContents) {
        String normalizedTitle = normalizeTitle(title);
        String normalizedTopic = normalizeTopic(topic);
        String normalizedLevel = normalizeLevel(level);
        LessonPreview preview = preview(youtubeUrl, srtContents);
        String storedFileName = UUID.randomUUID() + ".srt";

        java.nio.file.Path stagingFile;
        try {
            stagingFile = uploadStorage.stage(srtContents);
        } catch (IOException failure) {
            throw new UncheckedIOException("Không thể lưu tệp phụ đề.", failure);
        }
        try {
            return transactions.run(manager -> createInTransaction(manager, sessionUserId,
                    normalizedTitle, YouTubeUrlParser.toCanonicalWatchUrl(youtubeUrl),
                    normalizedTopic, normalizedLevel, preview, storedFileName,
                    stagingFile));
        } catch (RuntimeException | Error failure) {
            uploadStorage.deleteQuietly(publishedFilePath(storedFileName));
            throw failure;
        } finally {
            uploadStorage.deleteQuietly(stagingFile);
        }
    }

    private String createInTransaction(EntityManager manager, String sessionUserId,
                                       String title, String youtubeUrl, String topic, String level,
                                       LessonPreview preview, String storedFileName,
                                       java.nio.file.Path stagingFile) {
        UUID userId;
        try {
            userId = UUID.fromString(sessionUserId);
        } catch (RuntimeException invalidSession) {
            throw new IllegalStateException("Phiên đăng nhập không hợp lệ.");
        }
        User creator = manager.find(User.class, userId);
        if (creator == null) {
            throw new IllegalStateException("Không tìm thấy tài khoản đang đăng nhập.");
        }

        Lesson lesson = new Lesson();
        lesson.setCreatedBy(creator);
        lesson.setTitle(title);
        lesson.setYoutubeUrl(youtubeUrl);
        lesson.setDurationSeconds(preview.getDurationSeconds());
        lesson.setTopic(topic);
        lesson.setLevel(level);
        lesson.setSubtitleFileName(storedFileName);
        lessons.insert(manager, lesson);
        for (ParsedSegment parsed : preview.getSegments()) {
            ListeningSegment segment = new ListeningSegment();
            segment.setPosition(parsed.getPosition());
            segment.setStartSeconds(parsed.getStartSeconds());
            segment.setEndSeconds(parsed.getEndSeconds());
            segment.setTranscript(parsed.getTranscript());
            lesson.addSegment(segment);
            segments.insert(manager, segment);
        }
        try {
            uploadStorage.publish(stagingFile, storedFileName);
        } catch (IOException failure) {
            throw new UncheckedIOException("Không thể hoàn tất lưu tệp phụ đề.", failure);
        }
        return lesson.getId();
    }

    private java.nio.file.Path publishedFilePath(String storedFileName) {
        return uploadStorage.getDirectory().resolve(storedFileName);
    }

    public static String normalizeTitle(String title) {
        String value = normalizeText(title, "Vui lòng nhập tên bài nghe.", MAX_TITLE_LENGTH,
                "Tên bài nghe không được vượt quá 120 ký tự.");
        return value;
    }

    public static String normalizeTopic(String topic) {
        return normalizeText(topic, "Vui lòng chọn chủ đề.", MAX_TOPIC_LENGTH,
                "Chủ đề không được vượt quá 80 ký tự.");
    }

    public static String normalizeLevel(String level) {
        if (level == null || !LEVELS.contains(level.strip().toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Vui lòng chọn trình độ từ A1 đến C2.");
        }
        return level.strip().toUpperCase(Locale.ROOT);
    }

    private static String normalizeText(String input, String missingMessage, int maxLength,
                                        String tooLongMessage) {
        if (input == null || input.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(missingMessage);
        }
        String value = input.strip();
        if (value.isBlank()) {
            throw new IllegalArgumentException(missingMessage);
        }
        if (value.codePointCount(0, value.length()) > maxLength) {
            throw new IllegalArgumentException(tooLongMessage);
        }
        return value;
    }
}
