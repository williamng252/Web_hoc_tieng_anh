package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import vn.edu.hcmute.englishweb.business.ListeningAttempt;

public class AttemptDB {
    public void insert(EntityManager manager, ListeningAttempt attempt) {
        manager.persist(attempt);
    }
}
