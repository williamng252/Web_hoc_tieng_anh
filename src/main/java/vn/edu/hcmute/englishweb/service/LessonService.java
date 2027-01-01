package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import vn.edu.hcmute.englishweb.business.Lesson;
import vn.edu.hcmute.englishweb.business.ListeningSegment;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.LessonDB;
import vn.edu.hcmute.englishweb.data.SegmentDB;
import vn.edu.hcmute.englishweb.util.ParsedSegment;
import vn.edu.hcmute.englishweb.util.SrtParser;
import vn.edu.hcmute.englishweb.util.YouTubeUrlParser;

/** Publishing and owner/admin management of community lessons. */
public final class LessonService {
    public static final int MY_LESSONS_PAGE_SIZE = 20;
    private static final Logger LOG = Logger.getLogger(LessonService.class.getName());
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

    /** Even an admin's "My lessons" list contains only that account's own posts. */
    public MyLessonsPage listMine(String sessionUserId, int requestedPage) {
        return transactions.run(manager -> {
            User actor = requireActor(manager, sessionUserId);
            UUID creator = UUID.fromString(actor.getId());
            long total = lessons.countByCreator(manager, creator);
            int pages = (int) Math.max(1, Math.min(Integer.MAX_VALUE / MY_LESSONS_PAGE_SIZE,
                    (total + MY_LESSONS_PAGE_SIZE - 1) / MY_LESSONS_PAGE_SIZE));
            int page = Math.max(1, Math.min(requestedPage, pages));
            List<Lesson> owned = lessons.findByCreator(manager, creator,
                    (page - 1) * MY_LESSONS_PAGE_SIZE, MY_LESSONS_PAGE_SIZE);
            Map<UUID, Long> attempts = lessons.attemptCounts(manager,
                    owned.stream().map(item -> UUID.fromString(item.getId())).toList());
            List<ManagedLesson> views = new ArrayList<>();
            for (Lesson lesson : owned) {
                views.add(toManagedView(lesson, attempts.getOrDefault(UUID.fromString(lesson.getId()), 0L)));
            }
            return new MyLessonsPage(views, page, pages, total);
        });
    }

    public ManagedLesson getForManagement(String sessionUserId, String lessonId) {
        UUID id = lessonUuid(lessonId);
        return transactions.run(manager -> {
            User actor = requireActor(manager, sessionUserId);
            Lesson lesson = lessons.find(manager, id.toString()).orElseThrow(LessonService::missingLesson);
            requireOwnerOrAdmin(actor, lesson);
            return toManagedView(lesson, lessons.countAttempts(manager, id));
        });
    }

    /** Null youtubeUrl / null replacementSrt mean "keep current media", never "clear". */
    public LessonMutationResult update(String sessionUserId, String lessonId, String title,
                                       String topic, String level, String youtubeUrl, byte[] replacementSrt) {
        UUID id = lessonUuid(lessonId);
        FileChange files = new FileChange();
        try {
            transactions.run(manager -> {
                User actor = requireActor(manager, sessionUserId);
                Lesson lesson = lessons.findForUpdate(manager, id).orElseThrow(LessonService::missingLesson);
                requireOwnerOrAdmin(actor, lesson);
                boolean changesVideo = youtubeUrl != null && !youtubeUrl.equals(lesson.getYoutubeUrl());
                // The lesson row lock also serializes FK inserts of new attempts on PostgreSQL.
                if ((changesVideo || replacementSrt != null) && lessons.countAttempts(manager, id) > 0) {
                    throw new LessonManagementException(409, "LESSON_HAS_ATTEMPTS",
                            "Bài đã có lượt luyện. Chỉ được sửa tiêu đề, chủ đề và trình độ.");
                }
                String normalizedTitle = normalizeTitle(title);
                String normalizedTopic = normalizeTopic(topic);
                String normalizedLevel = normalizeLevel(level);
                String nextVideo = changesVideo
                        ? YouTubeUrlParser.toCanonicalWatchUrl(youtubeUrl) : lesson.getYoutubeUrl();
                if (replacementSrt != null) {
                    LessonPreview replacement = preview(nextVideo, replacementSrt);
                    files.oldName = lesson.getSubtitleFileName();
                    String newName = UUID.randomUUID() + ".srt";
                    try {
                        files.staged = uploadStorage.stage(replacementSrt);
                        files.published = uploadStorage.publish(files.staged, newName);
                    } catch (IOException failure) {
                        throw new UncheckedIOException("Không thể lưu tệp SRT thay thế.", failure);
                    }
                    // Delete old positions first to avoid the unique (lesson_id, position) constraint.
                    lesson.getSegments().clear();
                    manager.flush();
                    for (ParsedSegment parsed : replacement.getSegments()) {
                        ListeningSegment segment = new ListeningSegment();
                        segment.setPosition(parsed.getPosition());
                        segment.setStartSeconds(parsed.getStartSeconds());
                        segment.setEndSeconds(parsed.getEndSeconds());
                        segment.setTranscript(parsed.getTranscript());
                        lesson.addSegment(segment);
                        segments.insert(manager, segment);
                    }
                    lesson.setSubtitleFileName(newName);
                    lesson.setDurationSeconds(replacement.getDurationSeconds());
                }
                lesson.setTitle(normalizedTitle);
                lesson.setTopic(normalizedTopic);
                lesson.setLevel(normalizedLevel);
                lesson.setYoutubeUrl(nextVideo);
                return null;
            });
        } catch (RuntimeException | Error failure) {
            // The old source has never been touched: a rollback keeps the previous lesson usable.
            uploadStorage.deleteQuietly(files.published);
            throw failure;
        } finally {
            uploadStorage.deleteQuietly(files.staged);
        }
        return new LessonMutationResult(!cleanupAfterCommit(files.oldName));
    }

