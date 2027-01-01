# Database — JPA/Hibernate và PostgreSQL

Hướng dẫn cho thành viên pull project và chạy local bằng IntelliJ miễn phí, plugin Smart Tomcat và pgAdmin. Bảng được Hibernate tạo từ các Entity trong `business`; dữ liệu mẫu được ghi bằng JPA trong một transaction.

## 1. Chuẩn bị một lần trên mỗi máy

Cài Java 17, PostgreSQL, pgAdmin, Apache Tomcat 10.1 và IntelliJ có plugin **Smart Tomcat**. Mở project theo `pom.xml`, chọn Project SDK 17 và Reload Maven Project để tải dependency.

Trong IntelliJ: **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner**, chọn JRE 17 (hoặc Project JDK 17).

### Tạo tài khoản và database bằng pgAdmin

1. Mở pgAdmin, kết nối PostgreSQL local bằng tài khoản quản trị `postgres`.
2. Nếu chưa có user ứng dụng: nhấp phải **Login/Group Roles → Create → Login/Group Role**. General: Name `english_web`. Definition: đặt mật khẩu riêng của máy. Privileges: bật **Can login?**, Save. User ứng dụng không cần quyền superuser.
3. Nhấp phải **Databases → Create → Database**. Database: `english_web_jpa`. Owner: `english_web`. Save.
4. Mở `english_web_jpa → Schemas → public → Tables`: database mới chưa có bảng. Không tạo bảng hoặc cột thủ công.

Nếu máy đã có database JPA đang dùng, giữ nguyên database đó. Để thử bộ dữ liệu mẫu từ đầu, tạo database mới với tên khác và đổi `DB_URL` tương ứng. Schema JDBC cũ không được tự chuyển sang schema JPA.

## 2. Cấu hình Smart Tomcat

Mở **Run → Edit Configurations → + → Smart Tomcat**. Nếu đã có cấu hình, sửa cấu hình đó.

| Trường | Giá trị |
|---|---|
| Name | `English Web Local` |
| Tomcat server | Chọn thư mục Tomcat 10.1 chứa `bin`, `conf`, `lib` |
| Deployment directory | Thư mục `src/main/webapp` của project |
| Use classpath of module | Module Maven `english-web` của project |
| Context path | `/english-web` |
| Server port | `8080`, hoặc cổng local còn trống |
| JRE | Java 17 |

Smart Tomcat tự quản lý Catalina Base và nạp class/dependency của module. Không cần đặt `CATALINA_HOME` hoặc `CATALINA_BASE` trong Environment variables của cấu hình Run. Không chép WAR hay file kiểm thử vào `webapps` của bản Tomcat độc lập khi đang chạy bằng Smart Tomcat.

### Environment variables

Bấm nút chỉnh **Environment variables**, thêm năm biến DB bắt buộc và biến `LESSON_UPLOAD_DIR` tùy chọn cho LESS-02:

