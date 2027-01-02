package vn.edu.hcmute.englishweb.dto;

/** Dữ liệu kết quả đã được xác minh và đọc từ database phía server. */
public record PracticeResult(
        String attemptId,
        String lessonId,
        String lessonTitle,
        String startedAtLabel,
        String completedAtLabel,
        int correctWordCount,
        int revealedWordCount,
        int totalWordCount,
        String scoreLabel,
        long studySeconds,
        String studyDurationLabel) {
    public String getAttemptId() { return attemptId; }
    public String getLessonId() { return lessonId; }
    public String getLessonTitle() { return lessonTitle; }
    public String getStartedAtLabel() { return startedAtLabel; }
    public String getCompletedAtLabel() { return completedAtLabel; }
    public int getCorrectWordCount() { return correctWordCount; }
    public int getRevealedWordCount() { return revealedWordCount; }
    public int getTotalWordCount() { return totalWordCount; }
    public String getScoreLabel() { return scoreLabel; }
    public long getStudySeconds() { return studySeconds; }
    public String getStudyDurationLabel() { return studyDurationLabel; }
}
