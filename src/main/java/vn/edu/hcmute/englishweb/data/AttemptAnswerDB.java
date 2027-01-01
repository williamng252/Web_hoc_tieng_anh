package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.AttemptAnswer;
import vn.edu.hcmute.englishweb.business.AttemptAnswerId;

public class AttemptAnswerDB {
    public AttemptAnswer find(EntityManager manager, UUID attemptId, UUID segmentId) {
        return manager.find(AttemptAnswer.class, new AttemptAnswerId(attemptId, segmentId));
    }

    public List<AttemptAnswer> findByAttempt(EntityManager manager, UUID attemptId) {
        return manager.createQuery(
                        "select a from AttemptAnswer a join fetch a.segment s "
                                + "where a.attempt.id = :id order by s.position asc",
                        AttemptAnswer.class)
                .setParameter("id", attemptId)
                .getResultList();
    }

    public void insert(EntityManager manager, AttemptAnswer answer) {
        manager.persist(answer);
    }
}
