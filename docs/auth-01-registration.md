# AUTH-01-BE — Đăng ký tài khoản

Người phụ trách: Thành Huy.

## Hợp đồng

- GET và POST /register. Các trường fullName, email, password, confirmPassword.
- Lỗi theo trường: request attribute errors (Map); fullName và email được giữ lại,
  mật khẩu không được đưa vào request attribute hoặc session.
- Thành công chuyển hướng /login?registered=1; AUTH-02 xử lý trang đích.
- Role USER, 0 coins do server đặt; không lấy role từ form.
- User, Pet và StudyStreak dùng cùng một EntityManager và transaction.
- Unique index users_email_ci_uq xử lý cả trường hợp đăng ký đồng thời.
- Session csrfToken theo CORE-01, kiểm tra tạm tại servlet trước khi AUTH-03
  có filter chung. Không thay đổi các route khác.

## Các lựa chọn cần thống nhất khi review

- Password4j 1.8.4, Argon2id (19 MiB, 2 vòng, 1 luồng, 32 byte hash, salt 16 byte).
  AUTH-02 tái sử dụng PasswordHasher.verify. Tài khoản demo có hash giả không đăng nhập được.
- Mật khẩu 15–128 điểm mã Unicode, không bắt buộc ký tự đặc biệt; không cắt hoặc trim mật khẩu.
- Họ tên tối đa 120 ký tự, email ASCII tối đa 254 ký tự; chuẩn hóa email bằng Locale.ROOT.
- Pet Bee, level 1, xp 0, evolutionStage 0; streak và khiên 0, ngày học chưa có.
  RULE-01 có thể bổ sung quy tắc; đây là đề xuất ban đầu theo default Entity.
- JSP tối thiểu chỉ để kiểm thử Backend. AUTH-01-FE sẽ thay bằng layout chung.
- Chưa bao gồm xác minh email, giới hạn tần suất đăng ký và kiểm tra danh sách
  mật khẩu phổ biến; các nội dung này cần xem xét trước khi triển khai công khai.

## Kết quả nghiệm thu

Ngày kiểm thử: 24/12/2026.

Môi trường: Smart Tomcat 10.1, PostgreSQL, JPA/Hibernate.

| Mã | Nội dung kiểm thử | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| TC-01 | Maven clean verify | BUILD SUCCESS | PASS |
| TC-02 | Đăng ký hợp lệ | Tạo đủ User, Pet và StudyStreak | PASS |
| TC-03 | Email trùng | Báo email đã được sử dụng, không tạo thêm tài khoản | PASS |
| TC-04 | Email trùng khác hoa/thường | HTTP 400 | PASS |
| TC-05 | Họ tên trống | HTTP 400 | PASS |
| TC-06 | Email không hợp lệ | HTTP 400 | PASS |
| TC-07 | Mật khẩu quá ngắn | HTTP 400 | PASS |
| TC-08 | Xác nhận mật khẩu không khớp | HTTP 400 | PASS |
| TC-09 | Gửi role=ADMIN và coins=999999 | Database vẫn lưu USER và 0 coins | PASS |
| TC-10 | POST thiếu CSRF token | HTTP 403 | PASS |
| TC-11 | POST sai CSRF token | HTTP 403 | PASS |
| TC-12 | Kiểm tra dữ liệu sau lỗi CSRF | Không tạo tài khoản mới | PASS |
| TC-13 | Kiểm tra định dạng password_hash | Có tiền tố Argon2id | PASS |
| TC-14 | Kiểm tra trạng thái khởi tạo | Pet Bee, level 1, XP 0; streak và khiên 0 | PASS |
| TC-15 | Giả lập lỗi khi lưu StudyStreak | Không lưu User, Pet hoặc StudyStreak | PASS |
| TC-16 | Đăng ký lại sau khi gỡ lỗi giả lập | Cả ba bảng đều có một bản ghi | PASS |
| TC-17 | Hai request đồng thời cùng email | Một HTTP 400, database chỉ có một User, một Pet và một StudyStreak | PASS |

### Bằng chứng kiểm thử rollback

Kiểm thử trên database riêng english_web_auth_test,
không thay đổi database phát triển english_web_jpa.

Tạm thời thêm CHECK constraint auth_test_force_failure
vào bảng study_streaks để mô phỏng lỗi lưu dữ liệu.

Log Hibernate xác nhận lỗi vi phạm constraint
auth_test_force_failure khi ghi study_streaks.

| Bảng | Ban đầu | Sau lỗi | Sau khi đăng ký lại |
|---|---:|---:|---:|
| users | 0 | 0 | 1 |
| pets | 0 | 0 | 1 |
| study_streaks | 0 | 0 | 1 |

Constraint kiểm thử đã được gỡ trước khi đăng ký lại.

Kết quả xác nhận tính nguyên tử của transaction đăng ký:
User, Pet và StudyStreak được lưu cùng nhau hoặc rollback
toàn bộ khi xảy ra lỗi.

### Phạm vi và giới hạn kiểm thử

- Các ca trên được kiểm thử thủ công qua trình duyệt,
  PowerShell, pgAdmin và log Tomcat.
- Maven verify xác nhận build, không thay thế kiểm thử tích hợp.
- Đã gửi hai request gần như đồng thời. Database chỉ lưu một tài khoản. Chưa xác nhận HTTP 302 do lỗi xử lý redirect của PowerShell 5.1 và chưa xác nhận hai transaction cùng đến bước INSERT.
- Chưa kiểm thử xác thực mật khẩu khi đăng nhập (AUTH-02).
- Kiểm tra tiền tố Argon2id chưa thay thế kiểm thử PasswordHasher.verify.
- Trang login đích chưa được triển khai bởi AUTH-02.
- Giao diện đăng ký chính thức thuộc AUTH-01-FE.
- Các lựa chọn kỹ thuật ở trên cần được thống nhất khi review.
