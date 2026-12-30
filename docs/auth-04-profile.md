# AUTH-04 — Hồ sơ người dùng

## Phạm vi bàn giao

GET `/profile` hiển thị tài khoản hiện tại từ PostgreSQL. POST `/profile` chỉ cập nhật họ tên. Giao diện JSP nằm trong `WEB-INF/views/profile/index.jsp`; servlet điều phối, service kiểm tra và ghi dữ liệu qua transaction JPA. Không cần thêm bảng hay cột.

Trang chủ và tên tài khoản ở header dẫn đến `/profile`. Trang `/ui-preview?screen=profile` vẫn là mẫu UI-01, không dùng để nghiệm thu lưu hồ sơ.

## Áp dụng bài học

Các slide do thành viên cung cấp thuộc Murach's Java Servlets/JSP, ấn bản 3. Nội dung được dùng theo các chương liên quan:

| Chương | Áp dụng trong AUTH-04 |
|---|---|
| 4: HTML form | Form POST có họ tên, nút submit, label và giới hạn nhập liệu. |
| 5: Servlet | `doGet`, `doPost`, `getParameter`, request attributes, forward đến JSP và redirect sau khi lưu. |
| 6 và 8: JSP, JavaBean, EL | `ProfileView` có getter để JSP đọc `${profile.fullName}`; không đưa truy vấn database vào JSP. |
| 7: Session | Đọc `currentUserId`; cập nhật `currentUserName` sau commit; thông báo thành công dùng một lần qua session. |
| 9: JSTL | `c:if`, `c:choose`, `c:out`, `c:url` và escape giá trị trong thuộc tính HTML. |
| 13: JPA | Đọc entity, thay đổi entity managed trong transaction, commit/rollback qua `Transactions`. |
| 20: Filter | Dùng lại `AuthFilter`, `CsrfFilter` của nhóm. |

Slide sử dụng `javax.*` của phiên bản cũ. Project hiện dùng `jakarta.*` và JSTL `jakarta.tags.core` để phù hợp Tomcat 10.1; giữ nguyên stack chung, không thêm framework frontend.

## Hợp đồng FE và BE

POST nhận `fullName` và `csrfToken`. Chỉ `fullName` là dữ liệu được chỉnh sửa. ID luôn lấy từ `session.currentUserId`; mọi tham số giả mạo `id`, `userId`, `email`, `role`, `coins`, `passwordHash` bị bỏ qua vì không được đọc từ request.

`ProfileView` chỉ có `fullName`, `email`, `role`, `coins`. Entity `User` và trường passwordHash không đưa sang JSP/JSON. Email, vai trò và xu hiển thị bằng văn bản ngoài form.

Tên được bỏ khoảng trắng đầu/cuối, phải có 1–120 Unicode code point và không chứa ký tự điều khiển. Tên tiếng Việt và dấu nháy được chấp nhận. Backend kiểm tra lại dù trình duyệt có `required` và `maxlength`. HTML `maxlength` đếm UTF-16 nên có thể giới hạn chặt hơn với ký tự ngoài BMP; không ảnh hưởng tên tiếng Việt thông thường.

POST hợp lệ cập nhật đúng entity theo ID session, khóa bản ghi trong lúc ghi, commit rồi redirect GET `/profile`. GET đọc dữ liệu mới từ DB; reload không gửi lại POST. Lỗi nhập liệu trả 400, giữ dữ liệu vừa nhập và hiển thị lỗi cạnh ô tên. Lỗi ghi trả 500 với thông báo chung, không hiển thị chi tiết exception. Không tìm thấy tài khoản trả 404. Filter có sẵn xử lý người chưa đăng nhập và CSRF thiếu/sai; response hồ sơ đặt `Cache-Control: no-store`.

## Kiểm tra trên IntelliJ

