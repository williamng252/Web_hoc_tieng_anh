package vn.edu.hcmute.englishweb.util;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strict UTF-8 SubRip parser used by LESS-01 and the lesson upload workflow. */
public final class SrtParser {
    public static final int MAX_FILE_BYTES = 2 * 1024 * 1024;
    public static final int MAX_SEGMENTS = 2_000;

    private static final Pattern SEQUENCE_NUMBER = Pattern.compile("\\d+");
    private static final Pattern TIMESTAMP = Pattern.compile(
            "^(\\d{2,}):([0-5]\\d):([0-5]\\d),(\\d{3})\\s+-->\\s+"
                    + "(\\d{2,}):([0-5]\\d):([0-5]\\d),(\\d{3})$");

    public List<ParsedSegment> parse(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Tệp SRT đang trống.");
        }
        if (bytes.length > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("Tệp SRT không được vượt quá 2 MiB.");
        }

        String content = decodeUtf8(bytes);
        if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
            content = content.substring(1);
        }
        content = content.replace("\r\n", "\n").replace('\r', '\n');

        List<List<String>> blocks = splitBlocks(content);
        if (blocks.isEmpty()) {
            throw new IllegalArgumentException("Tệp SRT không có đoạn phụ đề hợp lệ.");
        }
        if (blocks.size() > MAX_SEGMENTS) {
            throw new IllegalArgumentException("Tệp SRT không được có quá 2.000 đoạn.");
        }

        List<ParsedSegment> result = new ArrayList<>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            result.add(parseBlock(blocks.get(i), i));
        }
        return List.copyOf(result);
    }

    private static String decodeUtf8(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException invalidUtf8) {
            throw new IllegalArgumentException("Tệp SRT phải được mã hóa UTF-8.");
        }
    }

    private static List<List<String>> splitBlocks(String content) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        int lineStart = 0;

        // Scan line boundaries directly instead of String.split(): a 2 MiB file
        // containing millions of blank lines should not allocate millions of strings.
        for (int cursor = 0; cursor <= content.length(); cursor++) {
            if (cursor != content.length() && content.charAt(cursor) != '\n') {
                continue;
            }

            boolean blank = true;
            for (int i = lineStart; i < cursor; i++) {
                if (!Character.isWhitespace(content.charAt(i))) {
                    blank = false;
                    break;
                }
            }
            if (blank) {
                addBlockIfPresent(blocks, current);
                if (blocks.size() > MAX_SEGMENTS) {
                    throw new IllegalArgumentException("Tệp SRT không được có quá 2.000 đoạn.");
                }
                current = new ArrayList<>();
            } else {
                current.add(content.substring(lineStart, cursor));
            }
            lineStart = cursor + 1;
        }

        addBlockIfPresent(blocks, current);
        if (blocks.size() > MAX_SEGMENTS) {
            throw new IllegalArgumentException("Tệp SRT không được có quá 2.000 đoạn.");
        }
        return blocks;
    }

    private static void addBlockIfPresent(List<List<String>> blocks, List<String> current) {
        if (!current.isEmpty()) {
            blocks.add(List.copyOf(current));
        }
    }

    private static ParsedSegment parseBlock(List<String> lines, int position) {
        int timestampLineIndex = SEQUENCE_NUMBER.matcher(lines.get(0).strip()).matches() ? 1 : 0;
        if (timestampLineIndex >= lines.size()) {
            throw invalidBlock(position, "thiếu dòng timestamp");
        }

        Matcher matcher = TIMESTAMP.matcher(lines.get(timestampLineIndex).strip());
        if (!matcher.matches()) {
            throw invalidBlock(position, "timestamp không đúng định dạng HH:MM:SS,mmm --> HH:MM:SS,mmm");
        }

        long startMillis;
        long endMillis;
        try {
            startMillis = toMillis(matcher, 1);
            endMillis = toMillis(matcher, 5);
        } catch (ArithmeticException | NumberFormatException invalidTime) {
            throw invalidBlock(position, "timestamp vượt giới hạn cho phép");
        }
        if (endMillis <= startMillis) {
            throw invalidBlock(position, "thời điểm kết thúc phải sau thời điểm bắt đầu");
        }

        StringBuilder transcript = new StringBuilder();
        for (int i = timestampLineIndex + 1; i < lines.size(); i++) {
            String textLine = lines.get(i).strip();
            if (textLine.isEmpty()) {
                continue;
            }
            if (transcript.length() > 0) {
                transcript.append('\n');
            }
            transcript.append(textLine);
        }
        if (transcript.length() == 0) {
            throw invalidBlock(position, "nội dung phụ đề không được để trống");
        }

        return new ParsedSegment(position, startMillis, endMillis, transcript.toString());
    }

    private static long toMillis(Matcher matcher, int group) {
        long hours = Long.parseLong(matcher.group(group));
        long minutes = Long.parseLong(matcher.group(group + 1));
        long seconds = Long.parseLong(matcher.group(group + 2));
        long millis = Long.parseLong(matcher.group(group + 3));
        return Math.addExact(Math.addExact(Math.multiplyExact(hours, 3_600_000L),
                        Math.multiplyExact(minutes, 60_000L)),
                Math.addExact(Math.multiplyExact(seconds, 1_000L), millis));
    }

    private static IllegalArgumentException invalidBlock(int position, String detail) {
        return new IllegalArgumentException("Đoạn SRT thứ " + (position + 1) + ": " + detail + ".");
    }
}
