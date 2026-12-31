package vn.edu.hcmute.englishweb.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import vn.edu.hcmute.englishweb.service.LessonPreview;
import vn.edu.hcmute.englishweb.util.ParsedSegment;
import vn.edu.hcmute.englishweb.util.SrtParser;

/** Shared multipart, preview-ticket and JSON response helpers for LESS-02. */
final class LessonServletSupport {
    private LessonServletSupport() {
    }

    static UploadedSrt readSrtPart(HttpServletRequest request) throws IOException, ServletException {
        Part file;
        try {
            file = request.getPart("subtitleFile");
        } catch (IllegalStateException tooLarge) {
            throw new UploadTooLargeException();
        }
        if (file == null) {
            throw new IllegalArgumentException("Vui lòng chọn tệp phụ đề SRT.");
        }

        try {
            if (file.getSize() == 0) {
                throw new IllegalArgumentException("Tệp SRT đang trống.");
            }
            if (file.getSize() > SrtParser.MAX_FILE_BYTES) {
                throw new UploadTooLargeException();
            }

            String submittedName = file.getSubmittedFileName();
            if (submittedName == null || submittedName.isBlank()) {
                throw new IllegalArgumentException("Tên tệp phụ đề không hợp lệ.");
            }
            String leafName = submittedName.replace('\\', '/');
            leafName = leafName.substring(leafName.lastIndexOf('/') + 1);
            if (!leafName.toLowerCase(Locale.ROOT).endsWith(".srt")) {
                throw new IllegalArgumentException("Chỉ chấp nhận tệp có phần mở rộng .srt.");
            }

            try (InputStream input = file.getInputStream()) {
                byte[] bytes = input.readNBytes(SrtParser.MAX_FILE_BYTES + 1);
                if (bytes.length == 0) {
                    throw new IllegalArgumentException("Tệp SRT đang trống.");
                }
                if (bytes.length > SrtParser.MAX_FILE_BYTES) {
                    throw new UploadTooLargeException();
                }
                return new UploadedSrt(file, bytes);
            }
        } catch (RuntimeException | IOException failure) {
            deletePart(file);
            throw failure;
        }
    }

    /**
     * Builds a server-side preview ticket from every field and the actual file bytes.
     * A save request must match the most recent successful preview in the same session.
     */
    static String fingerprint(String title, String youtubeUrl, String topic,
                              String level, byte[] srtContents) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            update(digest, safeBytes(title));
            update(digest, safeBytes(youtubeUrl));
            update(digest, safeBytes(topic));
            update(digest, safeBytes(level));
            update(digest, srtContents == null ? new byte[0] : srtContents);
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is not available.", impossible);
        }
    }

    static boolean matchesFingerprint(String expected, String actual) {
        return expected != null && actual != null
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                                          actual.getBytes(StandardCharsets.US_ASCII));
    }

    private static byte[] safeBytes(String value) {
        return (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
    }

    private static void update(MessageDigest digest, byte[] value) {
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(value.length).array());
        digest.update(value);
    }

    static void deletePart(Part part) {
        if (part == null) {
            return;
        }
        try {
            part.delete();
        } catch (IOException ignored) {
            // The servlet container removes multipart temporary files after the request.
        }
    }

    static void writePreview(HttpServletResponse response, LessonPreview preview) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", "no-store");

        StringBuilder json = new StringBuilder(256 + preview.getSegmentCount() * 96);
        json.append("{\"youtubeVideoId\":").append(quote(preview.getYoutubeVideoId()))
                .append(",\"durationSeconds\":").append(preview.getDurationSeconds())
                .append(",\"segmentCount\":").append(preview.getSegmentCount())
                .append(",\"segments\":[");
        boolean first = true;
        for (ParsedSegment segment : preview.getSegments()) {
            if (!first) {
                json.append(',');
            }
            first = false;
            json.append("{\"position\":").append(segment.getPosition())
                    .append(",\"startSeconds\":").append(segment.getStartSeconds())
                    .append(",\"endSeconds\":").append(segment.getEndSeconds())
                    .append(",\"transcript\":").append(quote(segment.getTranscript())).append('}');
        }
        json.append("]}");
        response.getWriter().write(json.toString());
    }

    static void writeError(HttpServletResponse response, int status, String code, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"code\":" + quote(code) + ",\"message\":" + quote(message) + "}");
    }

    static void writeSuccess(HttpServletResponse response, String message, String redirectUrl)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"success\":true,\"message\":" + quote(message)
                + ",\"redirectUrl\":" + quote(redirectUrl) + "}");
    }

    private static String quote(String value) {
        StringBuilder escaped = new StringBuilder(value.length() + 2).append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        escaped.append(String.format(Locale.ROOT, "\\u%04x", (int) ch));
                    } else {
                        escaped.append(ch);
                    }
                }
            }
        }
        return escaped.append('"').toString();
    }

    static final class UploadTooLargeException extends IllegalArgumentException {
        UploadTooLargeException() {
            super("Tệp SRT không được vượt quá 2 MiB.");
        }
    }

    static final class UploadedSrt {
        private final Part part;
        private final byte[] bytes;

        UploadedSrt(Part part, byte[] bytes) {
            this.part = part;
            this.bytes = bytes;
        }

        Part part() {
            return part;
        }

        byte[] bytes() {
            return bytes;
        }
    }
}
