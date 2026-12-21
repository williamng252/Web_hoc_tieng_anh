package vn.edu.hcmute.englishweb.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ListeningAttempt {
    private String id;
    private User user;
    private Lesson lesson;
    private LocalDateTime startedAt;
    private int currentSegmentIndex;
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
