package vn.edu.hcmute.englishweb.dto;

/** Dữ liệu khôi phục lượt luyện nghe đang học dở hoặc đã lưu. */
public record PracticeResume(String lessonId, String youtubeVideoId, PracticeProgress progress) {
}
