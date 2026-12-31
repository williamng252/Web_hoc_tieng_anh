# LESS-02-FE/BE — Đăng bài nghe cộng đồng kèm SRT

## Đường dẫn sử dụng thật

- `GET /lessons/create`: hiển thị form nhập liệu thật, yêu cầu đăng nhập.
- `POST /lessons/preview`: nhận multipart, xác thực metadata/URL/SRT và trả JSON preview; không ghi database.
- `POST /lessons/create`: chỉ lưu khi có preview ticket hợp lệ trong cùng session và dữ liệu gửi lên khớp chính xác với lần preview gần nhất.

Navigation, CTA trang chủ, footer và các nút Đăng bài trên màn prototype đã được trỏ đến `/lessons/create`. Đường dẫn cũ `/ui-preview?screen=upload` được chuyển hướng sang form nghiệp vụ. Menu trong chế độ xem trước cũng mở form thật; không còn đưa người dùng vào màn upload giả lập.

## Frontend

`WEB-INF/views/lesson/create.jsp` là form nghiệp vụ, không phải trang prototype. Các trường nhập/chọn gồm:

- Tiêu đề bài nghe (bắt buộc, tối đa 120 ký tự).
- URL YouTube (bắt buộc).
- Chủ đề (bắt buộc).
- Trình độ A1–C2 (bắt buộc).
- File `.srt` (bắt buộc); hỗ trợ chọn file hoặc kéo-thả.

`assets/js/lesson-create.js` hiển thị tên/dung lượng file, gọi preview qua `window.appFetch` (gửi CSRF header), render các đoạn bằng `textContent`, khóa nút Lưu khi trường/file thay đổi và chỉ mở khóa sau preview thành công. Nội dung transcript được coi là dữ liệu không tin cậy, không render bằng `innerHTML`.

## Backend

| Lớp | Trách nhiệm |
|---|---|
| `LessonPreviewServlet` | Nhận preview multipart, kiểm tra metadata và URL/SRT, lưu fingerprint preview vào session rồi trả JSON. |
| `LessonCreateServlet` | Hiển thị form và nhận lệnh lưu; tiêu thụ preview ticket một lần; lấy user ID từ session. |
| `LessonServletSupport` | Kiểm tra Part, đuôi `.srt`, kích thước, serialize JSON an toàn và tạo SHA-256 fingerprint từ toàn bộ trường + byte file. |
| `LessonService` | Chuẩn hóa dữ liệu, parse lại URL/SRT ở server, tạo Lesson và ListeningSegment trong một transaction. |
| `LessonDB`, `SegmentDB` | DAO JPA nhận EntityManager từ transaction, không tự commit/rollback. |
| `SrtUploadStorage` | Stage file, publish bằng UUID `.srt`, từ chối thư mục nằm trong public web root. |

### Quy tắc lưu

- User và ADMIN dùng cùng endpoint; `createdBy` luôn lấy từ `currentUserId` trong session, không lấy từ form.
- Backend parse lại SRT khi Save, không tin kết quả preview phía trình duyệt.
- Preview ticket được tạo sau preview thành công và gắn với title, URL, topic, level và chính xác byte SRT. Ticket bị xóa khi bắt đầu Save; request sửa dữ liệu, bỏ qua preview hoặc gửi lại ticket cũ đều bị từ chối.
- Một Lesson và tất cả ListeningSegment được lưu qua cùng EntityManager/transaction. Nếu lỗi, transaction rollback và file đã publish được dọn.
- File nguồn được lưu ngoài web root với tên UUID do server tạo. Mặc định: `${user.home}/.listenlab/uploads`; có thể cấu hình `LESSON_UPLOAD_DIR`.
- Không thay đổi schema: dùng Entity `Lesson` và `ListeningSegment` đã được ánh xạ trong Epic 2.

## Giới hạn phạm vi

LESS-03 (truy vấn thư viện và trang chi tiết) do task khác đảm nhận. Phần này bảo đảm bài mới được lưu trong PostgreSQL theo đúng domain contract; giao diện thư viện động chỉ có thể hiển thị bài sau khi tích hợp LESS-03. `durationSeconds` được suy ra từ timestamp kết thúc lớn nhất trong SRT và làm tròn lên; parser không xác nhận video ID có tồn tại trên YouTube hay runtime thật của video.
