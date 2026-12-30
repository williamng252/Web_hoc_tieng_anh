package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "lessons")
@Check(constraints = "duration_seconds > 0")
public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "title", columnDefinition = "text", nullable = false)
    private String title;
    @Column(name = "youtube_url", columnDefinition = "text", nullable = false)
    private String youtubeUrl;
    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    @Column(name = "topic", columnDefinition = "text", nullable = false)
    private String topic;
    @Column(name = "level", columnDefinition = "text", nullable = false)
    private String level;
    @Column(name = "subtitle_file_name", columnDefinition = "text", nullable = false)
    private String subtitleFileName;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @OneToMany(mappedBy = "lesson", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<ListeningSegment> segments = new ArrayList<>();

    public Lesson() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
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
        return createdAt == null ? null : LocalDateTime.ofInstant(createdAt, ZoneOffset.UTC);
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt == null ? null : createdAt.toInstant(ZoneOffset.UTC);
    }

    public List<ListeningSegment> getSegments() {
        return segments;
    }

    public void setSegments(List<ListeningSegment> segments) {
        List<ListeningSegment> replacement = new ArrayList<>(segments);
        this.segments.clear();
        replacement.forEach(this::addSegment);
    }

    public void addSegment(ListeningSegment segment) {
        segment.setLesson(this);
        segments.add(segment);
    }
}
