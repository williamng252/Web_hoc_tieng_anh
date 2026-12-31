package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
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
}
