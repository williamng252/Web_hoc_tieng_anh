# LESS-04 — Bài của tôi, sửa/xóa và bảo toàn lịch sử

## Phạm vi

Triển khai trên nền `master` sau LESS-01/02, giữ nguyên API preview/publish, parser, schema và các chức năng AUTH. LESS-03 thư viện/chi tiết vẫn là phần tích hợp riêng; LESS-04 đọc trực tiếp các bài đã đăng qua LESS-02 nên không phụ thuộc màn thư viện mẫu.

| Method | Route | Hành vi |
|---|---|---|
| GET | `/lessons/mine?page=1` | Chỉ bài có `created_by` là user trong session, kể cả khi user là admin. Phân trang 20 bài. |
| GET | `/lessons/update?lessonId=...` | Form sửa, phải là chủ bài hoặc admin. |
| POST | `/lessons/update` | Lưu metadata; tùy chọn thay video/SRT nếu chưa có lượt luyện. |
| GET | `/lessons/delete?lessonId=...` | Chỉ xem xác nhận, không thay đổi dữ liệu. |
| POST | `/lessons/delete` | Xóa bài chưa có lượt luyện; luôn kiểm tra lại quyền và lịch sử. |

Menu Bài của tôi và alias `/ui-preview?screen=my-lessons` mở route thật. Các màn preview khác vẫn giữ nguyên. Form tạo bài và các URL cũ của LESS-02 không đổi.

## Áp dụng slide môn học

- Chương 4–5: form GET/POST, multipart, `HttpServlet`, `getParameter`, forward lỗi và redirect sau khi thành công.
- Chương 6–9: JSP chỉ nhận JavaBean DTO (`ManagedLesson`, `MyLessonsPage`), EL/JSTL `c:forEach`, `c:choose`, `c:url`, `c:out`, escape thuộc tính HTML. Không dùng scriptlet hoặc truy vấn DB trong JSP.
- Chương 7: user ID lấy từ session; thông báo một lần qua session; không tin trường `userId`, `createdBy`, `role` trong form.
- Chương 13: Service mở transaction qua `Transactions`, DAO nhận cùng EntityManager; commit/rollback và dirty checking của entity managed. Dùng JPA native query ở đúng một điểm khóa PostgreSQL đặc thù, không thêm JDBC CRUD riêng.
- Chương 20: dùng lại AuthFilter/CSRF; bổ sung filter chỉ cho multipart update để phân loại lỗi dung lượng trước khi CSRF đọc body.

Giữ `jakarta.*` và JSTL URI của project để chạy Tomcat 10.1, tương đương các API `javax.*` trong slide cũ.

## Quyền và lịch sử

`LessonService` tải user bằng ID từ session và kiểm tra role hiện tại trong DB. User thường chỉ được quản lý bài do mình tạo; admin được quản lý bài người khác. Request giả role admin, owner, duration hoặc transcript không được dùng để cập nhật entity.

Theo CORE-01, khi **có bất kỳ ListeningAttempt nào**, kể cả chưa hoàn thành:

- Được sửa `title`, `topic`, `level`.
- Không được đổi video, SRT, thời lượng, timestamp, transcript hoặc xóa bài.
- Các attempt, đáp án, từng từ đã mở, nguồn CORRECT/HINT và điểm không bị cập nhật.

Server kiểm tra lại trong POST; ẩn/khóa nút FE chỉ giúp giải thích. Form mở trước khi xuất hiện lượt luyện cũng bị chặn thay media khi submit. Bài không có lượt luyện được thay SRT, tạo lại segments và tính thời lượng từ timestamp kết thúc lớn nhất theo quy tắc LESS-02.

### Khóa đồng thời

DAO khóa lesson bằng `SELECT id ... FOR UPDATE` qua JPA native query, sau đó đọc entity và đếm attempts trong cùng transaction. Lý do: Hibernate 6.6.4 PostgreSQL SQL AST sinh `FOR NO KEY UPDATE` khi dùng `PESSIMISTIC_WRITE`; kiểu khóa đó cho FK KEY SHARE của một attempt mới đi qua. Đã có test PostgreSQL thực phát hiện khác biệt này. Khóa tường minh chặn insert FK cho đến khi transaction quản lý bài kết thúc.

