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

## Phần còn cần nghiệm thu ở story khác

- AUTH-03: filter bảo vệ trang cần login/quản trị và CSRF chung chưa có trong repo. Không thể đánh dấu đạt việc chặn truy cập trang bảo vệ sau logout khi các route/filter đó chưa được triển khai.
- Review PR của thành viên khác vẫn cần thực hiện. Kiểm tra giao diện desktop/mobile đã được thực hiện như mục trên; kiểm tra thiết bị vật lý và đa trình duyệt chưa thực hiện.