1. Chạy Maven `verify`, Stop rồi Run lại Smart Tomcat để nạp class mới.
2. Mở `/english-web/register`, đăng ký tài khoản mới, rồi đăng nhập. User demo seed không có mật khẩu đăng nhập hợp lệ.
3. Bấm tên tài khoản ở header, hoặc mở `/english-web/profile`.
4. Đổi tên tiếng Việt và lưu: thấy thông báo thành công, tên trên header đổi theo. Reload không hiện lại thông báo.
5. Stop/Run Tomcat, đăng nhập lại: tên mới vẫn còn.
6. Thử tên rỗng hoặc toàn khoảng trắng. Tắt validation của trình duyệt để gửi tên quá 120 ký tự: server trả 400, DB giữ nguyên tên cũ.
7. Gửi thêm `userId` của tài khoản B, `role=ADMIN`, `coins=999999` trong POST của A: chỉ tên của A thay đổi; B và các trường còn lại giữ nguyên.
8. Gửi POST thiếu/sai `csrfToken`: nhận 403, không đổi hồ sơ.
9. Lưu tên có dấu `<`/`>` và dấu nháy: hiển thị như văn bản, không thực thi HTML/JavaScript. View Source không có passwordHash hay hash lưu trong DB.
10. Đăng xuất rồi mở `/profile`: chuyển về đăng nhập. Xem trang ở màn hình hẹp và dùng Tab để thao tác form.

## Kiểm thử tự động

`UserServiceTest` kiểm tra tên tiếng Việt, khoảng trắng, ký tự điều khiển và giới hạn Unicode. `UserServiceDatabaseTest` chỉ chạy khi đặt `PROFILE_DB_TESTS=true` cùng các biến DB local; nên dùng `DB_SCHEMA_ACTION=validate`. Test tạo hai user riêng, kiểm tra tên được commit và còn sau khi đóng/mở lại EntityManagerFactory, giữ nguyên tài khoản khác và các trường nhạy cảm, rồi xóa đúng các fixture đã tạo.

`ProfileViewTest` kiểm tra avatar không cắt đôi Unicode surrogate pair. `ProfileServletDatabaseTest` dùng cùng cờ DB để kiểm tra GET đồng bộ lại tên trên header từ DB và tình huống session bị hủy sau khi transaction đã commit: chuyển về login, không báo lưu thất bại sai. Hai trường hợp này đã được tái hiện trước khi sửa. Bản sửa chụp user ID từ session trước khi gọi DB và tách lỗi database khỏi lỗi cập nhật session sau commit. Các phiên khác cập nhật tên header khi mở lại trang hồ sơ; không có cơ chế đẩy tên trực tiếp sang mọi tab/trang.

```powershell
mvn verify
# Khi đã cấu hình DB_* trong chính Terminal này:
$env:PROFILE_DB_TESTS='true'
mvn '-Dtest=UserServiceDatabaseTest,ProfileServletDatabaseTest' test
```

Environment variables trong cấu hình Smart Tomcat không tự áp dụng vào Terminal Maven. Không ghi mật khẩu vào tài liệu, source code hoặc commit Git.

## Kết quả kiểm chứng local

Đã build WAR bằng Java 17 (`mvn verify`) với `PROFILE_DB_TESTS=true`: 10 test qua, không lỗi hay bỏ qua. Khi không bật cờ này, hai test cần PostgreSQL sẽ được bỏ qua. Kiểm tra HTTP trên Tomcat 10.1 ở cổng thử riêng: JSP render, chuyển đăng nhập khi chưa có session, CSRF, validation, escape HTML, bỏ qua các tham số giả mạo, thông báo một lần và tên trên header đều qua. Đã dừng/khởi động lại hẳn tiến trình Tomcat, đăng nhập lại và xác nhận tên còn trong DB. Hai tài khoản HTTP thử nghiệm và pet/streak của chúng đã được xóa. Kiểm tra thêm 18 route GET (home, login, register và 15 màn preview) đều trả 200, không lỗi render từ tag/layout dùng chung. Chưa kiểm tra trực quan bằng trình duyệt ở màn hình mobile; các trang preview chỉ được kiểm tra render, không đại diện cho nghiệp vụ tương lai của từng module.
