# UI-01-FE · Layout JSP dùng chung và giao diện ListenLab

**Người phụ trách:** Nhựt Quân
**Story:** UI-01 · Dựng layout JSP và CSS dùng chung
**Task:** UI-01-FE
**Branch gợi ý:** `feat/ui-01-layout`
**Context path khi chạy:** `/english-web`
**Môi trường mục tiêu:** Java 17, Maven WAR, Jakarta Servlet 6, JSP/EL/JSTL, Tomcat 10.1

> Tài liệu này mô tả phần nền giao diện và bộ màn hình prototype được chuẩn bị theo README dự án và toàn bộ worklog. Các màn hình prototype dùng dữ liệu tĩnh để review bố cục; chúng không chứng minh các story AUTH/LESS/PRA/VOC/GAM/ADM đã hoàn thành. Không có SQL, DAO, Service, thay đổi schema hoặc xử lý nghiệp vụ trong UI-01.

## 1. Hiểu đúng sản phẩm

ListenLab là website **luyện nghe tiếng Anh và chép chính tả (Listening & Dictation)** kết hợp chia sẻ bài nghe trong cộng đồng. Luồng chính được mô tả trong README:

1. Người đăng tạo một Lesson bằng **một liên kết video YouTube và một file phụ đề SRT**.
2. SRT được chia thành các đoạn theo timestamp.
3. Người học chọn bài trong thư viện, nghe từng đoạn và nhập lại nội dung nghe được.
4. Server đối chiếu câu trả lời với transcript, trả kết quả và lưu tiến độ của lượt luyện.
5. Người học có thể tiếp tục bài đang làm, xem kết quả và lịch sử.

Một Lesson không có nhiều video hoặc nhiều bộ transcript. Người dùng và admin dùng cùng loại Lesson. Đây không phải một nền tảng học từ vựng tổng quát; các màn hình tài khoản, từ vựng, streak/khiên/xu/pet và admin là các khu vực bổ trợ theo worklog.

## 2. Phạm vi UI-01 và những gì không thuộc UI-01

### UI-01 bàn giao

- Header, điều hướng chính và footer dùng chung.
- Khung JSP dùng chung để các view không phải chép lại HTML/CSS nền.
- Component form input có label, required, help, error, disabled/readonly.
- Component button/link-button có variant và trạng thái disabled.
- Component alert: info, success, warning, error.
- Component lesson card cho thư viện bài nghe.
- Bố cục responsive desktop/tablet/mobile và quy ước class CSS.
- Trang `/home` minh họa tổng thể sản phẩm và 15 route prototype để review các màn hình của các story sau.
- JavaScript chỉ điều khiển menu mobile và trạng thái accessibility của menu.

### Không triển khai trong UI-01

Đăng nhập/session/CSRF; truy vấn hoặc ghi PostgreSQL; upload/parse SRT; nhúng và điều khiển YouTube IFrame thật; phát từng timestamp; chấm đáp án; lưu/khôi phục tiến độ; lưu từ; lịch ôn; tính streak/khiên/xu/XP/pet; phân quyền admin; sửa/xóa Lesson. Các nghiệp vụ này thuộc story tương ứng trong worklog.

## 3. Giao diện tổng thể được thể hiện

| Nhóm | Màn hình | Route preview | Story liên quan |
|---|---|---|---|
| Trang chung | Trang chủ | `/home` | UI-01 |
| Tài khoản | Đăng nhập | `/ui-preview?screen=login` | AUTH-02-FE |
| Tài khoản | Đăng ký | `/ui-preview?screen=register` | AUTH-01-FE |
| Tài khoản | Hồ sơ | `/ui-preview?screen=profile` | AUTH-04-FE |
| Bài nghe cộng đồng | Thư viện | `/ui-preview?screen=library` | LESS-03-FE |
| Bài nghe cộng đồng | Chi tiết bài nghe | `/ui-preview?screen=lesson` | LESS-03-FE |
| Bài nghe cộng đồng | Đăng video + SRT | `/ui-preview?screen=upload` | LESS-02-FE |
| Bài nghe cộng đồng | Bài của tôi | `/ui-preview?screen=my-lessons` | LESS-04-FE |
| Luyện nghe | Player, nhập câu và tiến độ | `/ui-preview?screen=practice` | PRA-01..PRA-05-FE |
| Luyện nghe | Kết quả | `/ui-preview?screen=result` | PRA-06-FE |
| Luyện nghe | Lịch sử | `/ui-preview?screen=history` | PRA-06-FE |
| Từ vựng | Sổ từ vựng | `/ui-preview?screen=vocabulary` | VOC-01-FE |
| Từ vựng | Ôn từ | `/ui-preview?screen=review` | VOC-02-FE |
| Thói quen học | Streak/khiên/xu/XP/pet | `/ui-preview?screen=study` | RULE-01, GAM-01..03 |
| Quản trị | Quản lý tài khoản | `/ui-preview?screen=admin-users` | ADM-01-FE |
| Quản trị | Quản lý bài nghe | `/ui-preview?screen=admin-lessons` | ADM-02-FE |

