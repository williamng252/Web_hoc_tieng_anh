# AUTH-02 — tích hợp sau AUTH-01

## Thay đổi

- Giữ luồng servlet, JSP, session và CSRF của AUTH-02 vì vẫn tương thích hợp đồng.
- Giữ các sửa local trong AuthService sau merge, loại bỏ import trùng.
- Dùng Password4j 1.8.4 và Argon2id của AUTH-01 cho cả hash và verify; verify đọc tham số từ hash. Loại bỏ dependency BCrypt còn dư sau merge.
- Hiển thị thông báo sau redirect `/login?registered=1` của RegisterServlet.
- Session chỉ lưu ID, role, tên hiển thị và CSRF token; đổi ID/token khi login; logout chỉ POST.

## Kết quả chạy thật ngày 26/12/2026

WAR chạy trên Tomcat 10.1.61, Java 17, PostgreSQL 17.11, cổng thử 18080. Dùng cấu hình DB local, `validate`, không seed hoặc đổi schema. Hai tài khoản ngẫu nhiên được tạo qua POST /register thật và đã xóa cùng pet/streak sau kiểm thử.

| Kiểm tra HTTP | Kết quả |
|---|---|
| JSP đăng ký/login render trên Tomcat, có CSRF | PASS |
| Đăng ký → redirect login | PASS |
| Login bằng hash Argon2id do đăng ký tạo | PASS |
| Email hoa/thường và khoảng trắng đầu cuối | PASS |
| Sai password/email không tồn tại cùng thông báo chung, không điền lại password | PASS |
| Thiếu CSRF ở login | 403 |
| Login thành công redirect /home và đổi JSESSIONID | PASS |
| CSRF token đổi sau login | PASS |
| Hai cookie jar độc lập, refresh nhiều lần giữ đúng tên tài khoản | PASS |
| GET logout | 405 |
| Logout thiếu/sai token | 403; giữ nguyên phiên |
| Logout hợp lệ | 302; refresh /home trở lại khách |
| Logout một tài khoản không ảnh hưởng tài khoản còn lại | PASS |

Kiểm thử HTTP dùng hai cookie jar độc lập. Unit test kiểm tra hash, password dài 128 ký tự, hash lỗi/demo bị khóa, session độc lập và xoay ID/token. Chạy lại bằng `mvn clean verify`.

## Kiểm thử trực tiếp trên trình duyệt desktop/mobile

Ngày 26/12/2026, kiểm tra bằng trình duyệt tích hợp Chromium trên WAR/Tomcat/PostgreSQL thật. Desktop 1440×900; mobile giả lập viewport 390×844 và 320×740 (không phải thiết bị điện thoại vật lý).

- Đã quan sát ảnh giao diện login mặc định, lỗi sai thông tin, thông báo đăng ký thành công và đăng xuất thành công. Email giữ lại khi sai; password trống. Submit rỗng được trình duyệt chặn bằng required.
- Đã tạo tài khoản thử qua form đăng ký, đăng nhập từ mobile và desktop, refresh trang chủ giữ đúng tài khoản, đăng xuất bằng nút trên cả desktop/mobile và thấy header khách trở lại.
- Đã kiểm tra menu mobile mở/đóng, header khách và header có tên dài sau login.
- Phát hiện và sửa lỗi header tràn ngang/cắt nút menu tại 320px và link login bị ẩn dưới 460px. Header màn nhỏ chia hai hàng, giữ login/logout hiển thị và rút gọn tên dài. Đã quan sát lại: page scrollWidth 305px ở viewport 320px, không còn tràn ngang.
- Thêm phiên bản URL CSS trong layout để trình duyệt lấy bản sửa thay vì giữ cache CSS cũ.
- Trang đăng ký hiện là form tối thiểu của AUTH-01-BE, link và submit hoạt động; giao diện đăng ký theo thiết kế chung vẫn thuộc AUTH-01-FE.

## Tích hợp AUTH-03 — đã nghiệm thu ngày 30/12/2026

Đã đối chiếu source sau pull (HEAD `1109ba4`): web.xml chạy AuthFilter → AdminFilter → CsrfFilter theo mapping. Các filter dùng cùng SessionAuth/currentUserId/currentUserRole/csrfToken với AUTH-02. LoginServlet và LogoutServlet hiện giao việc kiểm tra CSRF cho filter chung, tương thích với form và header X-CSRF-Token. Không cần sửa code production.

Đã chạy Tomcat 10.1.61, Java 17 và PostgreSQL 17.11 trên cổng riêng 18080, schema `validate`, không seed. Tạo hai user qua RegisterServlet thật và đăng nhập bằng Argon2id. Chạy [script tích hợp](../src/test/scripts/auth02-integration.py) với hai cookie jar độc lập. Tất cả assertion đạt.

