package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "study_streaks")
@Check(constraints = "current_streak >= 0 AND longest_streak >= current_streak AND shield_count BETWEEN 0 AND 2 AND days_toward_next_shield >= 0")
public class StudyStreak implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "study_streaks_user_fk"))
    private User owner;
    @Column(name = "current_streak", nullable = false)
    private int currentStreak;
    @Column(name = "longest_streak", nullable = false)
    private int longestStreak;
    @Column(name = "shield_count", nullable = false)
    private int shieldCount;
    @Column(name = "days_toward_next_shield", nullable = false)
    private int daysTowardNextShield;
    @Column(name = "last_study_date", nullable = true)
    private LocalDate lastStudyDate;
    @Column(name = "last_processed_date", nullable = true)
    private LocalDate lastProcessedDate;

    public StudyStreak() {
    }

    public String getUserId() {
        return userId == null ? null : userId.toString();
    }

    public void setUserId(String userId) {
        this.userId = userId == null ? null : UUID.fromString(userId);
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public int getShieldCount() {
        return shieldCount;
    }

    public void setShieldCount(int shieldCount) {
        this.shieldCount = shieldCount;
    }

    public int getDaysTowardNextShield() {
        return daysTowardNextShield;
    }

    public void setDaysTowardNextShield(int daysTowardNextShield) {
        this.daysTowardNextShield = daysTowardNextShield;
    }

    public LocalDate getLastStudyDate() {
        return lastStudyDate;
    }

    public void setLastStudyDate(LocalDate lastStudyDate) {
        this.lastStudyDate = lastStudyDate;
    }

    public LocalDate getLastProcessedDate() {
        return lastProcessedDate;
    }

    public void setLastProcessedDate(LocalDate lastProcessedDate) {
        this.lastProcessedDate = lastProcessedDate;
    }

}
