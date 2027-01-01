package vn.edu.hcmute.englishweb.dto;

import java.util.List;

public record PracticeProgress(String attemptId, List<PracticeStart.Segment> segments,
                               int currentSegmentIndex, int currentWordIndex, List<String> maskedWords,
                               int correctWordCount, int revealedWordCount, int totalWordCount,
                               boolean segmentCompleted, boolean completed, List<String> wordStates,
                               List<String> completedSegmentIds,
                               int status, String code, Boolean correct, String message) {
    public PracticeProgress {
        segments = List.copyOf(segments);
        maskedWords = List.copyOf(maskedWords);
        wordStates = List.copyOf(wordStates);
        completedSegmentIds = List.copyOf(completedSegmentIds);
    }
}
