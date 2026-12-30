# UI-01 — Ghi chú sửa theo snapshot master mới nhất

Tài liệu này bổ sung thông tin cho lần cập nhật UI-01; không thay thế README.md, worklog.md hoặc docs/domain-contract.md trên master.

## Nguồn đối chiếu

Snapshot project được cung cấp trong `Web_hoc_tieng_anh-master(2).zip`. Đã rà toàn bộ ba tài liệu Markdown có trong snapshot:

- `README.md`
- `docs/domain-contract.md`
- `worklog.md`

Không có `docs/test-cases.md` trong snapshot này. README và worklog gốc được giữ nguyên, không ghi đè bằng bản cũ.

## Thay đổi lần này

1. Dùng package `vn.edu.hcmute.englishweb.controllers` (số nhiều) theo cấu trúc master. `HomeServlet` nằm trong package này và bổ sung các request attribute phục vụ shared JSP layout. `UiPreviewServlet` mới cũng nằm cùng package.
2. `GET /ui-preview` không có `screen`, hoặc `screen` rỗng/khoảng trắng, sẽ mở màn hình thư viện mặc định (`library`) thay vì gọi `Map.get(null)` và phát sinh HTTP 500.
3. Giá trị `screen` được trim và chuẩn hóa chữ thường. Screen không nằm trong danh sách cho phép trả HTTP 404; tên view được tra từ allowlist, không ghép trực tiếp dữ liệu người dùng vào đường dẫn.
4. Màn luyện nghe đổi từ textarea nhập cả câu sang input một token. Mặt nạ minh họa `*`, `****`, `*******` bám ví dụ trong domain contract; từ chưa mở không được đưa vào HTML/JavaScript.
5. UI hiển thị rõ quy tắc: đúng thì mở từ và tiến vị trí; sai thì giữ vị trí để thử lại; gợi ý WORD/SEGMENT không cộng điểm; SEGMENT chỉ mở phần còn lại của đoạn hiện tại.
6. JS preview chỉ kiểm tra rỗng/nhiều token và báo chưa kết nối API. Không giả lập chấm đúng/sai, không tự tăng điểm, không gửi transcript hoặc answer tới trình duyệt.
7. Nút nghe lại/gợi ý được giữ disabled trong prototype vì PRA-01/PRA-04 chưa có endpoint/player thật.

## File thay đổi / thêm

- Cập nhật `src/main/java/vn/edu/hcmute/englishweb/controllers/HomeServlet.java`
- Thêm `src/main/java/vn/edu/hcmute/englishweb/controllers/UiPreviewServlet.java`
- Thêm shared tags, common JSP, home.jsp, các prototype JSP từ bộ UI trước; không chép README/worklog/pom.xml/web.xml cũ.
- Cập nhật `src/main/webapp/WEB-INF/views/prototype/practice.jsp`
- Cập nhật `src/main/webapp/assets/css/app.css`
- Giữ `src/main/webapp/assets/js/app.js`; thêm `src/main/webapp/assets/js/dictation-player.js`

## Route kiểm tra

- `/english-web/home`
- `/english-web/ui-preview` → mặc định mở thư viện (`library`)
- `/english-web/ui-preview?screen=library`
- `/english-web/ui-preview?screen=practice`
- `/english-web/ui-preview?screen=unknown` → HTTP 404 có chủ đích

## Giới hạn triển khai

Đây vẫn là UI prototype. `/attempts/answer`, `/attempts/hint`, `/attempts/resume` và `/attempts/complete` cần được PRA-01…PRA-05 triển khai ở backend. Chỉ server được giữ transcript chuẩn, xác thực đáp án, khóa attempt, kiểm soát request lặp/HTTP 409 và ghi tiến độ trong transaction. Frontend không được tự tính điểm hoặc tự quyết định cursor.

## Kiểm tra đã làm trong môi trường chỉnh sửa

- Đối chiếu package declaration và đường dẫn file Java.
- Rà các route screen với các JSP prototype tương ứng.
- Rà JSP để không có Java scriptlet hoặc SQL.
- Rà `c:url` cho tài nguyên tĩnh.
- Kiểm tra JavaScript syntax và CSS parse.
- So sánh hash để bảo đảm README.md, worklog.md, pom.xml, web.xml, domain-contract.md và 7 business model giữ nguyên so với snapshot master.

Maven/Tomcat chưa chạy trong môi trường này; cần chạy `mvn clean package` và mở các URL nêu trên bằng Tomcat 10.1 trong IntelliJ trước khi đánh dấu kiểm thử runtime.
