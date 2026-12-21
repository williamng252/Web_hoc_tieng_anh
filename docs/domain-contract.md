# CORE-01 — Hợp đồng dữ liệu và chức năng

Dự thảo để nhóm review. Stack Java 17, Servlet 6, JSP/EL/JSTL, JDBC, PostgreSQL, Tomcat 10.1. Một Lesson cộng đồng có một video và một bộ SRT. User hoặc admin đều đăng được.

## Model và ánh xạ dữ liệu

ID Java là String chứa UUID; PostgreSQL dùng UUID, JDBC bind UUID qua setObject. Các lớp là JavaBean có constructor rỗng và getter/setter. Service kiểm tra dữ liệu trước khi DAO ghi. Timestamp LocalDateTime lưu UTC; ngày học dùng Asia/Ho_Chi_Minh. Role chỉ USER hoặc ADMIN, tài khoản đăng ký mặc định USER.

| Model | Thuộc tính Java (kiểu) |
|---|---|
| User | id: String, fullName: String, email: String, passwordHash: String, role: String, coins: int |
| Lesson | id: String, title: String, youtubeUrl: String, durationSeconds: int, createdBy: User, topic: String, level: String, subtitleFileName: String, createdAt: LocalDateTime, segments: List&lt;ListeningSegment&gt; |
| ListeningSegment | id: String, position: int, startSeconds: double, endSeconds: double, transcript: String |
| ListeningAttempt | id: String, user: User, lesson: Lesson, startedAt: LocalDateTime, currentSegmentIndex: int, answers: List&lt;String&gt;, completed: boolean, correctWordCount: int, totalWordCount: int, studySeconds: long |
| VocabularyCard | id: String, userId: String, word: String, meaning: String, exampleSentence: String, reviewLevel: int, nextReviewDate: LocalDate |
| Pet | id: String, userId: String, name: String, level: int, xp: int, evolutionStage: int |
| StudyStreak | userId: String, currentStreak: int, longestStreak: int, shieldCount: int, daysTowardNextShield: int, lastStudyDate: LocalDate, lastProcessedDate: LocalDate |


- User đăng nhiều Lesson qua createdBy. User học nhiều Lesson qua ListeningAttempt; mỗi lần học lại là một attempt mới.
- Lesson chứa ít nhất một ListeningSegment. position bắt đầu 0, liên tục, timestamp hữu hạn và 0 <= startSeconds < endSeconds. Service kiểm tra endSeconds không vượt thời lượng bài; durationSeconds là số giây nguyên làm tròn lên khi cần.
- VocabularyCard, Pet và StudyStreak có userId để DAO xác định chủ sở hữu; User giữ nguyên các thuộc tính tài khoản. Một User có nhiều thẻ, một pet và một streak (unique user_id).
- Attempt.answers ánh xạ theo position; phần chưa nộp là null, câu rỗng đã nộp là chuỗi rỗng. currentSegmentIndex chỉ đoạn đang luyện, completed đánh dấu đã xong. correctWordCount <= totalWordCount, studySeconds >= 0. Chi tiết đáp án lưu bảng attempt_answers với khóa attempt_id + segment_id và kiểm tra cùng lesson. DB-01 chốt schema và khóa ngoại.
- Model không dùng trực tiếp làm JSON public. passwordHash, transcript chưa nộp và dữ liệu riêng người khác không xuất hiện ở response. Servlet dùng DTO/view attributes có các field cần thiết.

## Session, quyền và route đề xuất

Session currentUserId (String UUID), currentUserRole (String USER/ADMIN); CSRF token lưu session (csrfToken), form csrfToken hoặc header X-CSRF-Token. Backend lấy userId và quyền từ session, đổi session ID khi login. GET đọc dữ liệu, POST thay đổi dữ liệu. Context /english-web; JSP dùng c:url.

