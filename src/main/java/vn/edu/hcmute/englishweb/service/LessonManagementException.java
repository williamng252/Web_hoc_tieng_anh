package vn.edu.hcmute.englishweb.service;

/** Expected business failure; the message is safe to show in HTML/JSON. */
public final class LessonManagementException extends RuntimeException {
    private final int status;
    private final String code;

    public LessonManagementException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }
}
