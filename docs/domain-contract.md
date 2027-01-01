# CORE-01 — Hợp đồng dữ liệu và chức năng

Quy ước CORE-01 đã chốt, cập nhật cơ chế luyện từng từ. Stack Java 17, Servlet 6, JSP/EL/JSTL, Jakarta Persistence (JPA) + Hibernate, PostgreSQL, Tomcat 10.1. Một Lesson cộng đồng có một video và một bộ SRT. User hoặc admin đều đăng được.

## Model và ánh xạ dữ liệu

ID Java hiện là String chứa UUID; PostgreSQL dùng UUID. DB-01 chịu trách nhiệm chọn và kiểm chứng mapping UUID tương thích Hibernate/PostgreSQL, thống nhất với nhóm nếu cần đổi kiểu Java; hợp đồng API và session vẫn truyền UUID ở dạng chuỗi. Các lớp trong package business có constructor rỗng, getter/setter cho thuộc tính lưu trữ và implements Serializable; `ListeningAttempt.getAnswers()` là getter tính toán chỉ đọc, không có setter; Nhật bổ sung @Entity, @Id, @Column và annotation quan hệ trong DB-01. Service kiểm tra dữ liệu trước khi DAO ghi. Timestamp LocalDateTime lưu UTC; ngày học dùng Asia/Ho_Chi_Minh. Role chỉ USER hoặc ADMIN, tài khoản đăng ký mặc định USER.

| Model | Thuộc tính Java (kiểu) |
|---|---|
| User | id: String, fullName: String, email: String, passwordHash: String, role: String, coins: int |
| Lesson | id: String, title: String, youtubeUrl: String, durationSeconds: int, createdBy: User, topic: String, level: String, subtitleFileName: String, createdAt: LocalDateTime, segments: List&lt;ListeningSegment&gt; |
| ListeningSegment | id: String, position: int, startSeconds: double, endSeconds: double, transcript: String |
| ListeningAttempt | id: String, user: User, lesson: Lesson, startedAt: LocalDateTime, currentSegmentIndex: int, currentWordIndex: int, revealedWordCount: int, answers: List&lt;String&gt; (getter chỉ đọc), completed: boolean, correctWordCount: int, totalWordCount: int, studySeconds: long |
| VocabularyCard | id: String, userId: String, word: String, meaning: String, exampleSentence: String, reviewLevel: int, nextReviewDate: LocalDate |
| Pet | id: String, userId: String, name: String, level: int, xp: int, evolutionStage: int |
| StudyStreak | userId: String, currentStreak: int, longestStreak: int, shieldCount: int, daysTowardNextShield: int, lastStudyDate: LocalDate, lastProcessedDate: LocalDate |


