package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;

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

    public void insert(EntityManager manager, ListeningAttempt attempt) {
        manager.persist(attempt);
    }
}