    public LessonMutationResult delete(String sessionUserId, String lessonId) {
        UUID id = lessonUuid(lessonId);
        String oldName = transactions.run(manager -> {
            User actor = requireActor(manager, sessionUserId);
            Lesson lesson = lessons.findForUpdate(manager, id).orElseThrow(LessonService::missingLesson);
            requireOwnerOrAdmin(actor, lesson);
            if (lessons.countAttempts(manager, id) > 0) {
                throw new LessonManagementException(409, "LESSON_HAS_ATTEMPTS",
                        "Không thể xóa bài đã có lượt luyện vì cần giữ nguyên lịch sử học tập.");
            }
            String name = lesson.getSubtitleFileName();
            // Existing mapping removes only this lesson's segments; attempts have restrictive FKs.
            lessons.delete(manager, lesson);
            return name;
        });
        return new LessonMutationResult(!cleanupAfterCommit(oldName));
    }

    private boolean cleanupAfterCommit(String oldName) {
        if (oldName == null) return true;
        try {
            // Protect an existing reference, including legacy data that shares a source filename.
            boolean referenced = transactions.run(manager -> lessons.countBySubtitleFileName(manager, oldName) > 0);
            if (!referenced) uploadStorage.deleteManaged(oldName);
            return true;
        } catch (RuntimeException | IOException failure) {
            // A committed mutation is still successful. Never claim that DB changes rolled back.
            LOG.log(Level.WARNING, "Lesson committed; private SRT cleanup pending for " + oldName, failure);
            return false;
        }
    }

    private static User requireActor(EntityManager manager, String sessionUserId) {
        UUID id;
        try { id = UUID.fromString(sessionUserId); }
        catch (RuntimeException invalid) {
            throw new LessonManagementException(401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        }
        User actor = manager.find(User.class, id);
        if (actor == null) throw new LessonManagementException(401, "LOGIN_REQUIRED", "Vui lòng đăng nhập lại.");
        return actor;
    }

    private static void requireOwnerOrAdmin(User actor, Lesson lesson) {
        if (!actor.getId().equals(lesson.getCreatedBy().getId()) && !"ADMIN".equals(actor.getRole())) {
            throw new LessonManagementException(403, "LESSON_FORBIDDEN", "Bạn không có quyền sửa hoặc xóa bài nghe này.");
        }
    }

    private static UUID lessonUuid(String lessonId) {
        try {
            UUID id = UUID.fromString(lessonId);
            if (!id.toString().equalsIgnoreCase(lessonId)) throw new IllegalArgumentException();
            return id;
        } catch (RuntimeException invalid) {
            throw new LessonManagementException(400, "INVALID_LESSON_ID", "Mã bài nghe không hợp lệ.");
        }
    }

    private static LessonManagementException missingLesson() {
        return new LessonManagementException(404, "LESSON_NOT_FOUND", "Bài nghe không còn tồn tại.");
    }

    private static ManagedLesson toManagedView(Lesson lesson, long attempts) {
        return new ManagedLesson(lesson.getId(), lesson.getTitle(), lesson.getYoutubeUrl(), lesson.getTopic(),
                lesson.getLevel(), lesson.getDurationSeconds(), lesson.getCreatedAt(), attempts);
    }

    private static final class FileChange {
        Path staged;
        Path published;
        String oldName;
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
