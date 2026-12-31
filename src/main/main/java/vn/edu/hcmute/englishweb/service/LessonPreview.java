package vn.edu.hcmute.englishweb.service;

import java.util.List;
import vn.edu.hcmute.englishweb.util.ParsedSegment;

/** Read-only data prepared for the LESS-02 SRT preview. */
public final class LessonPreview {
    private final String youtubeVideoId;
    private final int durationSeconds;
    private final List<ParsedSegment> segments;

    public LessonPreview(String youtubeVideoId, int durationSeconds, List<ParsedSegment> segments) {
        this.youtubeVideoId = youtubeVideoId;
        this.durationSeconds = durationSeconds;
        this.segments = List.copyOf(segments);
    }

    public String getYoutubeVideoId() {
        return youtubeVideoId;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getSegmentCount() {
        return segments.size();
    }

    public List<ParsedSegment> getSegments() {
        return segments;
    }
}