Khi triển khai PRA/start, cần khóa cùng lesson **trước khi đọc segments và tính tổng từ**, sau đó mới tạo attempt. FK khóa được việc insert nhưng không thể ngăn code PRA tương lai tự đọc dữ liệu cũ vào bộ nhớ trước khi chờ khóa. Không sửa luồng PRA chưa tồn tại trong task này.

## DB và SRT

- Dùng chung `LESSON_UPLOAD_DIR` với LESS-02; giữ cấu hình này qua các lần restart. Không chuyển thư mục mà bỏ quên các file cũ.
- File mới được parse và stage/publish bằng tên UUID trước khi DB commit. Chỉ thay file/segments khi quyền và lịch sử cho phép.
- Nếu parse, lưu file hoặc commit thất bại: rollback DB, giữ file nguồn cũ, dọn file mới/staging. Test đã ép lỗi persistence sau publish để kiểm chứng.
- Chỉ sau commit mới dọn source cũ không còn lesson nào tham chiếu. `deleteManaged` chỉ xóa regular file UUID `.srt` trong kho, không xóa thư mục/symlink/đường dẫn client. Tên legacy/demo không thuộc kho được giữ nguyên.
- Nếu dọn file sau commit bị lỗi: thao tác DB vẫn thành công, giao diện báo rõ việc dọn file còn chờ, log ghi tên file cần kiểm tra. Không báo sai rằng DB đã rollback, không xóa dữ liệu lịch sử để cố dọn file.
- DB và filesystem không có distributed transaction: process bị kill hoặc ổ đĩa lỗi có thể để lại source không còn tham chiếu. Giữ các file đó cho tới khi quản trị viên xác nhận không còn tham chiếu; không chạy lệnh xóa hàng loạt kho upload.

Trước khi dọn một file được log báo chờ, kiểm tra tên chính xác bằng truy vấn chỉ đọc:

```sql
SELECT id, title FROM lessons WHERE subtitle_file_name = 'TEN_UUID_CU.srt';
```

Chỉ dọn đúng regular file đó trong kho sau khi không còn dòng tham chiếu và đã kiểm tra các tác vụ đang chạy. Không có thay đổi schema hay cơ chế xóa dây chuyền attempt/answer.

## HTTP và lỗi

- Không đăng nhập: AuthFilter chuyển GET về login hoặc trả 401 cho mutation/JSON.
- Sai quyền: 403; ID sai: 400; bài không tồn tại: 404; bài có lịch sử nhưng bị yêu cầu thay media/xóa: 409.
- Tên/chủ đề rỗng hoặc quá giới hạn, level ngoài A1–C2, URL/SRT sai: 400; giữ form và thông báo lỗi. Khi form bị lỗi, phải chọn lại file do chính sách trình duyệt.
- Multipart quá giới hạn: 413, kể cả native form có CSRF trong body. `LessonUpdateMultipartFilter` chỉ map `/lessons/update`, chạy sau AuthFilter và trước CsrfFilter; multipart hợp lệ vẫn bắt buộc đi tiếp qua CSRF.
- Lỗi server: thông báo chung, không lộ stacktrace/hash. Mọi response quản lý bài đặt `Cache-Control: no-store`. HTML dùng form POST/redirect/GET; request `Accept: application/json` nhận JSON kết quả/error.
- Danh sách, form sửa/xóa không nhúng transcript/đáp án hoặc nguyên entity User. URL YouTube chỉ hiển thị như text/input, không tự tải video hay tài nguyên bên ngoài.

## Cách chạy và nghiệm thu