| Tên | Giá trị trên máy phát triển |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/english_web_jpa` |
| `DB_USER` | `english_web` |
| `DB_PASSWORD` | Mật khẩu của role `english_web` trên máy đó |
| `DB_SCHEMA_ACTION` | `init` |
| `DB_SEED_DEMO` | `true` |
| `LESSON_UPLOAD_DIR` | Tùy chọn; ví dụ `C:\Users\<user>\.listenlab\uploads`; để trống dùng `${user.home}/.listenlab/uploads` |

Thư mục `LESSON_UPLOAD_DIR` phải nằm ngoài `src/main/webapp` và thư mục public của Tomcat. Không thêm dấu nháy vào giá trị. Nếu PostgreSQL dùng cổng hoặc tên database khác, sửa URL. Mật khẩu đăng nhập pgAdmin và mật khẩu role PostgreSQL có thể khác nhau. `DB_PASSWORD` phải trùng mật khẩu hiện tại của role `english_web`; nếu vừa đổi mật khẩu trong PostgreSQL, cập nhật biến này trong đúng Run Configuration rồi Stop/Run Tomcat.

`.env.example` chỉ là mẫu; Tomcat không tự đọc file này. Không ghi mật khẩu vào `persistence.xml`, README hoặc cấu hình Run được chia sẻ lên Git. `.idea/`, `.smarttomcat/`, `target/` và các file `.env` local được bỏ qua bởi Git.

### Build trước khi Run

Trong **View → Tool Windows → Maven → Lifecycle**, chạy **clean**, chờ xong rồi chạy **verify**. Cần thấy `BUILD SUCCESS`.

Trong cấu hình Smart Tomcat, phần **Before launch**, thêm **Run Maven Goal** với working directory là thư mục project và command line `process-classes`. Bước này biên dịch Java và đưa `persistence.xml` cùng `database/jpa-constraints.sql` vào `target/classes` trước mỗi lần Run. Nếu phiên bản plugin không có mục này, chạy `process-classes` trong Maven Lifecycle trước mỗi lần Run sau khi sửa code hoặc pull.

Bấm **Apply → OK → Run**. Mở [Home](http://localhost:8080/english-web/home), đổi cổng nếu đã cấu hình cổng khác.


## 2.1. Nâng cấp database đang có từ PRA-05 lên PRA-06

PRA-06 bổ sung ba cột vào `listening_attempts`: `completed_at`, `study_active` và `study_last_heartbeat_at`. Database mới tạo từ schema JPA đã có sẵn các cột này. Với database PRA-05 đang có dữ liệu, cần chạy migration **một lần** trước khi Run Tomcat:

1. Mở pgAdmin → chọn database `english_web_jpa` → Tools → Query Tool.
2. Mở file `database/migrations/V20270102__pra06_attempt_results_and_study_time.sql`, chạy toàn bộ nội dung.
3. Kiểm tra bảng `listening_attempts` có ba cột mới; mọi attempt và `study_seconds` cũ được giữ nguyên.
4. Giữ `DB_SCHEMA_ACTION=init` hoặc chuyển sang `validate`; Hibernate sẽ validate schema đã nâng cấp, không tự thêm cột vào schema không trống.

Không chạy migration này trên schema khác tên nếu `DB_URL` đang trỏ sang database khác. Script dùng `ADD COLUMN IF NOT EXISTS`, có thể chạy lại an toàn nếu thao tác bị gián đoạn.

## 3. Hệ thống tự tạo bảng và nạp dữ liệu như thế nào?

Với `DB_SCHEMA_ACTION=init` và `DB_SEED_DEMO=true`, nhóm giữ nguyên hai biến này cho các lần chạy local sau:

1. Ứng dụng kết nối database đã tạo, dùng schema `public`.
2. Nếu schema chưa có đối tượng bảng/view, Hibernate tạo bảng từ annotation JPA rồi chạy các ràng buộc bổ sung trong [jpa-constraints.sql](jpa-constraints.sql).
3. Nếu schema đã có bảng/view, Hibernate chỉ **validate** mapping. Không xóa, tạo lại hay tự sửa schema đang dùng.
4. Sau khi schema hợp lệ, ứng dụng kiểm tra các bảng nghiệp vụ qua JPQL. Khi tất cả còn trống, nó nạp bộ dữ liệu mẫu vào đủ 9 bảng trong một transaction.
5. Nếu đã có dữ liệu nghiệp vụ, bỏ qua toàn bộ bước seed. Restart không thêm bản sao, không đặt lại tiến độ và không ghi đè chỉnh sửa của thành viên.

Log lần đầu trên database trống:

```text
JPA schema action: create
Development demo data inserted into all 9 tables
```

Log lần sau:

```text
JPA schema action: validate
Development demo data skipped: existing business data preserved
```

Schema đang tạo dở, schema cũ hoặc không khớp mapping sẽ khiến ứng dụng dừng khởi tạo. `init` không phải công cụ migration. Với dữ liệu cần giữ, thực hiện migration có review; với database thử có thể tạo database mới bằng pgAdmin. Chỉ chạy một tiến trình khởi tạo cho mỗi database local tại một thời điểm.

| Cấu hình | Hành vi |
|---|---|
| `DB_SCHEMA_ACTION=init` | Tạo khi schema trống; validate khi đã có schema. Khuyên dùng local. |
| `DB_SCHEMA_ACTION=validate` | Chỉ kiểm tra schema đã có. Đây là mặc định nếu không đặt biến. |
| `DB_SCHEMA_ACTION=create` | Chỉ tạo trên schema trống; từ chối schema đã có đối tượng. Dùng cho ca kiểm thử riêng. |
| `DB_SEED_DEMO=true` | Nạp bộ mẫu khi tất cả bảng nghiệp vụ còn trống. |
| `DB_SEED_DEMO=false` | Không nạp mẫu. Đây là mặc định nếu không đặt biến. |

Khi triển khai database thật, cấu hình `validate` và `false`; chuẩn bị schema bằng quy trình triển khai/migration đã kiểm tra.

## 4. Bộ dữ liệu mẫu chung

Đây là dữ liệu phát triển phần lưu trữ của Epic 1. Hai user mẫu mang role USER, email `demo.author@example.test` và `demo.learner@example.test`; `password_hash=DEMO_LOGIN_DISABLED` không phải mật khẩu đăng nhập. Chức năng AUTH sẽ cung cấp quy trình tạo tài khoản sử dụng được.

Bài `Demo - At the café` có 3 đoạn và 9 từ. URL video là placeholder, `demo-cafe.srt` là tên minh họa, chưa có video/SRT thực để thử phát media. Transcript đã được lưu trong database để thử truy vấn và quan hệ.

| Bảng | Số dòng sau seed trên database mới | Nội dung |
|---|---:|---|
| `users` | 2 | Tác giả và người học mẫu |
| `lessons` | 1 | Bài A1 về giao tiếp tại quán cà phê |
| `listening_segments` | 3 | Các đoạn có position 0, 1, 2 |
| `listening_attempts` | 3 | Người học có 2 lượt, tác giả có 1 lượt |
| `attempt_answers` | 1 | Trạng thái đoạn đầu đã mở 2 từ |
| `attempt_answer_words` | 2 | `Good` từ CORRECT; `morning.` từ HINT |
| `vocabulary_cards` | 1 | Thẻ từ `morning` của người học |
| `pets` | 1 | Pet `Bee` của người học |
| `study_streaks` | 1 | Chuỗi học của người học, 2 khiên |

Các ID của user, bài và lượt có tiến độ mẫu cố định để tiện đối chiếu; các ID khác là UUID tạo riêng trên từng database. Các máy có cùng nội dung mẫu ban đầu, không tự đồng bộ thay đổi dữ liệu qua Git.

Nếu database hiện tại đã chứa fixture nghiệm thu `author@example.test` / `learner@example.test`, seed sẽ bỏ qua để giữ nguyên dữ liệu đó. Muốn xem đúng bộ mẫu mới, tạo một database local mới rồi sửa URL; không cần xóa database cũ.

## 5. Kiểm tra bằng pgAdmin

Nhấp phải database → **Query Tool**, chạy SELECT sau bằng nút Execute. Các truy vấn này chỉ đọc dữ liệu:

```sql
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'lessons', COUNT(*) FROM lessons
UNION ALL SELECT 'listening_segments', COUNT(*) FROM listening_segments
UNION ALL SELECT 'listening_attempts', COUNT(*) FROM listening_attempts
UNION ALL SELECT 'attempt_answers', COUNT(*) FROM attempt_answers
UNION ALL SELECT 'attempt_answer_words', COUNT(*) FROM attempt_answer_words
UNION ALL SELECT 'vocabulary_cards', COUNT(*) FROM vocabulary_cards
UNION ALL SELECT 'pets', COUNT(*) FROM pets
UNION ALL SELECT 'study_streaks', COUNT(*) FROM study_streaks;
```

Đối chiếu số dòng với bảng trên. Stop rồi Run Smart Tomcat, chạy lại SELECT; số dòng giữ nguyên nếu bạn chưa thao tác thêm dữ liệu.

Trong cây `Schemas → public → Tables`, Refresh để xem 9 bảng. Dùng công cụ ERD của pgAdmin để xem sơ đồ sinh từ các PK/FK thực tế.

## 6. Mapping và quy ước dùng chung

Đối chiếu với [domain-contract.md](../docs/domain-contract.md).

| Phần | Quy ước |
|---|---|
| UUID | Entity dùng UUID, PostgreSQL dùng `uuid`; getter/setter công khai dùng String theo hợp đồng. |
| Thời điểm | Field Instant lưu thành TIMESTAMPTZ; API LocalDateTime chuyển theo UTC. |
| Ngày học | LocalDate; Service tính ngày nghiệp vụ theo `Asia/Ho_Chi_Minh`. |
| Bài và đoạn | `Lesson.createdBy`; `ListeningSegment.lesson`; thêm đoạn bằng `lesson.addSegment(...)`. |
| Lượt luyện | Thuộc User và Lesson; cho phép nhiều lượt cùng user và lesson. |
| Trả lời | `AttemptAnswer` và collection từng từ giữ cursor, CORRECT/HINT; hai FK ghép bảo đảm cùng lesson. |
| Ràng buộc | Email unique không phân biệt hoa/thường; position unique trong bài; tối đa một pet/streak/user; khiên 0..2. |
| Xóa | Không xóa bài đã có lượt luyện; bài chưa có lượt luyện có thể xóa kèm đoạn. |

`PersistenceListener` khởi tạo DBUtil, nạp dữ liệu phát triển nếu bật và đóng DBUtil khi ứng dụng dừng. DBUtil giữ một EntityManagerFactory và pool kết nối cho ứng dụng. Phần đọc metadata schema khi bootstrap dùng JDBC của DataSource; CRUD nghiệp vụ và seed đều dùng JPA.

Service tạo transaction và truyền cùng EntityManager cho các DAO:

```java
Transactions transactions = new Transactions(database);
Optional<User> user = transactions.run(manager ->
        userDB.findByEmail(manager, email));
