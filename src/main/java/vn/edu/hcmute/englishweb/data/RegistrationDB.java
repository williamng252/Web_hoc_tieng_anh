package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import vn.edu.hcmute.englishweb.business.Pet;
import vn.edu.hcmute.englishweb.business.StudyStreak;

/** Lưu trạng thái ban đầu trong transaction do AuthService quản lý. */
public class RegistrationDB {
    public void insertInitialState(EntityManager manager, Pet pet, StudyStreak streak) {
        manager.persist(pet);
        manager.persist(streak);
    }
}
