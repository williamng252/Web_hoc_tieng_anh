package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;

/** Truy xuất dữ liệu JPA cho lượt luyện nghe ListeningAttempt. */
public class AttemptDB {
    public Optional<ListeningAttempt> findOwnedForUpdate(EntityManager manager, UUID id, UUID userId) {
        return manager.createQuery(
                        "select a from ListeningAttempt a where a.id = :id and a.user.id = :userId",
                        ListeningAttempt.class)
                .setParameter("id", id)
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
    }

    /** Tìm lượt luyện thuộc về đúng user kèm thông tin bài nghe để khôi phục trạng thái. */
    public Optional<ListeningAttempt> findOwnedWithLesson(EntityManager manager, UUID id, UUID userId) {
        return manager.createQuery(
                        "select a from ListeningAttempt a join fetch a.lesson where a.id = :id and a.user.id = :userId",
                        ListeningAttempt.class)
                .setParameter("id", id)
                .setParameter("userId", userId)
                .getResultList().stream().findFirst();
    }

    /** Tìm một lượt luyện thuộc user, khóa bản ghi để chốt kết quả an toàn. */
    public Optional<ListeningAttempt> findOwnedWithLessonForUpdate(EntityManager manager, UUID id, UUID userId) {
        return manager.createQuery(
                        "select a from ListeningAttempt a join fetch a.lesson where a.id = :id and a.user.id = :userId",
                        ListeningAttempt.class)
                .setParameter("id", id)
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
    }

    /** Trả về các lượt luyện của riêng user, mỗi attempt là một lần luyện độc lập. */
    public List<ListeningAttempt> findHistoryByUser(EntityManager manager, UUID userId) {
        return manager.createQuery(
                        "select a from ListeningAttempt a join fetch a.lesson "
                                + "where a.user.id = :userId order by a.startedAt desc, a.id desc",
                        ListeningAttempt.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    /** Tìm lượt luyện chưa hoàn thành gần nhất của user cho một bài nghe. */
    public Optional<ListeningAttempt> findLatestIncompleteByUserAndLesson(
            EntityManager manager, UUID userId, UUID lessonId) {
        return manager.createQuery(
                        "select a from ListeningAttempt a where a.user.id = :userId "
                                + "and a.lesson.id = :lessonId and a.completed = false "
                                + "order by a.startedAt desc, a.id desc",
                        ListeningAttempt.class)
                .setParameter("userId", userId)
                .setParameter("lessonId", lessonId)
                .setMaxResults(1)
                .getResultList().stream().findFirst();
    }

    public void insert(EntityManager manager, ListeningAttempt attempt) {
        manager.persist(attempt);
    }
}
