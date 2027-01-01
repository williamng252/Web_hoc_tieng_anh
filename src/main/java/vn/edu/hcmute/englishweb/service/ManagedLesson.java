package vn.edu.hcmute.englishweb.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Safe request-scoped JavaBean. Contains neither User entities nor transcript answers. */
public final class ManagedLesson {
    private final String id, title, youtubeUrl, topic, level;
    private final int durationSeconds;
    private final LocalDateTime createdAt;
    private final long attemptCount;

    public ManagedLesson(String id, String title, String youtubeUrl, String topic, String level,
                         int durationSeconds, LocalDateTime createdAt, long attemptCount) {
        this.id = id;
        this.title = title;
        this.youtubeUrl = youtubeUrl;
        this.topic = topic;
        this.level = level;
        this.durationSeconds = durationSeconds;
        this.createdAt = createdAt;
        this.attemptCount = attemptCount;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getYoutubeUrl() { return youtubeUrl; }
    public String getTopic() { return topic; }
    public String getLevel() { return level; }
    public int getDurationSeconds() { return durationSeconds; }
    public String getDurationLabel() { return "%02d:%02d".formatted(durationSeconds / 60, durationSeconds % 60); }
    public String getCreatedDateLabel() {
        return createdAt == null ? "" : createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
    public long getAttemptCount() { return attemptCount; }
    public boolean isHistoryProtected() { return attemptCount > 0; }
}
