package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "vocabulary_cards")
@Check(constraints = "review_level >= 0")
public class VocabularyCard implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "vocabulary_cards_user_fk"))
    private User owner;
    @Column(name = "word", columnDefinition = "text", nullable = false)
    private String word;
    @Column(name = "meaning", columnDefinition = "text", nullable = false)
    private String meaning;
    @Column(name = "example_sentence", columnDefinition = "text", nullable = true)
    private String exampleSentence;
    @Column(name = "review_level", nullable = false)
    private int reviewLevel;
    @Column(name = "next_review_date", nullable = true)
    private LocalDate nextReviewDate;

    public VocabularyCard() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
    }

    public String getUserId() {
        return userId == null ? null : userId.toString();
    }

    public void setUserId(String userId) {
        this.userId = userId == null ? null : UUID.fromString(userId);
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getExampleSentence() {
        return exampleSentence;
    }

    public void setExampleSentence(String exampleSentence) {
        this.exampleSentence = exampleSentence;
    }

    public int getReviewLevel() {
        return reviewLevel;
    }

    public void setReviewLevel(int reviewLevel) {
        this.reviewLevel = reviewLevel;
    }

    public LocalDate getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(LocalDate nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

}
