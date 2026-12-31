package vn.edu.hcmute.englishweb.util;

/** Immutable parser result; it contains plain transcript text, never rendered HTML. */
public final class ParsedSegment {
    private final int position;
    private final long startMillis;
    private final long endMillis;
    private final String transcript;

    public ParsedSegment(int position, long startMillis, long endMillis, String transcript) {
        this.position = position;
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.transcript = transcript;
    }

    public int getPosition() {
        return position;
    }

    public long getStartMillis() {
        return startMillis;
    }

    public long getEndMillis() {
        return endMillis;
    }

    public double getStartSeconds() {
        return startMillis / 1_000.0;
    }

    public double getEndSeconds() {
        return endMillis / 1_000.0;
    }

    public String getTranscript() {
        return transcript;
    }
}
