package vn.edu.hcmute.englishweb.dto;

/** Một dòng lịch sử luyện tập; mỗi attempt được giữ riêng kể cả khi học lại cùng bài. */
public record PracticeHistoryItem(
        String attemptId,
        String lessonId,
        String lessonTitle,
        String startedAtLabel,
        String completedAtLabel,
        boolean completed,
        int correctWordCount,
        int revealedWordCount,
        int totalWordCount,
        String scoreLabel,
        long studySeconds,
        String studyDurationLabel,
        String progressLabel) {
    public String getAttemptId() { return attemptId; }
    public String getLessonId() { return lessonId; }
    public String getLessonTitle() { return lessonTitle; }
    public String getStartedAtLabel() { return startedAtLabel; }
    public String getCompletedAtLabel() { return completedAtLabel; }
    public boolean isCompleted() { return completed; }
    public int getCorrectWordCount() { return correctWordCount; }
    public int getRevealedWordCount() { return revealedWordCount; }
    public int getTotalWordCount() { return totalWordCount; }
    public String getScoreLabel() { return scoreLabel; }
    public long getStudySeconds() { return studySeconds; }
    public String getStudyDurationLabel() { return studyDurationLabel; }
    public String getProgressLabel() { return progressLabel; }
}
