package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.ListeningSegment;

/** JPA data access for ordered listening segments. */
public class SegmentDB {
    public void insert(EntityManager manager, ListeningSegment segment) {
        manager.persist(segment);
    }

    public List<ListeningSegment> findByLessonId(EntityManager manager, String lessonId) {
        return manager.createQuery(
                        "select s from ListeningSegment s where s.lesson.id = :lessonId order by s.position",
                        ListeningSegment.class)
                .setParameter("lessonId", UUID.fromString(lessonId))
                .getResultList();
    }
}
