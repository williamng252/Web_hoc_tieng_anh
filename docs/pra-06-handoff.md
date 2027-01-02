# PRA-06 handoff

## Phạm vi đã triển khai

- `AttemptCompleteServlet` + `PracticeService.complete`: xác minh tất cả token trong mọi playable segment từ persistence, khóa attempt, tính điểm từ CORRECT/HINT và chốt idempotent.
- `AttemptTimeServlet` + `StudyTimePolicy`: server tính giây theo heartbeat, không nhận time delta từ client.
- `ResultServlet` + `HistoryServlet`: dữ liệu trả về được truy vấn theo userId trong session.
- `PracticeResult` / `PracticeHistoryItem`: DTO riêng, không serialize Entity ra response.
- `views/practice/result.jsp` và `history.jsp`: kết quả và từng lượt riêng trong lịch sử, không còn dùng số liệu mẫu từ prototype.
- Migration `database/migrations/V20270102__pra06_attempt_results_and_study_time.sql` cho database đã tồn tại từ PRA-05.

## Bảo đảm phía server

1. Completion nhận attemptId, userId luôn lấy từ session.
2. Attempt được khóa `PESSIMISTIC_WRITE`; yêu cầu answer/time/complete tranh chấp cùng một attempt sẽ được tuần tự hóa.
3. Server đối chiếu số lượng, vị trí, chữ gốc và nguồn từng từ đã lưu. Thiếu từ hoặc dữ liệu mâu thuẫn trả 409.
4. Điểm = `CORRECT / TOTAL × 100`; `HINT` không cộng điểm.
5. Complete lặp lại trả kết quả đã chốt, không tính lại.
6. History chỉ truy vấn attempt của user hiện tại; mỗi attempt là một lần học riêng.
7. Không cộng xu, XP, pet hoặc streak trước RULE-01.

## Quy ước thời gian PRA-06

- Heartbeat client: 10 giây.
- Cửa sổ tương tác trước khi tự pause: 20 giây; video đang phát có thể giữ trạng thái hoạt động.
- Tab hidden / window blur / pagehide gửi PAUSE.
- Server chỉ cộng interval tối đa 30 giây; gap lớn hơn bị loại bỏ.
- Timestamp và số giây do server quyết định.

Đây là quy ước triển khai được ghi lại vì contract/worklog mô tả yêu cầu pause/hidden/timeout nhưng không đưa ra con số timeout cụ thể.

## Kiểm thử và giới hạn bàn giao

- JavaScript syntax: `node --check src/main/webapp/assets/js/dictation-player.js`.
- JavaScript tests: `node --test src/test/js/dictation-player.test.cjs` — 9/9 passed trong môi trường dựng ZIP.
- `StudyTimePolicy` compile với `javac --release 17`; đã thêm `StudyTimePolicyTest` cho JUnit.
- Chưa chạy `mvn clean verify` hoặc kiểm thử tích hợp PostgreSQL/Tomcat vì môi trường tạo bản bàn giao không có Maven và không có kết nối tải dependency. Thành viên nhận code cần Reload Maven rồi chạy `clean → verify` và kiểm tra database theo `README-INTELLIJ-PRA06.md`.
