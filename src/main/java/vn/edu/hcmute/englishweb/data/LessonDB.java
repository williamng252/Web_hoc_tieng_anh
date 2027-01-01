package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.Lesson;

/** JPA data access for community lessons. */
public class LessonDB {
    public void insert(EntityManager manager, Lesson lesson) {
        manager.persist(lesson);
    }

    public Optional<Lesson> find(EntityManager manager, String id) {
        return Optional.ofNullable(manager.find(Lesson.class, UUID.fromString(id)));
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