```

DAO nhận EntityManager qua tham số; không tự commit/rollback. Transactions commit khi thành công, rollback khi có lỗi và luôn đóng EntityManager. Hoàn thành việc đọc quan hệ lazy hoặc dựng DTO trước khi rời transaction. Không giữ EntityManager trong field Servlet.

Service chức năng tiếp tục chịu trách nhiệm kiểm tra quyền theo session, SRT/duration/thứ tự đoạn, khóa lượt luyện khi nộp từ, tránh cộng điểm hai lần và cập nhật các bộ đếm nhất quán.

Quy ước ghi đáp án cho phần luyện nghe nằm ở [README chính, mục 8](../README.md#8-lưu-đáp-án-luyện-nghe-qua-attemptanswer--quy-ước-cho-pra). Không còn field `answers` hay `setAnswers(...)`; ghi qua `AttemptAnswer` trong transaction và dùng `getAnswers()` để đọc projection.

## 7. Nghiệm thu DB-01 / DB-02 bằng Smart Tomcat

Bộ demo khởi động không thay thế kiểm thử. Khi cần chạy lại nghiệm thu:

1. Tạo database riêng `english_web_acceptance` bằng pgAdmin, owner là user ứng dụng.
2. Stop Smart Tomcat. Trong cấu hình Run, đổi URL sang database thử, đặt `DB_SCHEMA_ACTION=init`, `DB_SEED_DEMO=false`.
3. Trong Maven Lifecycle chạy **clean**, rồi **verify**.
4. Qua File Explorer, sao chép `target/test-classes/vn/edu/hcmute/englishweb/data/JpaAcceptanceServlet.class` vào `target/classes/vn/edu/hcmute/englishweb/data/`.
5. Tạo tạm `src/main/webapp/jpa-test.html` với nội dung bên dưới. Run Smart Tomcat; trong lúc thử không chạy Maven clean.

```html
<!DOCTYPE html>
<html lang="vi">
<head><meta charset="UTF-8"><title>Kiểm thử JPA local</title></head>
<body>
  <form method="post" action="jpa-acceptance">
    <button type="submit">Chạy CRUD và rollback một lần</button>
  </form>
