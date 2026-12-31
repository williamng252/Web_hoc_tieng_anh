package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.function.Function;
import vn.edu.hcmute.englishweb.data.DBUtil;

public final class Transactions {
    private final DBUtil database;

    public Transactions(DBUtil database) {
        this.database = database;
    }

    public <T> T run(Function<EntityManager, T> work) {
        try (EntityManager manager = database.openEntityManager()) {
            EntityTransaction transaction = manager.getTransaction();
            transaction.begin();
            try {
                T result = work.apply(manager);
                transaction.commit();
                return result;
            } catch (RuntimeException | Error failure) {
                try {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                } catch (RuntimeException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }
}
