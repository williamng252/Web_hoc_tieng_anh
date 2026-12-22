# Biên bản bàn giao UI-01-FE · ListenLab

## A. Thông tin task

- **Người phụ trách:** Nhựt Quân.
- **Story/task:** UI-01 / UI-01-FE.
- **Epic:** M0 · Nền tảng.
- **Ưu tiên:** P0.
- **Ước lượng trong worklog:** 5 giờ cho cả story.
- **Branch:** `feat/ui-01-layout`.
- **Context path mục tiêu:** `/english-web`.

## B. Hiểu đúng giao diện theo README và worklog

Đồ án là website Listening & Dictation. Luồng chính: một Lesson gồm một video YouTube và một SRT → parser chia timestamp thành các đoạn → người học nghe và nhập lại từng đoạn → server đối chiếu với transcript → lưu tiến độ/lượt luyện → xem kết quả và lịch sử.

Giao diện tổng thể cần có điểm vào cho tài khoản, thư viện/chi tiết bài nghe, đăng bài kèm SRT, bài của tôi, màn hình luyện, kết quả/lịch sử, hồ sơ, sổ từ vựng/ôn từ, động lực học tập và khu vực quản trị. UI-01 cung cấp layout/component dùng chung và mock screen để các story sau review, không thay thế phần nghiệp vụ của họ.

## C. Thay đổi giao diện ở bản cập nhật này

- Chuyển trang chủ từ hero minh họa lớn sang bố cục nội dung thực dụng: mô tả đúng quy trình, cấu trúc một Lesson, trình độ CEFR, thư viện bài nghe và các khu vực cá nhân.
- Bỏ hình minh họa người, waveform và các chi tiết trang trí không phản ánh chức năng thật.
- Rút gọn header, giữ navigation chính; gom liên kết xem trước thành menu theo nhóm để phục vụ review mà không chiếm không gian điều hướng sản phẩm.
- Luôn giữ header ở trạng thái khách trong prototype; không giả lập một session đăng nhập.
- Viết lại lesson card theo kiểu catalogue, có chủ đề, trình độ, thời lượng, mô tả và người đăng.
- Chỉnh form field để label/help/error được nối bằng `aria-describedby`; vẫn giữ trạng thái disabled/readonly khi nghiệp vụ chưa kết nối.
- Prototype hồ sơ thể hiện họ tên là trường duy nhất được phép chỉnh sửa trong nghiệp vụ thật; các trường và nút đang khóa trong preview để tránh gửi dữ liệu giả. Email/role chỉ đọc.
- Loại bỏ các con số tổng hợp giả khỏi thẻ thống kê quản trị; chỉ hiển thị trạng thái chờ dữ liệu.
- Giữ gamification ở trạng thái chờ RULE-01; chỉ thể hiện max shield = 2 theo CORE-01.
- Viết lại stylesheet theo token và nhóm component, font hệ thống, không tải tài nguyên ngoài.
- Căn chỉnh cách duyệt bài và mô tả thao tác dựa trên các trang luyện nghe/dictation như Parroto, DailyDictation, British Council, ELLLO, EnglishClub, Randall's ESL Lab, VOA Learning English, Breaking News English và Listen A Minute; chỉ mượn pattern UX, không mang thêm tính năng ngoài scope.

## D. File chính thêm mới/cập nhật

| File | Hành động | Vai trò |
|---|---|---|
| `src/main/java/vn/edu/hcmute/englishweb/controller/HomeServlet.java` | Cập nhật | Thiết lập metadata trang chủ và forward tới `home.jsp`. |
| `src/main/java/vn/edu/hcmute/englishweb/controller/UiPreviewServlet.java` | Cập nhật | Whitelist 15 prototype; mọi route giữ trạng thái guest, không đại diện session thật. |
| `src/main/webapp/WEB-INF/views/common/header.jsp` | Cập nhật | Header gọn, đăng nhập/đăng ký và menu xem trước theo nhóm. |
| `src/main/webapp/WEB-INF/views/common/navigation.jsp` | Cập nhật | Navigation chính, active state theo màn hình. |
| `src/main/webapp/WEB-INF/views/common/footer.jsp` | Cập nhật | Footer và link đến các khu vực có route preview. |
| `src/main/webapp/WEB-INF/views/home.jsp` | Cập nhật | Trang chủ mô tả đúng mô hình Listening & Dictation. |
| `src/main/webapp/WEB-INF/tags/layout.tag` | Dùng chung | Khung JSP bao gồm header/footer, UTF-8 và tài nguyên CSS/JS. |
| `src/main/webapp/WEB-INF/tags/form-field.tag` | Cập nhật | Label, required, help, error, disabled/readonly và ARIA. |
| `src/main/webapp/WEB-INF/tags/lesson-card.tag` | Cập nhật | Thẻ Lesson theo kiểu catalogue, bỏ waveform giả. |
| `src/main/webapp/WEB-INF/tags/button.tag` | Dùng chung | Nút và link-button. |
| `src/main/webapp/WEB-INF/tags/alert.tag` | Dùng chung | Alert theo trạng thái. |
| `src/main/webapp/assets/css/app.css` | Cập nhật | Design tokens, component styles, page layout, breakpoints. |
| `src/main/webapp/assets/js/app.js` | Cập nhật | Menu mobile và keyboard behavior. |
| `src/main/webapp/WEB-INF/views/prototype/*.jsp` | Giữ/cập nhật nhỏ | 15 prototype theo route; dữ liệu mẫu được ghi rõ. |
| `README_UI-01.md` | Cập nhật | Hướng dẫn kỹ thuật, phạm vi và checklist. |
| `docs/ui-01-handover.md` | Cập nhật | Biên bản bàn giao chi tiết. |
| `worklog.md` | Cập nhật | Nhật ký UI-01; không sửa nội dung QA-01. |

