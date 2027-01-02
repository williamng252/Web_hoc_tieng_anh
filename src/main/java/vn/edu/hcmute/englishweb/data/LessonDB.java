package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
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
    public List<Lesson> findCommunityLessons(EntityManager manager, String topic, String level,
                                             String search, String author, String duration,
                                             String subtitles, String sort) {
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
        if (!search.isEmpty()) {
            jpql.append(" AND (LOCATE(LOWER(:search), LOWER(l.title)) > 0"
                    + " OR LOCATE(LOWER(:search), LOWER(l.topic)) > 0)");
        }
        if (!author.isEmpty()) {
            jpql.append(" AND LOCATE(LOWER(:author), LOWER(u.fullName)) > 0");
        }
        jpql.append(switch (duration) {
            case "short" -> " AND l.durationSeconds < 300";
            case "medium" -> " AND l.durationSeconds BETWEEN 300 AND 600";
            case "long" -> " AND l.durationSeconds > 600";
            default -> "";
        });
        String hasSegments = "EXISTS (SELECT s.id FROM ListeningSegment s WHERE s.lesson = l)";
        if ("with".equals(subtitles)) {
            jpql.append(" AND ").append(hasSegments);
        } else if ("without".equals(subtitles)) {
            jpql.append(" AND NOT ").append(hasSegments);
        }
        jpql.append(" ORDER BY ").append(switch (sort) {
            case "oldest" -> "l.createdAt ASC";
            case "shortest" -> "l.durationSeconds ASC";
            case "longest" -> "l.durationSeconds DESC";
            case "title" -> "LOWER(l.title) ASC";
            default -> "l.createdAt DESC";
        }).append(", l.id ASC");

        TypedQuery<Lesson> query = manager.createQuery(jpql.toString(), Lesson.class);
        if (!search.isEmpty()) {
            query.setParameter("search", search);
        }
        if (!author.isEmpty()) {
            query.setParameter("author", author);
        }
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

    public Optional<Lesson> findForUpdate(EntityManager manager, UUID id) {
        // Hibernate 6 PostgreSQL AST renders PESSIMISTIC_WRITE as FOR NO KEY UPDATE,
        // which does not block an attempt's FK KEY SHARE insert. Explicit FOR UPDATE
        // protects the count-attempts + mutate decision in this same JPA transaction.
        if (manager.createNativeQuery("select id from lessons where id = :id for update")
                .setParameter("id", id).getResultList().isEmpty()) return Optional.empty();
        return Optional.ofNullable(manager.find(Lesson.class, id));
    }

    public long countByCreator(EntityManager manager, UUID creator) {
        return manager.createQuery("select count(l) from Lesson l where l.createdBy.id = :creator", Long.class)
                .setParameter("creator", creator).getSingleResult();
    }

    public List<Lesson> findByCreator(EntityManager manager, UUID creator, int offset, int limit) {
        return manager.createQuery("select l from Lesson l where l.createdBy.id = :creator "
                        + "order by l.createdAt desc, l.id", Lesson.class)
                .setParameter("creator", creator).setFirstResult(offset).setMaxResults(limit).getResultList();
    }

    public long countAttempts(EntityManager manager, UUID lesson) {
        return manager.createQuery("select count(a) from ListeningAttempt a where a.lesson.id = :lesson", Long.class)
                .setParameter("lesson", lesson).getSingleResult();
    }

    public Map<UUID, Long> attemptCounts(EntityManager manager, List<UUID> lessonIds) {
        if (lessonIds.isEmpty()) return Map.of();
        return manager.createQuery("select a.lesson.id, count(a) from ListeningAttempt a "
                        + "where a.lesson.id in :ids group by a.lesson.id", Object[].class)
                .setParameter("ids", lessonIds).getResultList().stream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
    }

    public long countBySubtitleFileName(EntityManager manager, String fileName) {
        return manager.createQuery("select count(l) from Lesson l where l.subtitleFileName = :name", Long.class)
                .setParameter("name", fileName).getSingleResult();
    }

    public void delete(EntityManager manager, Lesson lesson) {
        manager.remove(lesson);
    }
}
