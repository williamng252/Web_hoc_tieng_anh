package vn.edu.hcmute.englishweb.business;

import java.io.Serializable;



public class ListeningSegment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private int position;
    private double startSeconds;
    private double endSeconds;
    private String transcript;

    public ListeningSegment() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public double getStartSeconds() {
        return startSeconds;
    }

    public void setStartSeconds(double startSeconds) {
        this.startSeconds = startSeconds;
    }

    public double getEndSeconds() {
        return endSeconds;
    }

    public void setEndSeconds(double endSeconds) {
        this.endSeconds = endSeconds;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }

}
