package vn.edu.hcmute.englishweb.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Validates supported YouTube URLs and extracts the 11-character video ID. */
public final class YouTubeUrlParser {
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final int MAX_URL_LENGTH = 2_048;

    private YouTubeUrlParser() {
    }

    /**
     * Accepts youtube.com/watch?v=VIDEO_ID and youtu.be/VIDEO_ID.
     * The parser performs no network request and never fetches video metadata.
     */
    public static String parseVideoId(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Vui lòng nhập đường dẫn YouTube.");
        }
        String value = input.strip();
        if (value.isEmpty() || value.length() > MAX_URL_LENGTH
                || value.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Đường dẫn YouTube không hợp lệ.");
        }

        URI uri;
        try {
            uri = new URI(value);
        } catch (URISyntaxException invalid) {
            throw new IllegalArgumentException("Đường dẫn YouTube không hợp lệ.");
        }

        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!(scheme.equals("http") || scheme.equals("https"))
                || uri.getHost() == null || uri.getRawUserInfo() != null
                || !isDefaultPort(uri, scheme)) {
            throw new IllegalArgumentException("Chỉ chấp nhận đường dẫn video YouTube hợp lệ.");
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String videoId;
        if (host.equals("youtu.be") || host.equals("www.youtu.be")) {
            videoId = parseShortLinkPath(uri.getRawPath());
        } else if (host.equals("youtube.com") || host.equals("www.youtube.com")
                || host.equals("m.youtube.com")) {
            if (!"/watch".equals(uri.getRawPath())) {
                throw new IllegalArgumentException("Đường dẫn YouTube phải là dạng /watch?v=...");
            }
            videoId = parseWatchQuery(uri.getRawQuery());
        } else {
            throw new IllegalArgumentException("Đường dẫn không thuộc youtube.com hoặc youtu.be.");
        }

        if (videoId == null || !VIDEO_ID.matcher(videoId).matches()) {
            throw new IllegalArgumentException("Không tìm thấy mã video YouTube hợp lệ (11 ký tự).");
        }
        return videoId;
    }

    /** Returns a stable watch URL after the input URL has been validated. */
    public static String toCanonicalWatchUrl(String input) {
        return "https://www.youtube.com/watch?v=" + parseVideoId(input);
    }

    private static boolean isDefaultPort(URI uri, String scheme) {
        int port = uri.getPort();
        return port == -1 || (scheme.equals("http") && port == 80)
                || (scheme.equals("https") && port == 443);
    }

    private static String parseShortLinkPath(String rawPath) {
        if (rawPath == null || rawPath.length() < 2 || rawPath.indexOf('/', 1) >= 0) {
            return null;
        }
        return rawPath.substring(1);
    }

    private static String parseWatchQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        List<String> values = new ArrayList<>();
        for (String pair : rawQuery.split("&")) {
            int separator = pair.indexOf('=');
            String rawKey = separator < 0 ? pair : pair.substring(0, separator);
            String rawValue = separator < 0 ? "" : pair.substring(separator + 1);
            String key;
            String value;
            try {
                key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
                value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            } catch (IllegalArgumentException malformedEncoding) {
                return null;
            }
            if (key.equals("v")) {
                values.add(value);
            }
        }
        return values.size() == 1 ? values.get(0) : null;
    }
}
