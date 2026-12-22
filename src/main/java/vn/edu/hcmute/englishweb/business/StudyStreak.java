package vn.edu.hcmute.englishweb.business;

import java.io.Serializable;

import java.time.LocalDate;

public class StudyStreak implements Serializable {
    private static final long serialVersionUID = 1L;
    private String userId;
    private int currentStreak;
    private int longestStreak;
    private int shieldCount;
    private int daysTowardNextShield;
    private LocalDate lastStudyDate;
    private LocalDate lastProcessedDate;

    public StudyStreak() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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
