package vn.edu.hcmute.englishweb.business;

import java.io.Serializable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ListeningAttempt implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private User user;
    private Lesson lesson;
    private LocalDateTime startedAt;
    private int currentSegmentIndex;
    private int currentWordIndex;
    private int revealedWordCount;
    private List<String> answers = new ArrayList<>();
    private boolean completed;
    private int correctWordCount;
    private int totalWordCount;
    private long studySeconds;

    public ListeningAttempt() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public int getCurrentSegmentIndex() {
        return currentSegmentIndex;
    }

    public void setCurrentSegmentIndex(int currentSegmentIndex) {
        this.currentSegmentIndex = currentSegmentIndex;
    }

    public int getCurrentWordIndex() {
        return currentWordIndex;
    }

    public void setCurrentWordIndex(int currentWordIndex) {
        this.currentWordIndex = currentWordIndex;
    }

    public int getRevealedWordCount() {
        return revealedWordCount;
    }

    public void setRevealedWordCount(int revealedWordCount) {
        this.revealedWordCount = revealedWordCount;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public int getCorrectWordCount() {
        return correctWordCount;
    }

    public void setCorrectWordCount(int correctWordCount) {
        this.correctWordCount = correctWordCount;
    }

    public int getTotalWordCount() {
        return totalWordCount;
    }

    public void setTotalWordCount(int totalWordCount) {
        this.totalWordCount = totalWordCount;
    }

    public long getStudySeconds() {
        return studySeconds;
    }

    public void setStudySeconds(long studySeconds) {
        this.studySeconds = studySeconds;
    }

}