</body>
</html>
```

6. Mở `http://localhost:8080/english-web/jpa-test.html` qua HTTP, bấm nút đúng một lần. Không mở file bằng đường dẫn `file:///`. Cần thấy:

```text
JPA CRUD, UUID, relationships, constraints, rollback and resume verified.
```

7. Stop/Run Smart Tomcat rồi mở trực tiếp `http://localhost:8080/english-web/jpa-acceptance`. Cần thấy:

```text
JPA fixture, UTC time and resume verified.
```

POST tạo fixture riêng và kiểm CRUD, UUID, PK/FK/UNIQUE, số khiên, rollback khi bước sau lỗi và đóng EntityManager. GET đọc lại trạng thái từng từ, thời gian UTC và lượt luyện sau restart. Không gửi POST lại vào database đã có fixture; dùng database thử mới cho lượt nghiệm thu mới. Log có lỗi ràng buộc dự kiến trong các ca thử âm; chỉ công nhận thành công khi có dòng verified.

### Thử lỗi kết nối

Stop → Edit Configurations → Environment variables → tạm thay `DB_PASSWORD` bằng một giá trị sai, giữ lại mật khẩu đúng để khôi phục → Apply → Run. Log server cần có `JPA database initialization failed` và lỗi xác thực PostgreSQL. Context ứng dụng không khởi tạo, Home thường trả 404. Response không được lộ stack trace hoặc mật khẩu; log không được chứa giá trị mật khẩu.

