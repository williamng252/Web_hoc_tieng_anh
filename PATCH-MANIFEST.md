# ListenLab – UI-01 GitHub Manual Patch

Patch này dùng đường dẫn tương đối với repository gốc. Giải nén nội dung ZIP **ngay vào thư mục gốc repository nhóm** (cùng cấp với `pom.xml`), giữ nguyên cây thư mục và ghi đè các file được liệt kê. Không giải nén thành một project lồng bên trong repository.

## Phạm vi

- Người phụ trách: Nhựt Quân.
- Story/task: UI-01 / UI-01-FE.
- Branch gợi ý: `feat/ui-01-layout`.
- Bổ sung layout JSP, shared tags, common header/navigation/footer, trang chủ và 15 prototype để review tổng thể theo README/worklog.
- Không sửa `pom.xml`, `WEB-INF/web.xml`, schema/database hoặc file QA-01 gốc.
- Prototype chỉ chứa dữ liệu mẫu; chưa triển khai xác thực, upload/parse SRT, YouTube player, chấm điểm, lưu tiến độ, lịch ôn hoặc phân quyền.

**File thêm mới:** 28  
**File cập nhật:** 4  
**Tổng file patch (không tính manifest):** 32

## File thêm mới

- `README_UI-01.md`
- `docs/ui-01-handover.md`
- `src/main/java/vn/edu/hcmute/englishweb/controller/UiPreviewServlet.java`
- `src/main/webapp/WEB-INF/tags/alert.tag`
- `src/main/webapp/WEB-INF/tags/button.tag`
- `src/main/webapp/WEB-INF/tags/form-field.tag`
- `src/main/webapp/WEB-INF/tags/layout.tag`
- `src/main/webapp/WEB-INF/tags/lesson-card.tag`
- `src/main/webapp/WEB-INF/views/common/footer.jsp`
- `src/main/webapp/WEB-INF/views/common/header.jsp`
- `src/main/webapp/WEB-INF/views/common/navigation.jsp`
- `src/main/webapp/WEB-INF/views/prototype/admin-lessons.jsp`
- `src/main/webapp/WEB-INF/views/prototype/admin-users.jsp`
- `src/main/webapp/WEB-INF/views/prototype/auth-login.jsp`
- `src/main/webapp/WEB-INF/views/prototype/auth-register.jsp`
- `src/main/webapp/WEB-INF/views/prototype/history.jsp`
- `src/main/webapp/WEB-INF/views/prototype/lesson-create.jsp`
- `src/main/webapp/WEB-INF/views/prototype/lesson-detail.jsp`
- `src/main/webapp/WEB-INF/views/prototype/library.jsp`
- `src/main/webapp/WEB-INF/views/prototype/my-lessons.jsp`
- `src/main/webapp/WEB-INF/views/prototype/practice.jsp`
- `src/main/webapp/WEB-INF/views/prototype/profile.jsp`
- `src/main/webapp/WEB-INF/views/prototype/result.jsp`
- `src/main/webapp/WEB-INF/views/prototype/study-dashboard.jsp`
- `src/main/webapp/WEB-INF/views/prototype/vocabulary-review.jsp`
- `src/main/webapp/WEB-INF/views/prototype/vocabulary.jsp`
- `src/main/webapp/assets/css/app.css`
- `src/main/webapp/assets/js/app.js`

## File cập nhật

- `README.md`
- `src/main/java/vn/edu/hcmute/englishweb/controller/HomeServlet.java`
- `src/main/webapp/WEB-INF/views/home.jsp`
- `worklog.md`

## Cách áp dụng

```bash
git switch main
git pull origin main
git switch -c feat/ui-01-layout
```

1. Giải nén ZIP vào root repository và giữ nguyên đường dẫn tương đối.
2. Xem `git status --short` để xác nhận các file thêm/cập nhật.
3. Chạy `git diff --check`.
4. Mở project bằng IntelliJ, chạy `mvn clean package`; deploy Tomcat 10.1 với context `/english-web`.
5. Kiểm tra `/english-web/home` và đủ 15 URL `/english-web/ui-preview?screen=...`; kiểm tra Network/Console.
6. Chỉ đánh dấu nghiệm thu sau khi JSP được compile và các route chạy thực tế.

```bash
git add README.md README_UI-01.md worklog.md docs/ src/main/
git diff --cached --check
git commit -m "feat(ui-01): refine shared JSP layout and responsive UI"
git push -u origin feat/ui-01-layout
```

## Kiểm tra đã thực hiện

- `node --check` cho `src/main/webapp/assets/js/app.js`.
- XML parse cho `pom.xml` và `WEB-INF/web.xml`; cả hai không thay đổi so với source gốc.
- CSS parse không có lỗi cú pháp.
- 24 file JSP/tag được kiểm tra UTF-8; không có Java scriptlet hoặc SQL.
- 15 route preview khớp đủ 15 file JSP.
- CSS/JS không tham chiếu font/CDN/tài nguyên từ xa.
- Worklog gốc được giữ nguyên nội dung, chỉ thêm nhật ký UI-01 ở cuối.
- `git diff --check` sạch trên patch áp vào bản sao source gốc.
- Chưa chạy Maven/Tomcat và chưa xác nhận compile/deploy JSP trong môi trường dựng.
