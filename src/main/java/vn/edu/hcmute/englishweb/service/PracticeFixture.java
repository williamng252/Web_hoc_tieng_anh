package vn.edu.hcmute.englishweb.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Demo state for PRA-01. Real attempts and grading are implemented by subsequent stories. */
public final class PracticeFixture implements Serializable {
    public static final String VIDEO_ID = "M7lc1UVf-VE";
    private static final List<Cue> CUES = List.of(
            new Cue("demo-1", 0, 30.25, 34.5, List.of("I", "love", "English.")),
            new Cue("demo-2", 1, 39.125, 43.75, List.of("Let's", "listen", "again.")),
            new Cue("demo-3", 2, 51.5, 55.875, List.of("Practice", "every", "day.")));
    private static final int TOTAL = CUES.stream().mapToInt(cue -> cue.words().size()).sum();

    private String attemptId = UUID.randomUUID().toString();
    private int segmentIndex;
    private int wordIndex;
    private int correct;
    private int revealed;
    private boolean completed;

    public record Segment(String id, int position, double startSeconds, double endSeconds) { }
    private record Cue(String id, int position, double start, double end, List<String> words) { }
    public record View(String attemptId, String lessonId, String youtubeVideoId, List<Segment> segments,
                       int currentSegmentIndex, int currentWordIndex, List<String> maskedWords,
                       int correctWordCount, int revealedWordCount, int totalWordCount,
                       boolean segmentCompleted, boolean completed) { }
    public record Result(int status, Boolean isCorrect, String message, View view) { }

    public synchronized View view() {
        List<String> masks = new ArrayList<>();
        List<String> words = CUES.get(segmentIndex).words();
        for (int i = 0; i < words.size(); i++) {
            String word = words.get(i);
            String normalized = normalize(word);
            masks.add(i < wordIndex ? word : "*".repeat(normalized.codePointCount(0, normalized.length())));
        }
        return new View(attemptId, "pra-01-fixture", VIDEO_ID,
                CUES.stream().map(cue -> new Segment(cue.id(), cue.position(), cue.start(), cue.end())).toList(),
                segmentIndex, wordIndex, List.copyOf(masks), correct, revealed, TOTAL,
                wordIndex == words.size(), completed);
    }

    public synchronized Result apply(String id, String segmentId, int index, String action, String answer) {
        Cue cue = CUES.get(segmentIndex);
        if (!attemptId.equals(id) || !cue.id().equals(segmentId) || index != wordIndex) {
            return result(409, null, "Tiến độ đã thay đổi. Đã tải lại vị trí hiện tại.");
        }
        if ("reset".equals(action)) {
            attemptId = UUID.randomUUID().toString();
            segmentIndex = wordIndex = correct = revealed = 0;
            completed = false;
            return result(200, null, "Đã bắt đầu lại lượt thử.");
        }
        if (completed) return result(409, null, "Lượt thử đã hoàn thành.");
        boolean segmentCompleted = wordIndex == cue.words().size();
        if ("next".equals(action)) {
            if (!segmentCompleted) return result(409, null, "Hãy mở hết từ trong đoạn trước khi chuyển tiếp.");
            segmentIndex++;
            wordIndex = 0;
            return result(200, null, "Đã chuyển đoạn. Bấm Phát đoạn để nghe.");
        }
        if (segmentCompleted) return result(409, null, "Đoạn đã hoàn tất. Bạn có thể nghe lại hoặc chuyển tiếp.");
        Boolean isCorrect = null;
        String message;
        if ("answer".equals(action)) {
            String token = answer == null ? "" : answer.strip();
            if (token.length() > 128 || token.codePoints().anyMatch(Character::isWhitespace)
                    || normalize(token).isEmpty()) {
                return result(400, null, "Mỗi lần chỉ nhập một từ.");
            }
            if (!normalize(token).equals(normalize(cue.words().get(wordIndex)))) {
                return result(200, false, "Chưa đúng. Hãy nghe lại và thử lại.");
            }
            isCorrect = true;
            correct++;
            wordIndex++;
            message = "Đúng rồi.";
        } else if ("WORD".equals(action) || "SEGMENT".equals(action)) {
            int count = "WORD".equals(action) ? 1 : cue.words().size() - wordIndex;
            wordIndex += count;
            revealed += count;
            message = "Đã mở gợi ý. Điểm tự nhập đúng giữ nguyên.";
        } else {
            return result(400, null, "Thao tác không hợp lệ.");
        }
        if (wordIndex == cue.words().size()) {
            if (segmentIndex + 1 == CUES.size()) {
                completed = true;
                message += " Bạn đã hoàn thành lượt thử.";
            } else {
                message += " Bạn có thể nghe lại hoặc bấm Đoạn tiếp theo.";
            }
        }
        return result(200, isCorrect, message);
    }

    private Result result(int status, Boolean isCorrect, String message) {
        return new Result(status, isCorrect, message, view());
    }

    private static String normalize(String word) {
        return word.replaceAll("^\\p{P}+|\\p{P}+$", "").toLowerCase(Locale.ROOT);
    }
}