| Method | Route | Dữ liệu chính |
|---|---|---|
| GET / POST | /register | fullName, email, password, confirmPassword |
| GET / POST | /login | email, password |
| POST | /logout | csrfToken |
| GET / POST | /profile | fullName khi POST |
| GET | /lessons | topic, level (tùy chọn) |
| GET | /lessons/detail | lessonId |
| GET / POST | /lessons/create | title, youtubeUrl, topic, level, subtitleFile (multipart) |
| POST | /lessons/preview | youtubeUrl, subtitleFile |
| GET | /lessons/mine | session |
| POST | /lessons/update, /lessons/delete | lessonId, trường được phép sửa |
| POST | /attempts/start | lessonId |
| GET | /attempts/resume | attemptId |
| POST | /attempts/answer | attemptId, segmentId, answerText |
| POST | /attempts/complete | attemptId |
| GET | /attempts/result | attemptId |
| GET | /attempts/history | session |
| GET / POST | /vocabulary, /vocabulary/review | cardId hoặc dữ liệu form theo thao tác |
| GET | /pet, /admin/users, /admin/lessons | session |

## Hợp đồng giữa frontend và backend

Dữ liệu mở player (JSON hoặc DTO chuyển qua JSP, chưa triển khai):
```json
{"attemptId":"uuid-attempt","lessonId":"uuid-lesson","youtubeVideoId":"abcdefghijk","currentSegmentIndex":0,"completed":false,"segments":[{"id":"uuid-segment","position":0,"startSeconds":0.5,"endSeconds":4.2}],"answers":[null]}
```
Các giá trị uuid-* là minh họa; ID thực là UUID. Không gửi transcript đáp án trước khi nộp. Request POST /attempts/answer gửi attemptId, segmentId, answerText; server kiểm tra chủ lượt và đoạn thuộc bài. Response đề xuất:
```json
{"segmentId":"uuid-segment","position":0,"correctWordCount":3,"totalWordCount":4,"isCorrect":false,"transcript":"I like green tea","currentSegmentIndex":1,"completed":false}
```
Đếm điểm tổng theo từng đáp án đã lưu, gửi lại đoạn cập nhật bản ghi thay vì cộng dồn. Thao tác hoàn thành lặp giữ kết quả. Lỗi JSON trả HTTP 400/401/403/404/409 phù hợp, body { "code": "INVALID_INPUT", "message": "..." }; form hiển thị lỗi ở JSP, redirect sau thành công. UI dùng textContent hoặc JSTL c:out để hiển thị đầu vào.

## DAO và transaction

Service quyết định quyền và quản lý transaction, truyền cùng Connection tới DAO liên quan. DAO dùng PreparedStatement, try-with-resources, không tự commit transaction của Service. Tạo Lesson và toàn bộ segment cùng transaction. Đăng ký tạo User, Pet, StudyStreak cùng transaction. User role, coins, XP và tiến độ lấy từ server. DB-01 và DB-02 triển khai chi tiết.

## Các quy tắc nghiệp vụ đã chốt

Các thành viên triển khai chức năng theo những quy tắc chung dưới đây.

| Vấn đề | Quy tắc thống nhất |
|---|---|
| Chấm đáp án | Bỏ qua khác biệt chữ hoa, chữ thường, dấu câu và khoảng trắng. Sử dụng thuật toán LCS để đối chiếu từ theo thứ tự và xác định từ đúng, sai, thiếu hoặc thừa. |
| Tính điểm | Điểm phần trăm = (Số từ đúng / Tổng số từ trong transcript) × 100. Đáp án chỉ được xem là đúng hoàn toàn khi không có từ sai, thiếu hoặc thừa. |
| File SRT | Sử dụng UTF-8, hỗ trợ có hoặc không có BOM. Dung lượng tối đa 2 MiB và tối đa 2.000 đoạn nghe. Kiểm tra định dạng, nội dung và timestamp trước khi lưu. |
| Video | Sử dụng YouTube Embed và IFrame Player API. Người đăng cung cấp file SRT tương ứng với video. |
| Sửa bài | Chủ bài hoặc admin được phép sửa. Khi bài đã có lượt luyện, chỉ được sửa tiêu đề, chủ đề và trình độ. |
| Xóa bài | Chủ bài hoặc admin chỉ được xóa bài chưa có lượt luyện, nhằm bảo toàn lịch sử học tập. |
| Gamification | Mỗi người dùng có tối đa 2 khiên bảo vệ streak. Các quy tắc chi tiết về streak, thưởng xu, XP, pet và lịch ôn từ được xác định tại RULE-01. |


