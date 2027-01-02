package vn.edu.hcmute.englishweb.dto;

/** DTO chỉ chứa dữ liệu được phép hiển thị trên danh sách từ vựng cá nhân. */
public final class VocabularyCardView {
    private final String id;
    private final String word;
    private final String meaning;
    private final String exampleSentence;
    private final int reviewLevel;
    private final String nextReviewDate;

    public VocabularyCardView(String id, String word, String meaning, String exampleSentence,
                              int reviewLevel, String nextReviewDate) {
        this.id = id;
        this.word = word;
        this.meaning = meaning;
        this.exampleSentence = exampleSentence;
        this.reviewLevel = reviewLevel;
        this.nextReviewDate = nextReviewDate;
    }

    public String getId() { return id; }
    public String getWord() { return word; }
    public String getMeaning() { return meaning; }
    public String getExampleSentence() { return exampleSentence; }
    public int getReviewLevel() { return reviewLevel; }
    public String getNextReviewDate() { return nextReviewDate; }
}
