package vn.edu.hcmute.englishweb.business;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "attempt_answers")
@Check(constraints = "current_word_index >= 0 AND revealed_word_count BETWEEN 0 AND current_word_index")
public class AttemptAnswer implements Serializable {
    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private AttemptAnswerId id;
    @MapsId("attemptId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ListeningAttempt attempt;
    @MapsId("segmentId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "segment_id", nullable = false)
    private ListeningSegment segment;
    @Column(name = "lesson_id", nullable = false, updatable = false)
    private UUID lessonId;
    @Column(name = "current_word_index", nullable = false)
    private int currentWordIndex;
    @Column(name = "revealed_word_count", nullable = false)
    private int revealedWordCount;

    @ElementCollection
    @CollectionTable(name = "attempt_answer_words", joinColumns = {
        @JoinColumn(name = "attempt_id", referencedColumnName = "attempt_id"),
        @JoinColumn(name = "segment_id", referencedColumnName = "segment_id")
    })
    @MapKeyColumn(name = "word_index", nullable = false)
    private Map<Integer, OpenedWord> openedWords = new HashMap<>();

    protected AttemptAnswer() {
    }

    AttemptAnswer(ListeningAttempt attempt, ListeningSegment segment) {
        String expectedLesson = attempt.getLesson().getId();
        if (!expectedLesson.equals(segment.getLesson().getId())) {
            throw new IllegalArgumentException("The segment belongs to another lesson");
        }
        this.id = new AttemptAnswerId(UUID.fromString(attempt.getId()), UUID.fromString(segment.getId()));
        this.attempt = attempt;
        this.segment = segment;
        this.lessonId = UUID.fromString(expectedLesson);
    }

    public ListeningSegment getSegment() {
        return segment;
    }

    public int getCurrentWordIndex() {
        return currentWordIndex;
    }

    public int getRevealedWordCount() {
        return revealedWordCount;
    }

    public Map<Integer, OpenedWord> getOpenedWords() {
        return Collections.unmodifiableMap(new TreeMap<>(openedWords));
    }

    public String getOpenedText() {
        return getOpenedWords().values().stream()
                .map(OpenedWord::getText)
                .collect(Collectors.joining(" "));
    }

    public void openWord(int position, String text, Source source) {
        if (position != currentWordIndex || openedWords.containsKey(position)) {
            throw new IllegalArgumentException("Expected the next word position");
        }
        openedWords.put(position, new OpenedWord(text, source));
        currentWordIndex++;
        if (source == Source.HINT) {
            revealedWordCount++;
        }
    }

    public enum Source {
        CORRECT, HINT
    }

    @Embeddable
    public static class OpenedWord implements Serializable {
        private static final long serialVersionUID = 1L;

        @Column(name = "word_text", nullable = false, columnDefinition = "text")
        private String text;
        @Enumerated(EnumType.STRING)
        @Column(name = "source", nullable = false, length = 7)
        private Source source;

        protected OpenedWord() {
        }

        OpenedWord(String text, Source source) {
            this.text = Objects.requireNonNull(text);
            this.source = Objects.requireNonNull(source);
        }

        public String getText() {
            return text;
        }

        public Source getSource() {
            return source;
        }
    }
}