Các route trên do `UiPreviewServlet` whitelist. Màn hình preview mở được để review layout, không có session đăng nhập và không ghi dữ liệu.

## 4. Cây thư mục liên quan

```text
src/main/
├── java/vn/edu/hcmute/englishweb/controller/
│   ├── HomeServlet.java
│   └── UiPreviewServlet.java
└── webapp/
    ├── WEB-INF/
    │   ├── tags/
    │   │   ├── layout.tag
    │   │   ├── button.tag
    │   │   ├── form-field.tag
    │   │   ├── alert.tag
    │   │   └── lesson-card.tag
    │   └── views/
    │       ├── common/
    │       │   ├── header.jsp
    │       │   ├── navigation.jsp
    │       │   └── footer.jsp
    │       ├── prototype/
    │       │   └── 15 màn hình mock theo route ở mục 3
    │       └── home.jsp
    └── assets/
        ├── css/app.css
        └── js/app.js
```

`pom.xml` và `WEB-INF/web.xml` được giữ nguyên từ project gốc.

## 5. Thành phần JSP dùng chung

| Component | Trách nhiệm |
|---|---|
| `<t:layout>` | Khung HTML, UTF-8, title, nạp CSS/JS, include header/footer và vùng nội dung trang. |
| `header.jsp` | Brand, tài khoản ở trạng thái guest, nhãn preview và menu mở các prototype theo nhóm. |
| `navigation.jsp` | Điều hướng chính, active state theo `activePage`. |
| `footer.jsp` | Link thư viện, chia sẻ, lịch sử và từ vựng. |
| `<t:form-field>` | Input/textarea có label, required, help, error, disabled/readonly; error/help được nối bằng `aria-describedby`. |
| `<t:button>` | Button hoặc link-button với variant/size và hỗ trợ disabled. |
| `<t:alert>` | Thông báo info/success/warning/error và role phù hợp. |
| `<t:lesson-card>` | Thẻ Lesson có chủ đề, trình độ, thời lượng, mô tả và người đăng. |

Ví dụ một view mới:

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<c:url var="libraryUrl" value="/ui-preview">
    <c:param name="screen" value="library" />
</c:url>

<t:layout pageTitle="Trang mới" activePage="profile" previewMode="${previewMode}">
    <section class="section">
        <div class="container narrow-container">
            <h1>Tiêu đề trang</h1>
            <t:form-field id="display-name" name="fullName"
                label="Họ và tên" required="true"
                placeholder="Nhập họ tên" />
            <t:alert type="info" message="Thông tin hướng dẫn." />
            <a class="text-link" href="${libraryUrl}">Mở thư viện</a>
        </div>
    </section>
