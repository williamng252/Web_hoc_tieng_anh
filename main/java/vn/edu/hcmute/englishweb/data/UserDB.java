package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.User;

public class UserDB {
    public void insert(EntityManager manager, User user) {
        manager.persist(user);
    }

    public Optional<User> find(EntityManager manager, String id) {
        return Optional.ofNullable(manager.find(User.class, UUID.fromString(id)));
    }

    public Optional<User> findByEmail(EntityManager manager, String email) {
        return manager.createQuery("select u from User u where lower(u.email) = :email", User.class)
                .setParameter("email", email.strip().toLowerCase(Locale.ROOT))
                .getResultList()
                .stream()
                .findFirst();
    }

    public User update(EntityManager manager, User user) {
        return manager.merge(user);
    }

    public boolean delete(EntityManager manager, String id) {
        return find(manager, id).map(user -> {
            manager.remove(user);
            return true;
        }).orElse(false);
    }
}