| Kiểm tra tích hợp | Kết quả |
|---|---|
| Chưa login truy cập HTML bảo vệ | 302 về /login |
| Chưa login truy cập API/POST bảo vệ | 401 LOGIN_REQUIRED |
| Đăng ký/login qua CsrfFilter, CSRF form/header hợp lệ | Thành công |
| Login thiếu/sai CSRF | 403 |
| Sai mật khẩu | Thông báo chung, không login |
| Login đúng | 302 /home, đổi JSESSIONID và CSRF |
| Có session hợp lệ, GET /profile, /api, /attempts qua probe | 200, đúng ID của mỗi user, Cache-Control no-store |
| USER gọi /api/admin qua probe | 403 FORBIDDEN |
| GET logout khi đang login | 405, không hủy phiên |
| Logout thiếu/sai token | 403; vẫn truy cập probe bằng đúng user |
| POST bảo vệ với X-CSRF-Token hợp lệ | 200 |
| Logout hợp lệ | 302 /login?loggedOut=1 |
| Sau logout, truy cập lại HTML bảo vệ | 302 về /login |
| Sau logout, API và POST bảo vệ | 401 LOGIN_REQUIRED, không trả nội dung probe |
| Gửi lại JSESSIONID cũ, CSRF cũ | Vẫn bị chặn; POST login bằng token cũ trả 403 |
| Refresh /home sau logout | Header khách |
| Logout A, truy cập bằng phiên B | B vẫn 200 với đúng ID |

Các servlet nghiệp vụ /profile và /attempts chưa có trong repo. Để chứng minh filter cho qua trước logout và chặn sau logout (thay vì nhầm 404 là bảo vệ thành công), dùng [Auth02ProbeServlet](../src/test/java/vn/edu/hcmute/englishweb/auth/Auth02ProbeServlet.java) chỉ trong bản deploy test. Probe không tạo phiên hoặc cấp quyền; chỉ trả marker và user ID mà filter đã cho phép. Kết quả này xác nhận chuỗi filter/session, không xác nhận nghiệp vụ của AUTH-04 hoặc các story luyện nghe.

Hai tài khoản thử cùng pet/streak đã được dọn bằng [Auth02Cleanup](../src/test/java/vn/edu/hcmute/englishweb/auth/Auth02Cleanup.java), transaction chỉ xóa đúng email ngẫu nhiên được ghi bởi script. Đã dừng Tomcat thử. Các class test nằm trong src/test, không được đóng gói vào WAR bàn giao.

### Chạy lại kiểm thử tích hợp

1. Chạy `mvn clean verify`. Dùng bản deploy Tomcat riêng trên cổng 18080, cấu hình DB local qua biến môi trường; `DB_SCHEMA_ACTION=validate`, `DB_SEED_DEMO=false`.
2. Copy thư mục exploded `target/english-web` vào webapps/english-web của bản Tomcat thử. Không thêm probe vào src/main hoặc máy production.
3. Trước khi start Tomcat, biên dịch riêng probe vào thư mục WEB-INF/classes của bản deploy thử (thay đường dẫn Tomcat/deploy theo máy):

   ```powershell
   javac -encoding UTF-8 -cp "target/classes;<TOMCAT_HOME>/lib/servlet-api.jar" -d "<TEST_DEPLOY>/WEB-INF/classes" src/test/java/vn/edu/hcmute/englishweb/auth/Auth02ProbeServlet.java
   ```

4. Start Tomcat thử rồi chạy:

   ```powershell
   python src/test/scripts/auth02-integration.py http://localhost:18080/english-web
   ```

5. Dọn tài khoản thử cả khi script thất bại; file target/auth02-integration-users.json ghi đúng email của lần chạy. Shell dọn dữ liệu cần có DB_URL/DB_USER/DB_PASSWORD của cùng DB test, không in hoặc commit các giá trị này:

   ```powershell
   $testEmails = Get-Content target/auth02-integration-users.json | ConvertFrom-Json
   java -cp target/english-web/WEB-INF/lib/postgresql-42.7.10.jar src/test/java/vn/edu/hcmute/englishweb/auth/Auth02Cleanup.java @testEmails
   ```

6. Dừng Tomcat thử. Không chạy lại script trước khi dọn lần trước vì danh sách email sẽ bị ghi đè. `mvn clean verify` không tự chạy bộ HTTP này; nó chạy unit test và build WAR.

AUTH-02 đã hoàn tất phần triển khai/kiểm thử và nghiệm thu tích hợp AUTH-03. Còn chờ review PR của thành viên khác.
