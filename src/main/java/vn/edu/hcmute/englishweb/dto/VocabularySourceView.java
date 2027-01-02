package vn.edu.hcmute.englishweb.dto;

import java.util.List;

/** Dữ liệu an toàn cho form lưu từ từ một đoạn luyện đã mở hoàn toàn. */
public final class VocabularySourceView {
    private final String attemptId;
    private final String segmentId;
    private final String lessonTitle;
    private final int segmentNumber;
    private final String exampleSentence;
    private final List<String> wordOptions;

    public VocabularySourceView(String attemptId, String segmentId, String lessonTitle,
                                 int segmentNumber, String exampleSentence, List<String> wordOptions) {
        this.attemptId = attemptId;
        this.segmentId = segmentId;
        this.lessonTitle = lessonTitle;
        this.segmentNumber = segmentNumber;
        this.exampleSentence = exampleSentence;
        this.wordOptions = List.copyOf(wordOptions);
    }

    public String getAttemptId() { return attemptId; }
    public String getSegmentId() { return segmentId; }
    public String getLessonTitle() { return lessonTitle; }
    public int getSegmentNumber() { return segmentNumber; }
    public String getExampleSentence() { return exampleSentence; }
    public List<String> getWordOptions() { return wordOptions; }
}
