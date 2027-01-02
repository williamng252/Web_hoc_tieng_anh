package vn.edu.hcmute.englishweb.service;

import java.time.Duration;
import java.time.Instant;

/** Quy tắc cộng thời gian từ heartbeat của tab đang hiển thị. */
public final class StudyTimePolicy {
    /** Heartbeat cách nhau quá ngưỡng này được xem là tab đã timeout/không còn hoạt động. */
    public static final long MAX_HEARTBEAT_GAP_SECONDS = 30;

    private StudyTimePolicy() {
    }

    /**
     * Chỉ tính khoảng giữa hai mốc giờ do server ghi nhận nếu mốc mới hợp lệ và
     * không cách mốc trước quá timeout. Không lấy thời lượng do trình duyệt gửi lên.
     */
    public static long secondsToAdd(Instant previousHeartbeat, Instant now) {
        if (previousHeartbeat == null || now == null || now.isBefore(previousHeartbeat)) {
            return 0;
        }
        Duration elapsed = Duration.between(previousHeartbeat, now);
        if (elapsed.toMillis() > MAX_HEARTBEAT_GAP_SECONDS * 1_000L) {
            return 0;
        }
        return elapsed.getSeconds();
    }
}
