package vn.edu.hcmute.englishweb.business;

import java.io.Serializable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String youtubeUrl;
    private int durationSeconds;
    private User createdBy;
    private String topic;
    private String level;
    private String subtitleFileName;
    private LocalDateTime createdAt;
    private List<ListeningSegment> segments = new ArrayList<>();

    public Lesson() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    public void setYoutubeUrl(String youtubeUrl) {
        this.youtubeUrl = youtubeUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getSubtitleFileName() {
        return subtitleFileName;
    }

    public void setSubtitleFileName(String subtitleFileName) {
        this.subtitleFileName = subtitleFileName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ListeningSegment> getSegments() {
        return segments;
    }

    public void setSegments(List<ListeningSegment> segments) {
        this.segments = segments;
    }

}