- User đăng nhiều Lesson qua createdBy. User học nhiều Lesson qua ListeningAttempt; mỗi lần học lại là một attempt mới.
- Lesson chứa ít nhất một ListeningSegment. position bắt đầu 0, liên tục, timestamp hữu hạn và 0 <= startSeconds < endSeconds. Service kiểm tra endSeconds không vượt thời lượng bài; durationSeconds là số giây nguyên làm tròn lên khi cần.
- VocabularyCard, Pet và StudyStreak có userId để DAO xác định chủ sở hữu; User giữ nguyên các thuộc tính tài khoản. Một User có nhiều thẻ, một pet và một streak (unique user_id).
- Attempt.answers ánh xạ theo position gốc, chứa phần transcript đã mở theo thứ tự; phần chưa bắt đầu là null. currentSegmentIndex và currentWordIndex trên Attempt ghi nhận đoạn và vị trí của lần lưu gần nhất, bắt đầu từ 0. Vị trí từ dùng để chấm lấy từ AttemptAnswer của đoạn được chọn. revealedWordCount đếm từ mở bằng gợi ý trong toàn lượt; correctWordCount đếm từ tự nhập đúng. totalWordCount là tổng từ của toàn bài, correctWordCount + revealedWordCount <= totalWordCount. completed đánh dấu đã xử lý hết tất cả từ. Chi tiết lưu attempt_answers (attempt_id + segment_id), gồm tiến độ, nguồn mở từng từ (CORRECT/HINT), và dữ liệu đã mở để resume; DB-01 chốt schema và khóa ngoại.
- Quy ước ghi đáp án JPA: `getAnswers()` tổng hợp projection chỉ đọc từ các `AttemptAnswer`; không có field `answers` hay setter. Service khóa attempt trong transaction, tìm đáp án theo cặp attempt/segment hoặc tạo bằng `addSegmentAnswer(segment)`, persist đáp án mới rồi gọi `openWord(...)`; đồng bộ bộ đếm toàn lượt trước commit. Xem ví dụ tại [README, mục 8](../README.md#8-lưu-đáp-án-luyện-nghe-qua-attemptanswer--quy-ước-cho-pra).
- Model không dùng trực tiếp làm JSON public. passwordHash, phần transcript chưa mở và dữ liệu riêng người khác không xuất hiện ở response. Servlet dùng DTO/view attributes có các field cần thiết.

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
| GET | /attempts/segment | attemptId, segmentId. Đọc đoạn được chọn và tiến độ của lượt hiện tại. |
| POST | /attempts/answer | attemptId, segmentId, wordIndex, answerText. Thêm batch=true nếu gửi nhiều từ liên tiếp. |
| POST | /attempts/hint | attemptId, segmentId, wordIndex, mode (WORD hoặc SEGMENT) |
| POST | /attempts/complete | attemptId |
| GET | /attempts/result | attemptId |
| GET | /attempts/history | session |
| GET / POST | /vocabulary, /vocabulary/review | cardId hoặc dữ liệu form theo thao tác |
| GET | /pet, /admin/users, /admin/lessons | session |

## Hợp đồng giữa frontend và backend

Dữ liệu mở player từ PRA-03 (JSON hoặc DTO chuyển qua JSP):

```json
{"attemptId":"uuid-attempt","lessonId":"uuid-lesson","youtubeVideoId":"abcdefghijk","currentSegmentIndex":0,"currentWordIndex":0,"completed":false,"segments":[{"id":"uuid-segment","position":0,"startSeconds":0.5,"endSeconds":4.2}],"maskedWords":["*","****","*******"],"correctWordCount":0,"revealedWordCount":0,"totalWordCount":3}
```

Các ID trên là minh họa. Ví dụ transcript server giữ là “I love English”. Backend chia transcript thành các từ, bỏ khác biệt hoa/thường, dấu câu và khoảng trắng khi so sánh. Quy ước token: tách theo khoảng trắng, bỏ dấu câu ở hai đầu token, bỏ token rỗng, giữ dấu nháy/gạch nối bên trong từ. Giữ nguyên chữ và dấu câu gốc khi hiển thị từ đã mở. Đoạn có 0 token sau chuẩn hóa được bỏ qua khi tạo và xử lý lượt luyện. Trong DTO, `position` và `currentSegmentIndex` là chỉ số liên tục từ 0 trên danh sách đoạn luyện được. ID và timestamp vẫn lấy từ đoạn gốc, và PRA-04/PRA-05 phải dùng cùng tập đoạn đã lọc. Nếu cả bài có 0 token, trả `409 NO_PRACTICE_WORDS` trước khi tạo lượt. Backend sinh mặt nạ theo độ dài từ chuẩn hóa, gửi dấu sao cho từ chưa mở; chỉ hiển thị từ đã mở. Khi nhập liền câu, player gửi các từ từ vị trí chưa mở đầu tiên sau một khoảng ngừng gõ ngắn. Backend kiểm tra các từ liên tiếp theo thứ tự, lưu phần đúng trước từ sai và trả vị trí để người học sửa tiếp. Request không có `batch=true` vẫn chỉ nhận một từ.

- POST /attempts/answer chấm từ vị trí đang chờ của đoạn được gửi. Mỗi từ đúng chỉ tăng correctWordCount một lần. Khi gặp từ sai, vị trí dừng ở từ đó; các từ đúng đã lưu trước đó vẫn giữ điểm.
- POST /attempts/hint mode WORD mở từ hiện tại và tiến một vị trí, tăng revealedWordCount một lần. Mode SEGMENT mở toàn bộ từ còn lại của đoạn hiện tại, cộng số từ vừa mở vào revealedWordCount. Các từ tự nhập đúng trước đó giữ điểm.
- Khi hết từ trong đoạn, `segmentCompleted=true` và player giữ đoạn để người học xem lại rồi bấm **Tiếp theo**. `wordStates` cho biết từng từ là `HIDDEN`, `CORRECT` hay `HINT`; `completedSegmentIds` liệt kê mọi đoạn đã xong. PRA-06 chốt qua `/attempts/complete` khi tổng từ đúng và gợi ý bằng tổng từ của lượt.
- Trong lượt đang mở, GET /attempts/segment trả tiến độ của bất kỳ đoạn luyện được thuộc bài đó. Tua tới khoảng trống giữa các đoạn vẫn phát được video; player tạm ẩn phần nhập đáp án. Resume toàn lượt sau refresh hoặc đăng nhập lại thuộc PRA-05. Server kiểm tra ownership, segment thuộc lesson và wordIndex của đoạn. Request cũ nhận 409 kèm trạng thái của đoạn đó. Ghi đáp án, gợi ý và bộ đếm toàn lượt dùng cùng transaction và khóa bản ghi attempt.

Ví dụ sau khi tự nhập đúng I:

```json
{"segmentId":"uuid-segment","position":0,"isCorrect":true,"maskedWords":["I","****","*******"],"currentSegmentIndex":0,"currentWordIndex":1,"correctWordCount":1,"revealedWordCount":0,"totalWordCount":3,"completed":false}
```

Nếu bấm Hiện từ cho love, maskedWords thành ["I","love","*******"], currentWordIndex = 2, correctWordCount = 1, revealedWordCount = 1. Sau khi tự nhập English thì đạt 2/3 = 66,67%. Điểm tính từ số từ tự nhập đúng; nhập sai rồi tự sửa đúng vẫn nhận điểm. Các nút gợi ý không được tính điểm.

Lỗi JSON trả HTTP 400/401/403/404/409 phù hợp, body {"code":"INVALID_INPUT","message":"..."}; form hiển thị lỗi ở JSP, redirect sau thành công. UI dùng textContent hoặc JSTL c:out để hiển thị đầu vào.

## Tầng data (DAO) và transaction

Các lớp truy xuất dữ liệu đặt trong data với tên ...DB (UserDB, LessonDB, ...). Dùng EntityManager để thực hiện persist, find, merge, remove và JPQL có tham số; PostgreSQL JDBC Driver do Hibernate sử dụng ở tầng dưới.

- DB-01 thiết kế mapping Entity và khóa ngoại, bao gồm cách lưu tiến độ theo đoạn/từ trong attempt_answers. Có thể dùng Entity phụ hoặc mapping tập hợp phù hợp để lưu dữ liệu này; giữ 7 model nghiệp vụ và hợp đồng học tập đã chốt.
- DB-02 thêm Jakarta Persistence, Hibernate vào pom.xml, tạo src/main/resources/META-INF/persistence.xml và data/DBUtil.java quản lý EntityManagerFactory. Cấu hình database lấy từ môi trường chạy; tuyệt đối không commit mật khẩu thật.
- Tomcat chạy ứng dụng Servlet thuần; dùng transaction RESOURCE_LOCAL. Khởi tạo một EntityManagerFactory cho ứng dụng, đóng khi ứng dụng dừng. Mỗi nghiệp vụ mở EntityManager riêng, Service begin/commit/rollback và truyền cùng EntityManager cho các lớp ...DB trong giao dịch; luôn đóng sau khi xong. Không dùng chung EntityManager trong Servlet hoặc giữa các request.
- Tạo Lesson và toàn bộ segment cùng transaction. Đăng ký tạo User, Pet, StudyStreak cùng transaction. Khi cập nhật tiến độ/điểm hoặc phần thưởng đồng thời, khóa Entity phù hợp hoặc dùng cơ chế kiểm soát đồng thời đã thống nhất, tránh ghi nhận hai lần. User role, coins, XP và tiến độ chỉ lấy từ server.
- Schema được tạo/kiểm chứng từ mapping JPA trên PostgreSQL sạch. Không cấu hình tự xóa/tạo lại schema chứa dữ liệu thật khi khởi động. PostgreSQL JDBC Driver vẫn nằm trong WAR để Hibernate kết nối; nghiệp vụ truy xuất dữ liệu dùng JPA.

## Các quy tắc nghiệp vụ đã chốt

Các thành viên triển khai chức năng theo những quy tắc chung dưới đây.

| Vấn đề | Quy tắc thống nhất |
|---|---|
| Chấm đáp án | Nhập từng từ theo thứ tự, đúng mới mở từ và chuyển vị trí. Sai hoặc thừa từ giữ nguyên vị trí. Có nút Hiện từ và Hiện toàn bộ đoạn để mở từ chưa nghe được. |
| Tính điểm | Điểm = (Số từ tự nhập đúng / Tổng số từ trong bài) × 100. Từ dùng gợi ý không tính điểm. Nhập sai được thử lại, không trừ điểm. |
| File SRT | Sử dụng UTF-8, hỗ trợ có hoặc không có BOM. Dung lượng tối đa 2 MiB và tối đa 2.000 đoạn nghe. Kiểm tra định dạng, nội dung và timestamp trước khi lưu. |
| Video | Sử dụng YouTube Embed và IFrame Player API. Người đăng cung cấp file SRT tương ứng với video. |
| Sửa bài | Chủ bài hoặc admin được phép sửa. Khi bài đã có lượt luyện, chỉ được sửa tiêu đề, chủ đề và trình độ. |
| Xóa bài | Chủ bài hoặc admin chỉ được xóa bài chưa có lượt luyện, nhằm bảo toàn lịch sử học tập. |
| Gamification | Mỗi người dùng có tối đa 2 khiên bảo vệ streak. Các quy tắc chi tiết về streak, thưởng xu, XP, pet và lịch ôn từ được xác định tại RULE-01. |




## PRA-06 — Chốt lượt luyện và thời gian học

- `POST /attempts/complete` nhận `attemptId` duy nhất. Server khóa `ListeningAttempt` theo user trong session; xác minh trên toàn bộ các segment có token luyện được rằng mọi từ đều có một bản ghi `AttemptAnswer.openedWords` đúng vị trí, đúng token gốc và nguồn `CORRECT` hoặc `HINT`. Mỗi segment có thể được luyện theo thứ tự bất kỳ.
- Điểm được tính lại từ số nguồn `CORRECT` chia tổng token của toàn bài; nguồn `HINT` chỉ hoàn tất tiến độ, không cộng điểm. Không nhận `completed=true`, số điểm, số từ đúng/tổng từ hay timestamp từ client.
- `GET /attempts/result?attemptId=...` chỉ đọc kết quả đã hoàn thành thuộc user session. `GET /attempts/history` trả từng attempt riêng của user, không gộp các lần luyện lại.
- `POST /attempts/time` nhận `START`, `HEARTBEAT`, `PAUSE`; server dùng UTC clock để cộng `studySeconds`. Client chỉ gửi trạng thái, không gửi thời lượng. Client gửi heartbeat 10 giây khi trang đang visible/focused và có tương tác trong 20 giây gần nhất hoặc player đang chạy. Tab hidden/blur/pagehide dừng khoảng đo. Server bỏ qua khoảng heartbeat vượt 30 giây; đây là timeout guard, không cộng thời gian tab treo.
- Việc bấm hoàn thành lặp lại có tính idempotent: kết quả/điểm/thời gian đã chốt không đổi. Không trao xu/XP/streak ở PRA-06; các trường kết quả là dữ liệu đầu vào cho RULE-01.