</t:layout>
```

## 6. Quy ước CSS và giao diện

- CSS dùng chung đặt tại `src/main/webapp/assets/css/app.css`.
- Class theo BEM: `.block`, `.block__element`, `.block--modifier`; ví dụ `.lesson-card__body`, `.button--primary`.
- `.container` giới hạn chiều rộng nội dung; `.section` tạo khoảng cách dọc; `.form-row` chia cột ở desktop và xếp dọc ở mobile.
- Component nên sử dụng class có ngữ nghĩa; tránh selector phụ thuộc cấu trúc HTML sâu hoặc `nth-child` để định dạng chức năng.
- Giữ thiết kế nhất quán: nền sáng, màu xanh lá trầm làm màu hành động, đường viền trung tính, bo góc vừa phải, độ tương phản đủ đọc; không thêm hiệu ứng/đồ họa chỉ để trang trí.
- Trước khi sửa stylesheet chung, báo nhóm và kiểm tra ảnh hưởng lên tất cả route prototype.

### Tham khảo phong cách và cách tổ chức nội dung

Các nguồn được xem để đối chiếu cách người học tìm bài, xem thông tin bài nghe và thao tác khi luyện. Đây là tham khảo về UX; không sao chép logo, nội dung, hình ảnh, màu thương hiệu hay mã nguồn.

| Nguồn | Điểm tham khảo | Không đưa sang đồ án nếu chưa có trong yêu cầu |
|---|---|---|
| [Parroto – Topics](https://parroto.app/vi/topics) và [Dictation](https://parroto.app/dictation) | Duyệt theo chủ đề/trình độ; card bài nghe có tiêu đề, cấp độ, thời lượng; khu vực video và nhập dictation. | AI tạo transcript, shadowing, speaking feedback hoặc các tính năng phụ khác. |
| [DailyDictation](https://dailydictation.com/) | Hướng dẫn thao tác theo từng bước: nghe, nhập, kiểm tra và đọc lại. | Không tự thêm các bước/tính năng không có trong SRT workflow của nhóm. |
| [British Council – Listening](https://learnenglish.britishcouncil.org/free-resources/listening) | Chia bài theo CEFR và mô tả mục tiêu của từng cấp độ. | Không tự thêm bài kiểm tra xếp lớp hoặc favourite. |
| [ELLLO](https://www.elllo.org/) | Danh mục nghe theo A1–C1, dạng hội thoại/video và chủ đề. | Không tạo bộ nội dung ngoài mô hình Lesson của nhóm. |
| [EnglishClub – Online Dictation](https://www.englishclub.com/listening/dictation.php) | Phân chia elementary/intermediate/advanced; hướng dẫn nghe và nhập lại. | Không tự bổ sung audio player riêng nếu đồ án dùng một video YouTube cho mỗi Lesson. |
| [Randall's ESL Cyber Listening Lab](https://www.esl-lab.com/) | Tìm bài theo nhóm chủ đề và mức độ nghe. | Không đưa quiz hoặc study path vào UI nếu không có Story tương ứng. |
| [VOA Learning English](https://learningenglish.voanews.com/) | Tổ chức tài liệu theo Beginning/Intermediate/Advanced và series. | Không thêm chuyên mục tin tức riêng vào mô hình dữ liệu nếu chưa được nhóm yêu cầu. |
| [Breaking News English](https://breakingnewsenglish.com/) | Bài nghe theo chủ đề và nhiều cấp độ. | Không thêm bài báo, quiz hoặc nhiều tốc độ audio vào Lesson. |
| [Listen A Minute](https://listenaminute.com/) | Danh mục chủ đề dễ quét, tìm bài theo từ khóa/chủ đề. | Không biến thư viện thành kho audio độc lập; Lesson vẫn là YouTube + SRT. |
| [PoorLingo](https://www.poorlingo.com/en/home) | Tham khảo cách đưa nội dung/video vào luồng luyện. | Không sao chép visual/brand hoặc thêm chức năng không nằm trong README/worklog. |

**Quyết định thiết kế:** dùng bố cục catalogue nội dung thay vì landing page quảng cáo; ưu tiên chủ đề, CEFR, tiêu đề, thời lượng và người đăng trên card; màn luyện dành diện tích chính cho player, đoạn hiện tại, vùng nhập và tiến độ. Giao diện tiết chế, không dùng mascot/ảnh stock/waveform trang trí, không tải font hoặc icon pack ngoài. Những tính năng như AI transcript, speaking, quiz, ranking, favourite, audio speed không được tự đưa vào phạm vi UI-01.

## 7. Font chữ và encoding

- Không dùng Google Fonts, CDN font, icon pack ngoài hoặc ảnh stock từ Internet.
- Font stack: `system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial, sans-serif`.
- File JSP có `pageEncoding="UTF-8"`; HTML có `<meta charset="UTF-8">`; Servlet đặt response `text/html;charset=UTF-8`.
- Nếu tiếng Việt hiển thị lỗi, kiểm tra encoding file trong IntelliJ là UTF-8 và response/header trước khi thay font.

## 8. Ranh giới nghiệp vụ phải giữ

- Mỗi Lesson gồm một video YouTube và một bộ SRT. Không thêm nhiều transcript, tự lấy phụ đề hoặc tải video.
- Transcript/đáp án chuẩn không được đưa xuống client trong lúc khởi tạo lượt luyện; server dùng nội dung này để đối chiếu.
- AUTH-04 chỉ cho phép cập nhật họ tên. Trong prototype, trường được khóa vì chưa có backend; email/role là thông tin chỉ đọc; không gửi role, coins hoặc passwordHash từ form. Backend lấy User ID từ session.
- ADM screens chỉ là mock UI; route quản trị thật phải được bảo vệ bởi AUTH-03 và kiểm tra role ở server.
- RULE-01 chưa chốt đầy đủ luật streak, khiên, xu, XP, pet và lịch ôn. Không tự tạo số liệu hoặc quy tắc; chỉ ghi nhận sức chứa tối đa 2 khiên theo CORE-01.
- Không tự thêm like, ranking, shop, thức ăn pet, quy trình duyệt bài hoặc kiểu Lesson mới.
- Nút thao tác nghiệp vụ trong prototype bị khóa hoặc chỉ hiển thị trạng thái. Link điều hướng chỉ mở route preview đã whitelist.

## 9. Chạy trong IntelliJ IDEA

Yêu cầu: JDK 17, Maven, Tomcat 10.1.x.

1. Giải nén project và mở thư mục có `pom.xml`.
2. Chọn Project SDK/JDK 17.
3. Reload Maven Project.
4. Run → Edit Configurations → Tomcat Server → Local.
5. Chọn Tomcat 10.1.x và Deployment `english-web:war exploded`.
6. Application context đặt `/english-web`.
7. Run và mở `http://localhost:8080/english-web/home`.
8. Mở preview theo các route ở mục 3, ví dụ `http://localhost:8080/english-web/ui-preview?screen=practice`.

