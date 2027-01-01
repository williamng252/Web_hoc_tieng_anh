package vn.edu.hcmute.englishweb.dto;

/** Trạng thái đồng hồ học do server ghi nhận. Client không được gửi số giây. */
public record StudyTimeState(long studySeconds, boolean active) {
}
