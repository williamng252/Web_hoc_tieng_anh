package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.Lesson;

/** JPA data access for community lessons. */
public class LessonDB {
    public void insert(EntityManager manager, Lesson lesson) {
        manager.persist(lesson);
    }

    public Optional<Lesson> find(EntityManager manager, String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(manager.find(Lesson.class, UUID.fromString(id)));
        } catch (IllegalArgumentException invalidUuid) {
            return Optional.empty();
        }
    }

    /**
     * Lấy danh sách bài nghe cộng đồng theo bộ lọc topic và level.
     * Chỉ JOIN FETCH createdBy để hiển thị tên người đăng; không load segments/transcript.
     */
    public List<Lesson> findCommunityLessons(EntityManager manager, String topic, String level) {
        StringBuilder jpql = new StringBuilder(
                "SELECT l FROM Lesson l JOIN FETCH l.createdBy u WHERE 1 = 1");

        boolean hasTopic = topic != null && !topic.isBlank();
        boolean hasLevel = level != null && !level.isBlank();

        if (hasTopic) {
            jpql.append(" AND LOWER(l.topic) = :topic");
        }
        if (hasLevel) {
            jpql.append(" AND UPPER(l.level) = :level");
        }
        jpql.append(" ORDER BY l.createdAt DESC");

        TypedQuery<Lesson> query = manager.createQuery(jpql.toString(), Lesson.class);
        if (hasTopic) {
            query.setParameter("topic", topic.strip().toLowerCase(Locale.ROOT));
        }
        if (hasLevel) {
            query.setParameter("level", level.strip().toUpperCase(Locale.ROOT));
        }
        return query.getResultList();
    }

    /**
     * Lấy danh sách chủ đề hiện có trong DB để đổ vào dropdown bộ lọc (không hardcode).
     */
    public List<String> findDistinctTopics(EntityManager manager) {
        return manager.createQuery(
                        "SELECT DISTINCT l.topic FROM Lesson l ORDER BY l.topic ASC", String.class)
                .getResultList();
    }

    /**
     * Lấy chi tiết 1 bài nghe kèm thông tin người đăng (không load transcript đáp án).
     */
    public Optional<Lesson> findDetailById(EntityManager manager, String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        UUID lessonId;
        try {
            lessonId = UUID.fromString(id.strip());
        } catch (IllegalArgumentException invalidUuid) {
            return Optional.empty();
        }
        List<Lesson> results = manager.createQuery(
                        "SELECT l FROM Lesson l JOIN FETCH l.createdBy WHERE l.id = :id", Lesson.class)
                .setParameter("id", lessonId)
                .getResultList();
        return results.stream().findFirst();
    }

    /**
     * Đếm số câu (segments) của bài nghe mà không trả về nội dung transcript đáp án.
     */
    public long countSegments(EntityManager manager, String id) {
        if (id == null || id.isBlank()) {
            return 0;
        }
        try {
            UUID lessonId = UUID.fromString(id.strip());
            return manager.createQuery(
                            "SELECT COUNT(s) FROM ListeningSegment s WHERE s.lesson.id = :id", Long.class)
                    .setParameter("id", lessonId)
                    .getSingleResult();
        } catch (IllegalArgumentException invalidUuid) {
            return 0;
        }
    }
}