Build command:

```bash
mvn clean package
```

WAR dự kiến: `target/english-web.war`. Không cần PostgreSQL để xem các màn hình prototype. Database chỉ cần khi triển khai các story nghiệp vụ.

## 10. Checklist nghiệm thu

- [ ] Trang chủ rõ ràng trên desktop và mobile.
- [ ] Header/navigation/footer hiển thị nhất quán trên 16 màn hình.
- [ ] Tất cả màn hình gọi chung layout; không sao chép CSS.
- [ ] Form có label; help/error đọc được; trạng thái disabled/readonly rõ ràng.
- [ ] Button/alert/lesson card dùng component chung.
- [ ] Internal links và CSS/JS sử dụng `c:url`; không hardcode context path.
- [ ] JSP không chứa Java scriptlet hoặc SQL.
- [ ] Không có link chức năng giả; preview được ghi rõ là dữ liệu mẫu.
- [ ] Kiểm tra 1440, 1024, 768, 390 và 320 px, không tràn ngang.
- [ ] Menu mobile mở/đóng bằng nút, đóng khi chọn link và bằng Escape.
- [ ] DevTools Network không có 404 CSS/JS; Console không lỗi JS.
- [ ] `mvn clean package` và compile JSP trên Tomcat 10.1 thành công.
- [ ] `git diff --check` không báo lỗi khoảng trắng.

## 11. Đưa code lên GitHub

Tạo branch riêng và chép các file patch theo đúng đường dẫn tương đối vào root repository:

```bash
git switch main
git pull origin main
git switch -c feat/ui-01-layout

git status --short
git diff --check
```

Sau khi review file thay đổi:

```bash
git add README.md README_UI-01.md worklog.md docs/ src/main/
git diff --cached --check
git commit -m "feat(ui-01): refine shared JSP layout and responsive UI"
git push -u origin feat/ui-01-layout
```

Tạo Pull Request vào `main`. Trong mô tả PR cần nêu các component dùng chung, danh sách màn hình prototype, ảnh preview desktop/mobile và các kiểm thử runtime đã/chưa thực hiện.

## 12. Trạng thái kiểm tra của bản bàn giao

Đã kiểm tra tĩnh: JavaScript syntax (`node --check`), parse CSS, cấu trúc UTF-8/JSP, route whitelist và liên kết tài nguyên nội bộ. Chromium bị môi trường chặn điều hướng (`ERR_BLOCKED_BY_ADMINISTRATOR`), Maven/Tomcat không có sẵn; vì vậy chưa xác nhận trực quan trên browser, chưa build Maven và chưa compile/deploy JSP. Không chuyển UI-01 sang Hoàn thành trước khi chạy checklist ở mục 10 trên máy có IntelliJ/Tomcat.
