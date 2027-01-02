package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "listening_attempts", uniqueConstraints = @UniqueConstraint(name = "attempts_id_lesson_uq", columnNames = {"id", "lesson_id"}))
@Check(constraints = "current_segment_index >= 0 AND current_word_index >= 0 AND correct_word_count >= 0 AND revealed_word_count >= 0 AND correct_word_count <= total_word_count - revealed_word_count AND study_seconds >= 0")
public class ListeningAttempt implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();
    @Column(name = "current_segment_index", nullable = false)
    private int currentSegmentIndex;
    @Column(name = "current_word_index", nullable = false)
    private int currentWordIndex;
    @Column(name = "revealed_word_count", nullable = false)
    private int revealedWordCount;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.PERSIST)
    private List<AttemptAnswer> segmentAnswers = new ArrayList<>();

    @Column(name = "completed", nullable = false)
    private boolean completed;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "study_active", nullable = false)
    private boolean studyActive;
    @Column(name = "study_last_heartbeat_at")
    private Instant studyLastHeartbeatAt;
    @Column(name = "correct_word_count", nullable = false)
    private int correctWordCount;
    @Column(name = "total_word_count", nullable = false)
    private int totalWordCount;
    @Column(name = "study_seconds", nullable = false)
    private long studySeconds;

    public ListeningAttempt() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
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
        return startedAt == null ? null : LocalDateTime.ofInstant(startedAt, ZoneOffset.UTC);
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt == null ? null : startedAt.toInstant(ZoneOffset.UTC);
    }

    public int getCurrentSegmentIndex() {
        return currentSegmentIndex;
    }

    public void setCurrentSegmentIndex(int currentSegmentIndex) {
        this.currentSegmentIndex = currentSegmentIndex;
    }

    /** Read-only projection of persisted per-segment answers; read inside a transaction. */
    public List<String> getAnswers() {
        if (lesson == null) {
            return Collections.emptyList();
        }
        List<String> opened = new ArrayList<>(Collections.nCopies(lesson.getSegments().size(), null));
        for (AttemptAnswer answer : segmentAnswers) {
            opened.set(answer.getSegment().getPosition(), answer.getOpenedText());
        }
        return Collections.unmodifiableList(opened);
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt == null ? null : LocalDateTime.ofInstant(completedAt, ZoneOffset.UTC);
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt == null ? null : completedAt.toInstant(ZoneOffset.UTC);
    }

    public Instant getCompletedAtInstant() {
        return completedAt;
    }

    public void setCompletedAtInstant(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isStudyActive() {
        return studyActive;
    }

    public void setStudyActive(boolean studyActive) {
        this.studyActive = studyActive;
    }

    public Instant getStudyLastHeartbeatAt() {
        return studyLastHeartbeatAt;
    }

    public void setStudyLastHeartbeatAt(Instant studyLastHeartbeatAt) {
        this.studyLastHeartbeatAt = studyLastHeartbeatAt;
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

    public List<AttemptAnswer> getSegmentAnswers() {
        return Collections.unmodifiableList(segmentAnswers);
    }

    public AttemptAnswer addSegmentAnswer(ListeningSegment segment) {
        AttemptAnswer answer = new AttemptAnswer(this, segment);
        segmentAnswers.add(answer);
        return answer;
    }
}