`pom.xml`, `WEB-INF/web.xml`, database/schema, SRT fixtures và QA-01 test cases được giữ nguyên. Không thêm dependency.

## E. Các route prototype

| Route screen | Trang |
|---|---|
| `login` | Đăng nhập |
| `register` | Đăng ký |
| `profile` | Hồ sơ |
| `library` | Thư viện bài nghe |
| `lesson` | Chi tiết bài nghe |
| `upload` | Đăng bài nghe + một SRT |
| `my-lessons` | Bài của tôi |
| `practice` | Luyện nghe từng đoạn |
| `result` | Kết quả |
| `history` | Lịch sử |
| `vocabulary` | Sổ từ vựng |
| `review` | Ôn từ |
| `study` | Streak/khiên/xu/XP/pet |
| `admin-users` | Quản trị tài khoản |
| `admin-lessons` | Quản trị bài nghe |

URL: `/english-web/ui-preview?screen=<screen>`. Trang chủ: `/english-web/home`.

## F. Ranh giới nghiệp vụ và dữ liệu

- Mỗi Lesson có một video YouTube và một file SRT; không hiển thị hoặc thiết kế nhiều transcript cho một Lesson.
- Không gửi transcript chuẩn xuống client trong lúc luyện. Mock practice chỉ thể hiện vùng nhập đáp án và nhãn; không in nội dung transcript chuẩn.
- Hồ sơ chỉ cho phép chỉnh sửa `fullName`; email và role chỉ đọc. Không đưa coins/role/passwordHash vào form. Backend lấy user ID từ session.
- Admin preview không xác thực role và không thay đổi dữ liệu. Route quản trị thật phải được AUTH-03 bảo vệ.
- Các số liệu ở result/history/vocabulary nếu xuất hiện đều là dữ liệu mẫu và phải có nhãn mẫu. Không tạo số tổng hợp cho admin dashboard.
- RULE-01 còn chờ chốt: không tự đặt streak, số xu, XP, pet level, lịch ôn hoặc luật khiên; max shield là 2 theo CORE-01.
- Không tự thêm like, ranking, shop, pet food, auto subtitle, tải video hoặc luồng duyệt bài.
- Form/CTA nghiệp vụ bị khóa hoặc dẫn tới đúng màn hình preview có nhãn; không được coi như chức năng đã chạy.

## G. Kiểm thử

### Kiểm tra tĩnh đã thực hiện

- JavaScript được kiểm tra cú pháp bằng `node --check`; CSS được parse và không có lỗi cú pháp.
- Kiểm tra tĩnh 15 route whitelist và view JSP tương ứng; kiểm tra các URL tài nguyên nội bộ dùng `c:url`.
- Rà soát mã menu mobile: toggle, đóng khi chọn link, Escape, click ngoài và resize; chưa kiểm tra tương tác trong trình duyệt.
- Rà soát các breakpoint responsive trong CSS. Các kích thước cần xác nhận trực quan trên trình duyệt gồm 320, 360, 390, 430, 520, 768, 1024, 1366 và 1600 px.

### Bắt buộc kiểm tra trên IntelliJ/Tomcat

- JDK 17; Tomcat 10.1; context `/english-web`.
- Build `mvn clean package`.
- Deploy `english-web:war exploded` và mở `/english-web/home`.
- Mở đủ 15 route preview.
- Kiểm tra DevTools Network không 404 CSS/JS, Console không lỗi.
- Kiểm tra header/nav/footer, label, alert, button và lesson card ở từng trang.

**Giới hạn kiểm thử trong môi trường dựng:** Chromium không mở được trang do môi trường chặn điều hướng (`ERR_BLOCKED_BY_ADMINISTRATOR`); Maven và Tomcat không có sẵn. Vì vậy chỉ ghi nhận các kiểm tra tĩnh nêu trên; chưa xác nhận giao diện trực quan trên browser, chưa build Maven và chưa compile/deploy JSP. Chưa đánh dấu UI-01 hoàn tất. Cần chạy checklist trên máy có IntelliJ, JDK 17, Maven và Tomcat 10.1.

## H. Phối hợp nhóm

`app.css`, `layout.tag`, header/navigation/footer và các tag component là tài nguyên dùng chung. Người sửa CSS chung cần báo nhóm, tránh sửa trực tiếp trên `main`. Các thành viên làm AUTH/LESS/PRA/VOC/GAM/ADM nên dùng lại layout/tag hiện có, không sao chép header/footer hoặc tạo hệ class riêng nếu đã có component tương ứng.
