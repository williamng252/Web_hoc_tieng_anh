# PostgreSQL — DB-01 và DB-02

Schema dựa trên [hợp đồng CORE-01](../docs/domain-contract.md). Mở [ERD_database.drawio](ERD_database.drawio) và chọn trang **ERD PostgreSQL — DB-01** để xem sơ đồ 8 bảng. File SQL `001_init.sql` là nguồn cấu trúc database dùng khi triển khai.

Sơ đồ thể hiện `UNIQUE (lesson_id, position)` của `listening_segments` và khóa chính ghép `(attempt_id, segment_id)` của `attempt_answers`. Bảng đáp án có hai khóa ngoại ghép dùng chung `lesson_id` để bảo đảm đoạn nghe thuộc bài của lượt luyện. `(attempt_id, lesson_id)` tham chiếu `listening_attempts (id, lesson_id)` và `(segment_id, lesson_id)` tham chiếu `listening_segments (id, lesson_id)`. Mỗi bảng đích có `UNIQUE (id, lesson_id)`.

## Tạo database local và nạp dữ liệu

Kết nối bằng tài khoản quản trị PostgreSQL local. Ví dụ dùng `psql -h localhost -p 5432 -U postgres -d postgres -W`. Tạo role và database khi chúng chưa tồn tại. `\password` hỏi mật khẩu tương tác.

```sql
CREATE ROLE english_web LOGIN;
\password english_web
CREATE DATABASE english_web OWNER english_web;
```

Từ thư mục gốc repo, chạy các lệnh sau. Nếu `psql` chưa có trong `PATH` trên Windows, dùng đường dẫn đến `psql.exe`, chẳng hạn `& 'D:\PostgreSQL\bin\psql.exe'` trong PowerShell.

```text
psql -X -h localhost -p 5432 -U english_web -d english_web -W -v ON_ERROR_STOP=1 -1 -f database/001_init.sql
psql -X -h localhost -p 5432 -U english_web -d english_web -W -v ON_ERROR_STOP=1 -1 -f database/dev_seed.sql
psql -X -h localhost -p 5432 -U english_web -d english_web -W -v ON_ERROR_STOP=1 -f database/verify_schema.sql
```

`001_init.sql` là baseline cho DB sạch và chỉ chạy một lần. Nếu máy đã nạp SQL nháp trước CORE-01, dùng database local mới, ví dụ `english_web_core01`, và dùng tên đó nhất quán trong các lệnh và `DB_URL`. Giữ database cũ nếu còn dữ liệu cần dùng. Sau khi nhóm áp dụng baseline này, thay đổi đi qua migration mới.

`dev_seed.sql` dành cho local, tạo hai user giả, một bài và ba đoạn ở vị trí `0`, `1`, `2`. Hai tài khoản có giá trị `password_hash` đánh dấu vô hiệu để thử dữ liệu. URL video và tên SRT minh họa dữ liệu, không yêu cầu có video hay file thật. `verify_schema.sql` yêu cầu DB sạch đã nạp seed, kiểm tra ràng buộc rồi rollback toàn bộ thay đổi do kiểm thử tạo ra.

## Ánh xạ Java và JDBC

| Dữ liệu | Cách ánh xạ |
|---|---|
| ID | Model giữ UUID dạng `String`. DAO bind `UUID.fromString(id)` qua `setObject` và đọc `getObject(column, UUID.class)`. Service cấp UUID cho thực thể mới. |
| Bài và đoạn | `youtube_url` lưu URL đã được Service xác thực, DTO lấy video ID từ URL. `duration_seconds` là số giây làm tròn lên. Timestamp SRT lưu chính xác bằng mili giây trong `start_ms`/`end_ms`. Khi đọc, chia cho `1000.0` để gán `startSeconds`/`endSeconds`. Khi ghi `double`, Service kiểm tra hữu hạn và hợp lệ trước khi đổi sang mili giây với `Math.round(seconds * 1000.0)`. |
| Lượt luyện | Đọc `answers` theo `listening_segments.position`. `LEFT JOIN` từ segment vào `attempt_answers` theo attempt giữ `null` cho đoạn chưa nộp, còn `answer_text = ''` là câu rỗng đã nộp. Lưu số từ đúng/tổng từ và kết quả đúng hoàn toàn ở từng dòng đáp án. |
| Thời điểm UTC | `created_at`, `started_at` dùng `TIMESTAMPTZ`. Từ Java `LocalDateTime` quy ước UTC, bind `value.atOffset(ZoneOffset.UTC)`. Khi đọc, dùng `getObject(column, OffsetDateTime.class).withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()`. |
| Ngày học và ngày ôn | Dùng `DATE` và `LocalDate`. Service tính ngày với `ZoneId.of("Asia/Ho_Chi_Minh")` và bind `LocalDate`. |