Stop, khôi phục mật khẩu đúng, Run và kiểm Home cùng GET nghiệm thu lại. Không thay mật khẩu thật của role trong PostgreSQL để thực hiện ca thử này.

### Dọn sau nghiệm thu

Stop Smart Tomcat. Xóa file tạm `src/main/webapp/jpa-test.html`. Giữ mã kiểm thử trong `src/test`. Chạy Maven **clean** rồi **verify** để gỡ class thử khỏi `target/classes` và WAR. Class trong `target/test-classes` vẫn có thể tồn tại, đúng thiết kế.

Khôi phục URL database phát triển, `DB_SCHEMA_ACTION=init`, `DB_SEED_DEMO=true`, Run lại. Home phải mở được; `/jpa-test.html` và `/jpa-acceptance` phải 404. Nếu từng chép hai file thử vào Tomcat độc lập, gỡ chúng khỏi bản triển khai độc lập khi server đó đã dừng.

## 8. Xử lý lỗi thường gặp

| Hiện tượng | Cách kiểm tra |
|---|---|
| Home mở nhưng trang kiểm thử 404 | Smart Tomcat dùng `src/main/webapp` và classpath module; kiểm tra file tại đó. Thư mục `webapps` của Tomcat độc lập là bản triển khai khác. |
| Missing database environment variable | Thêm biến vào đúng cấu hình Run rồi Stop/Run. `.env.example` không tự được nạp. |
| Missing JPA schema constraints resource | Reload Maven rồi chạy `process-classes`; kiểm tra `target/classes/database/jpa-constraints.sql`. |
| Password authentication failed | Kiểm tra mật khẩu role PostgreSQL trong cấu hình Run. |
| Permission denied for schema public | Kiểm tra owner của database là role đang dùng trong DB_USER và quyền CREATE/USAGE trên public. |
| Schema validation failed | Có schema cũ/thiếu bảng/cột. Dùng database mới cho local hoặc migration đã kiểm tra khi cần giữ dữ liệu. |
| Demo data skipped | Database đã có dữ liệu; đây là hành vi giữ dữ liệu, không phải lỗi. |
| Address already in use | Dừng tiến trình Tomcat đang chiếm cổng hoặc chọn cổng khác và sửa URL trình duyệt. |

## 9. Kết quả kiểm tra bản khởi tạo local

Đã kiểm tra trên Java 17, Tomcat 10.1.61 và PostgreSQL 17.11 trong môi trường tạm riêng:

| Ca kiểm tra | Kết quả |
|---|---|
| Maven clean/verify và đóng WAR | BUILD SUCCESS; WAR không có servlet/trang nghiệm thu |
| `init` + seed trên database mới | Đủ 9 bảng; số dòng lần lượt 2/1/3/3/1/2/1/1/1 theo bảng dữ liệu mẫu |
| Restart cùng cấu hình | Không nạp trùng; tiêu đề đã chỉnh sửa vẫn được giữ |
| `create` trên schema đã có dữ liệu | Từ chối khởi tạo; dữ liệu cũ giữ nguyên |
| `init` trên schema có bảng khác nhưng thiếu schema ứng dụng | Validate thất bại; không tạo đè/xóa bảng sẵn có |
| Tắt seed; bật lại trên schema có bảng nhưng chưa có dữ liệu | Ban đầu không nạp mẫu; khi bật thì nạp đủ dữ liệu |
| Sai mật khẩu | Context thất bại, lỗi ghi phía server, mật khẩu không xuất hiện trong response/log |
| Bộ nghiệm thu hiện có | CRUD, UUID, quan hệ, ràng buộc, rollback và GET sau restart đều verified |

Maven verify tự nó chưa chạy các ca tích hợp trên Tomcat/PostgreSQL. Dùng quy trình mục 7 khi cần tái nghiệm thu.

## 10. Tài liệu tham khảo

- [Smart Tomcat: cấu hình deployment directory và classpath](https://github.com/zengkid/SmartTomcat/blob/master/README.md).
- [Hibernate 6.6: khởi tạo schema từ mapping](https://docs.hibernate.org/orm/6.6/introduction/html_single/).

Lưu kết quả build, thông báo verified và log ca sai mật khẩu làm bằng chứng nghiệm thu; không đưa mật khẩu hoặc cấu hình local vào ảnh/commit bàn giao.