1. Build `mvn verify`, Stop rồi Run lại Smart Tomcat; đăng nhập hoặc tạo tài khoản thật (user demo seed không có mật khẩu login).
2. Dùng `/english-web/lessons/create` để đăng bài qua preview + publish của LESS-02.
3. Mở `/english-web/lessons/mine`: kiểm tra danh sách của đúng tài khoản; tài khoản chưa đăng bài phải thấy empty state.
4. Sửa metadata, thử thay video/SRT ở bài chưa có lịch sử; xác nhận nội dung còn sau restart.
5. Dùng tài khoản B gửi trực tiếp GET/POST với lessonId của A: bị 403, DB và source giữ nguyên. Admin thật có quyền sửa/xóa bài chưa có lịch sử; giả role trong request không có tác dụng.
6. Với bài có attempt, sửa metadata được; gửi trực tiếp video/SRT mới hoặc POST xóa bị 409, các IDs segments/answers/attempts, transcript, điểm và source giữ nguyên.
7. Mở trang xác nhận xóa bằng GET: chưa xóa. POST hợp lệ mới xóa đúng bài, segments và source không còn được tham chiếu.
8. Kiểm tra thiếu/sai CSRF, SRT trống/sai UTF-8/quá lớn, metadata rỗng, title chứa HTML, stale form và phân trang.

### Tự động

Mặc định `mvn verify` chạy unit test; các test cần DB chỉ chạy khi bật cờ trong **chính Terminal Maven** cùng DB_URL/DB_USER/DB_PASSWORD. Không commit mật khẩu. Biến trong cấu hình Smart Tomcat không tự truyền sang Terminal.

```powershell
$env:DB_SCHEMA_ACTION='validate'
$env:LESSON_DB_TESTS='true'
$env:PROFILE_DB_TESTS='true'
mvn verify
```

`LessonManagementDatabaseTest` tạo fixture riêng rồi dọn đúng fixture: ownership/admin, list/paging, lịch sử đáp án, metadata/media, xóa, rollback DB/file, cleanup lỗi và khóa PostgreSQL với FK insert đồng thời. Các test AUTH-04/LESS-01/02 cũ được chạy cùng để phát hiện hồi quy.

`src/test/scripts/less04-integration.py` dành cho **test deployment local** đã chạy, có private upload riêng nằm dưới `target`. Cần thêm `PSQL_EXECUTABLE` và `LESS04_TEST_UPLOAD_DIR` khớp `LESSON_UPLOAD_DIR` của test server. Script tự tạo ba tài khoản tạm (một admin chỉ cho test), thực hiện preview/publish, sửa/xóa, quyền, CSRF và validation qua HTTP; cuối cùng xóa đúng fixture và file UUID của nó. Không chạy script trên môi trường dùng thật.

## Kết quả kiểm chứng

- Java 17 + Maven `verify`, bật cả `LESSON_DB_TESTS` và `PROFILE_DB_TESTS`: **35 test qua, không lỗi hay bỏ qua**. Kiểm thử khóa FK insert đã thất bại với PESSIMISTIC_WRITE cũ và qua sau khi dùng FOR UPDATE tường minh.
- Tomcat 10.1.61 + PostgreSQL 17 local: script HTTP qua toàn bộ các ca đăng ký/đăng nhập, preview/publish cũ, danh sách riêng, gọi trực tiếp ID người khác, role admin bị thu hồi, metadata/media, xóa, validation, CSRF, native multipart >2 MiB, bảo toàn history, AUTH-04 và các trang dùng chung. Riêng lỗi >2 MiB đã xác nhận trả 413 thay vì 403.
- Microsoft Edge qua Playwright: desktop 1280×900, mobile 375×812; danh sách, sửa, xác nhận xóa, phần media bị khóa khi có lịch sử đều render; không tràn ngang toàn trang. Đã submit form sửa bằng trình duyệt thật, nhận redirect và thông báo lưu thành công. Không có page error JavaScript trong các bước này. Ảnh kiểm tra được lưu local dưới `target/less04-*.png`, không đưa vào Git.
- Các tài khoản/lesson/attempt thử, nguồn SRT và tiến trình Tomcat riêng đã được dọn sau kiểm tra. Không đổi schema hoặc xóa dữ liệu sẵn có của nhóm. Những route còn là preview chỉ được kiểm tra render; không coi đó là kiểm thử đầy đủ nghiệp vụ tương lai của LESS-03/PRA/VOC.
