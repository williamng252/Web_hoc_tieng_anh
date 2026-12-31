package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class  AttemptAnswerId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "attempt_id")
    private UUID attemptId;
    @Column(name = "segment_id")
    private UUID segmentId;

    protected AttemptAnswerId() {
    }

    public AttemptAnswerId(UUID attemptId, UUID segmentId) {
        this.attemptId = Objects.requireNonNull(attemptId);
        this.segmentId = Objects.requireNonNull(segmentId);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof AttemptAnswerId id
                && Objects.equals(attemptId, id.attemptId)
                && Objects.equals(segmentId, id.segmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(attemptId, segmentId);
    }
}
