package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.util.UUID;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "listening_segments", uniqueConstraints = {
    @UniqueConstraint(name = "segments_lesson_position_uq", columnNames = {"lesson_id", "position"}),
    @UniqueConstraint(name = "segments_id_lesson_uq", columnNames = {"id", "lesson_id"})
})
@Check(constraints = "position >= 0 AND start_ms >= 0 AND end_ms > start_ms")
public class ListeningSegment implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    private UUID id = UUID.randomUUID();
    @Column(name = "position", nullable = false)
    private int position;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false, foreignKey = @ForeignKey(name = "segments_lesson_fk"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Lesson lesson;

    @Column(name = "start_ms", nullable = false)
    private long startMillis;
    @Column(name = "end_ms", nullable = false)
    private long endMillis;
    @Column(name = "transcript", columnDefinition = "text", nullable = false)
    private String transcript;

    public ListeningSegment() {
    }

    public String getId() {
        return id == null ? null : id.toString();
    }

    public void setId(String id) {
        this.id = id == null ? null : UUID.fromString(id);
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public double getStartSeconds() {
        return startMillis / 1000.0;
    }

    public void setStartSeconds(double startSeconds) {
        this.startMillis = toMillis(startSeconds);
    }

    public double getEndSeconds() {
        return endMillis / 1000.0;
    }

    public void setEndSeconds(double endSeconds) {
        this.endMillis = toMillis(endSeconds);
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    private static long toMillis(double seconds) {
        double millis = seconds * 1000;
        if (!Double.isFinite(millis) || millis < 0 || millis >= Long.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid segment timestamp");
        }
        return Math.round(millis);
    }
}
