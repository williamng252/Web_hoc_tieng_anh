package vn.edu.hcmute.englishweb.dto;

import java.util.List;

/** Safe player state. Segment metadata contains no subtitle text. */
public record PracticeStart(String attemptId, String lessonId, String youtubeVideoId,
                            List<Segment> segments, List<String> maskedWords, int totalWordCount) {
    public PracticeStart {
        segments = List.copyOf(segments);
        maskedWords = List.copyOf(maskedWords);
    }

    public record Segment(String id, int position, double startSeconds, double endSeconds) { }
}
