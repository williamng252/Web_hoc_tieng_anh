package vn.edu.hcmute.englishweb.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.VocabularyCard;

/** DAO chỉ truy vấn thẻ từ theo userId do service lấy từ session. */
public class VocabularyDB {

    /** Lấy danh sách thẻ của đúng một chủ sở hữu. */
    public List<VocabularyCard> findByUser(EntityManager manager, UUID userId) {
        return manager.createQuery(
                        "select card from VocabularyCard card "
                                + "where card.userId = :userId "
                                + "order by lower(card.word), card.word, card.id",
                        VocabularyCard.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    /** Chỉ tìm và khóa thẻ thuộc user hiện tại; không tìm theo cardId đơn lẻ. */
    public Optional<VocabularyCard> findOwnedForUpdate(EntityManager manager, UUID cardId, UUID userId) {
        return manager.createQuery(
                        "select card from VocabularyCard card "
                                + "where card.id = :cardId and card.userId = :userId",
                        VocabularyCard.class)
                .setParameter("cardId", cardId)
                .setParameter("userId", userId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
    }

    public void insert(EntityManager manager, VocabularyCard card) {
        manager.persist(card);
    }

    public void delete(EntityManager manager, VocabularyCard card) {
        manager.remove(card);
    }
}