## Phần Service cần bảo đảm

- Chuẩn hóa email và kiểm tra đầu vào trước khi ghi. Tạo user với role `USER` và tạo pet/streak ban đầu trong cùng transaction đăng ký. DB giới hạn tối đa một pet/streak và tối đa hai khiên. `RULE-01` quy định chi tiết việc thưởng, tiến hóa và ôn từ.
- Kiểm tra URL/video, SRT UTF-8 tối đa 2 MiB và 2.000 đoạn, nội dung, timestamp hữu hạn, khoảng nằm trong thời lượng, vị trí liền mạch từ `0` và có ít nhất một đoạn. Ghi lesson và các đoạn trong cùng transaction. Kiểm tra quyền truy cập file gốc và chỉ hiển thị transcript theo hợp đồng.
- Kiểm tra quyền chủ bài/admin. Khi đã có attempt, chỉ cho đổi tiêu đề, chủ đề và trình độ. Phối hợp thao tác sửa/xóa với tạo attempt bằng transaction và khóa cùng hàng lesson để tránh thay đổi nội dung trong lúc bắt đầu luyện. FK chặn xóa lesson đã có attempt và `ON DELETE CASCADE` dọn segment của bài chưa có attempt.
- Lấy chủ sở hữu từ session. Khi nộp đáp án, kiểm tra quyền với attempt, upsert theo `(attempt_id, segment_id)` và tính lại điểm/tiến độ trong cùng transaction. Khóa hàng attempt khi cập nhật kết quả để các request lặp hoặc hai tab giữ thống kê nhất quán. Service xác nhận đoạn hiện tại và điều kiện hoàn thành theo CORE-01.

## Kiểm tra JDBC trên Tomcat local

[README gốc](../README.md#7-cấu-hình-postgresql-cho-tomcat) mô tả cách cấu hình. `JdbcSmokeServlet` trong `src/test/java` được Maven biên dịch nhưng không có trong WAR thường. Để chạy lại bài kiểm tra, build bằng `mvn verify`, tạo một bản triển khai thử từ WAR rồi sao chép `target/test-classes/vn/edu/hcmute/englishweb/config/JdbcSmokeServlet.class` vào `WEB-INF/classes/vn/edu/hcmute/englishweb/config/` của **bản triển khai thử**. Chạy Tomcat với fixture và mở `/english-web/jdbc-smoke`.

- Với cấu hình đúng, endpoint thử đọc ba vị trí, xác nhận timestamp UTC và chạy transaction gồm đổi title rồi cố ý tạo trùng position. Một kết nối mới xác nhận title và các vị trí vẫn đúng sau rollback.
- Sau khi khởi động lại Tomcat thử với mật khẩu sai hoặc thiếu `DB_PASSWORD`, endpoint thử phải trả HTTP 500 với thông báo chung. Server log có SQLSTATE hoặc tên biến bị thiếu. Kiểm tra response không chứa giá trị cấu hình hay stack trace.

## Kết quả nghiệm thu

| Kiểm tra | Kết quả |
|---|---|
| PostgreSQL 17.11 sạch | Tạo đủ 8 bảng và nạp hai user, một bài, ba đoạn. |
| Ràng buộc DB-01 | `verify_schema.sql` chấp nhận hai bài dùng cùng video và hai lượt của cùng user trên cùng bài. Các ca email, vị trí, đáp án, pet và streak trùng, sai lesson, sai timestamp, sai điểm, xóa bài đã có lượt và khiên ngoài `0..2` bị chặn đúng constraint. |
| Java 17, `mvn -B -o verify` | Build thành công `english-web.war`. WAR thường chứa pgJDBC và trang lỗi, smoke servlet chỉ nằm trong bản triển khai thử. |
| Tomcat 10.1.61 và PostgreSQL thật | Đọc fixture ở vị trí `0, 1, 2`, nhận timestamp UTC. Lỗi trùng vị trí ở bước hai làm rollback bước đổi tiêu đề. |
| Lỗi kết nối qua Tomcat | Sai mật khẩu ghi SQLSTATE `28P01`. Thiếu `DB_PASSWORD` ghi tên biến. Hai ca trả HTTP 500 với JSP chung và không lộ thông tin cấu hình hoặc stack trace trên response. |
