# AUTH-01-FE — Giao diện đăng ký tài khoản

Người phụ trách: Thành Huy.

Branch: feat/auth-01-register-fe

## 1. Phạm vi thực hiện

- Xây dựng giao diện đăng ký tài khoản bằng JSP.
- Tái sử dụng layout, CSS và JSP Tag của UI-01.
- Tích hợp form đăng ký với RegisterServlet.
- Hiển thị lỗi chung và lỗi tương ứng từng trường.
- Giữ lại họ tên và email khi đăng ký thất bại.
- Không hiển thị lại mật khẩu sau lỗi.
- Gửi CSRF token cùng dữ liệu đăng ký.
- Chuyển hướng đến trang đăng nhập sau khi thành công.

## 2. File thực hiện

- src/main/webapp/WEB-INF/views/auth/register.jsp
- docs/auth-01-frontend.md

Không thay đổi CSS chung, cấu trúc database hoặc logic Backend.

## 3. Kỹ thuật sử dụng

- JSP: xây dựng giao diện đăng ký.
- EL: lấy dữ liệu từ request và session.
- JSTL: tạo URL, kiểm tra điều kiện và xử lý dữ liệu hiển thị.
- JSP Tag: tái sử dụng layout, form-field, alert và button.
- HTML Form: gửi dữ liệu bằng phương thức POST.
- HTML Validation: kiểm tra required và định dạng email.

## 4. Luồng hoạt động

1. Người dùng truy cập GET /register.
2. RegisterServlet chuyển tiếp đến register.jsp.
3. Người dùng nhập thông tin và gửi POST /register.
4. Backend kiểm tra dữ liệu đăng ký.
5. Nếu có lỗi, Servlet chuyển tiếp về JSP và hiển thị lỗi.
6. Nếu thành công, Servlet chuyển hướng đến /login?registered=1.

## 5. Kết quả kiểm thử

Ngày kiểm thử: 24/12/2026.

Môi trường: Chrome, Smart Tomcat 10.1, PostgreSQL.

| Mã | Nội dung kiểm thử | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| FE-01 | Mật khẩu quá ngắn | Hiển thị lỗi độ dài mật khẩu | PASS |
| FE-02 | Xác nhận mật khẩu không khớp | Hiển thị thông báo không khớp | PASS |
| FE-03 | Email đã tồn tại | Hiển thị lỗi email đã được sử dụng | PASS |
| FE-04 | Bỏ trống trường bắt buộc | Trình duyệt ngăn gửi form | PASS |
| FE-05 | Email sai định dạng | Trình duyệt cảnh báo email không hợp lệ | PASS |
| FE-06 | Đăng ký thành công | Database lưu tài khoản USER và 0 coins | PASS |
| FE-07 | Đăng ký trên màn hình nhỏ | Đăng ký thành công ở kích thước 324 x 594 px | PASS |
| FE-08 | Giữ dữ liệu khi có lỗi | Họ tên và email được giữ lại | PASS |
| FE-09 | Không hiển thị lại mật khẩu | Hai trường mật khẩu được làm trống | PASS |
| FE-10 | Chuyển hướng sau đăng ký | HTTP 302, Location đúng yêu cầu | PASS |

## 6. Bằng chứng chuyển hướng

HTTP Status: 302

Location: /english-web/login?registered=1

Kiểm tra bằng PowerShell HttpClient với chế độ tự động
chuyển hướng được tắt.

## 7. Phạm vi và giới hạn kiểm thử

- Kiểm thử thủ công bằng Chrome, PowerShell và pgAdmin.
- Đã kiểm tra bố cục trên máy tính và mô phỏng điện thoại.
- Chưa kiểm tra toàn bộ kích thước màn hình và trình duyệt khác.
- Chưa đánh giá đầy đủ bố cục form trên màn hình nhỏ.
- Trang đăng nhập thuộc AUTH-02 chưa được triển khai.
- Chức năng chuyển hướng đã được xác nhận bằng HTTP 302.
- Validation phía server được thực hiện bởi AUTH-01-BE.
- Tag nhập liệu chung chưa hỗ trợ autocomplete và maxlength.
- Giới hạn độ dài dữ liệu vẫn được kiểm tra phía server.
- AUTH-01-FE phụ thuộc AUTH-01-BE đang chờ review.
