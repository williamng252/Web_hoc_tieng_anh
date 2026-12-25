# Phân tích & Quy trình thực hiện Story AUTH-02 · Đăng nhập, đăng xuất và session

Tài liệu tổng hợp phân tích project, yêu cầu, phạm vi thực hiện, tiêu chí nghiệm thu, bản đồ phụ thuộc và quy trình triển khai chi tiết cho **Epic 2 · Story AUTH-02** (`AUTH-02-FE` và `AUTH-02-BE` — người nhận: Xuân Nhật, tham chiếu [worklog.md](worklog.md)).

> **Lưu ý về tài liệu hợp đồng:** Trong repo không có file `main-contract.md`; tài liệu hợp đồng chính thức của nhóm là [docs/domain-contract.md](docs/domain-contract.md).

---

## 1. Tổng quan website & giao thức đang xây dựng

Từ [README.md](README.md), [docs/domain-contract.md](docs/domain-contract.md), [pom.xml](pom.xml) và [src/main/webapp/WEB-INF/web.xml](src/main/webapp/WEB-INF/web.xml):

- **Sản phẩm:** **ListenLab** — website học tiếng Anh theo hướng **luyện nghe và chép chính tả từng từ (Listening & Dictation)** kết hợp chia sẻ bài nghe cộng đồng (1 bài `Lesson` = 1 video YouTube + 1 file phụ đề `.srt`).
- **Giao thức & mô hình truyền tải:**
  - Giao thức **HTTP/HTTPS** (chạy local trên Tomcat 10.1 ở cổng `8080`, context path `/english-web`).
  - **Server-Side Rendering (SSR)** truyền thống bằng **JSP 3.1 + EL + JSTL 3.0** cho các trang giao diện (luồng form dùng chuẩn **GET** để hiển thị / **POST → Redirect → GET (PRG)** để thay đổi dữ liệu và tránh submit lại khi refresh).
  - **HTTP + JSON** (`application/json`) cho các API tương tác thời gian thực trên trình duyệt (chủ yếu ở màn luyện nghe `/attempts/*` gọi qua JavaScript và YouTube IFrame Player API).
  - Không dùng framework REST hay SPA; bảo vệ trạng thái bằng **HttpSession cookie** + **CSRF token** (`csrfToken` trong session/form hoặc header `X-CSRF-Token`).
  - Mọi request/response ép chuẩn `UTF-8` trong [web.xml](src/main/webapp/WEB-INF/web.xml).
- **Kiến trúc phân tầng (Murach) & Stack kỹ thuật:**
  - **Java 17**, **Jakarta Servlet 6.0** (`jakarta.servlet.*`), **Tomcat 10.1.x**, đóng gói WAR (`english-web.war`).
  - **Tầng dữ liệu:** **Jakarta Persistence (JPA 3.1) + Hibernate 6.6.4 + HikariCP + PostgreSQL** (`RESOURCE_LOCAL` transaction).
  - Luồng xử lý chuẩn:
    `Trình duyệt → Filter (filter) → Servlet (controllers) → Service (service) + Transactions → DAO ...DB (data) → Entity (business) → PostgreSQL`
  - **Hiện trạng trong repo (từ [worklog.md](worklog.md)):**
    - **Epic 1 (Nền tảng):** `TEAM-01`, `CORE-01`, `QA-01`, `DB-01`, `DB-02`, `OPS-01` đã hoàn thành; `UI-01` đã có bộ layout, tag và prototype JSP trên `master` ([home.jsp](src/main/webapp/WEB-INF/views/home.jsp), [auth-login.jsp](src/main/webapp/WEB-INF/views/prototype/auth-login.jsp), [header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp), [layout.tag](src/main/webapp/WEB-INF/tags/layout.tag)...).
    - **Epic 2 (Tài khoản):** `AUTH-01` (Thành Huy) và `AUTH-04-FE` (Minh Quân) đang làm; `AUTH-03` (Filter đăng nhập, quyền & CSRF) chưa có người nhận; **`AUTH-02` (FE + BE)** do Xuân Nhật phụ trách.

---

## 2. Phân tích Story AUTH-02 · Đăng nhập, đăng xuất và session

Đối chiếu [worklog.md](worklog.md), [docs/domain-contract.md](docs/domain-contract.md) và [docs/test-cases.md](docs/test-cases.md):

### A. Yêu cầu & Hợp đồng dữ liệu bắt buộc
1. **Route & Method (theo `domain-contract.md`):**
   - `GET /login` → Hiển thị trang đăng nhập (nếu đã đăng nhập có thể redirect về `/home` hoặc trang hợp lệ).
   - `POST /login` → Nhận `email`, `password` (và nên kiểm tra `csrfToken` theo quy ước bảo vệ form POST), xác thực tài khoản và tạo phiên đăng nhập.
   - `POST /logout` → Nhận `csrfToken`, hủy session hiện tại và redirect. (**Tuyệt đối không dùng `GET /logout` để đổi trạng thái**).
2. **Session Keys chuẩn (`domain-contract.md`):**
   - `currentUserId`: `String` UUID của user (lấy từ `user.getId()`).
   - `currentUserRole`: `String` (`"USER"` hoặc `"ADMIN"`).
   - `csrfToken`: `String` token ngẫu nhiên gắn với session.
   - *(Gợi ý hiển thị UI)* Nếu header cần hiện tên user đang đăng nhập khi chưa có service đọc user ở mỗi trang, có thể cân nhắc lưu thêm thuộc tính hiển thị không nhạy cảm (như `currentUserName`) hoặc thống nhất với nhóm, nhưng **tuyệt đối không đưa `User` entity, `passwordHash` hoặc thông tin nhạy cảm vào session/HTML/JSON**.
3. **Bảo mật phiên & thông báo lỗi:**
   - **Chống Session Fixation:** Khi đăng nhập thành công, **bắt buộc đổi Session ID** (`request.changeSessionId()` trong Servlet 6.0, hoặc `invalidate()` session cũ rồi tạo mới) và sinh lại `csrfToken` mới.
   - **Xác thực email không phân biệt hoa/thường & khoảng trắng:** [UserDB.findByEmail](src/main/java/vn/edu/hcmute/englishweb/data/UserDB.java) đã chuẩn hóa `email.strip().toLowerCase(Locale.ROOT)`.
   - **Thông báo lỗi chung chung khi sai thông tin:** Không phân biệt "email không tồn tại" hay "sai mật khẩu" — chỉ trả một thông báo chung như *"Email hoặc mật khẩu chưa chính xác"* để tránh lộ tài khoản tồn tại trong DB.
   - **Tài khoản mẫu trong [DevelopmentData.java](src/main/java/vn/edu/hcmute/englishweb/service/DevelopmentData.java):** Có `passwordHash = "DEMO_LOGIN_DISABLED"`. Hàm verify mật khẩu phải đảm bảo chuỗi không đúng định dạng hash hợp lệ sẽ trả `false` (không ném exception 500 ra UI).
   - **Không giữ `EntityManager` ở Servlet:** Dùng [Transactions](src/main/java/vn/edu/hcmute/englishweb/service/Transactions.java) trong `AuthService`, lấy `DBUtil` từ `ServletContext` (`PersistenceListener.DATABASE_ATTRIBUTE`).

### B. Phạm vi thực hiện (`AUTH-02-FE` & `AUTH-02-BE`)
- **Phía Backend (`AUTH-02-BE`):**
  - `AuthService`: phương thức xác thực đăng nhập (`authenticate(email, password)` / `login(...)`) kiểm tra input rỗng, tìm user qua `UserDB.findByEmail`, đối chiếu mật khẩu với `passwordHash`, trả về DTO/kết quả không chứa `passwordHash`.
  - `LoginServlet` (`/login`): xử lý `GET` (render JSP + đảm bảo có `csrfToken` trong session cho form) và `POST` (gọi `AuthService`, nếu sai trả lại form kèm thông báo lỗi + giữ lại `email` đã nhập; nếu đúng thì `changeSessionId()`, ghi `currentUserId`, `currentUserRole`, sinh `csrfToken` mới và redirect PRG).
  - `LogoutServlet` (`/logout`): chỉ nhận `POST`, kiểm tra `csrfToken` hợp lệ, gọi `session.invalidate()`, redirect về `/home` hoặc `/login`.
- **Phía Frontend (`AUTH-02-FE`):**
  - Chuyển mẫu [auth-login.jsp](src/main/webapp/WEB-INF/views/prototype/auth-login.jsp) thành view thật `WEB-INF/views/auth/login.jsp`: bỏ cảnh báo "Bản xem trước", bỏ `disabled="true"`, set `method="post"` trỏ `${loginActionUrl}` (dùng `<c:url value="/login"/>`), nhúng `<input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">`, giữ lại giá trị `email` khi lỗi (escape qua `<t:form-field>` / `<c:out>`), hiển thị lỗi từ server.
  - Cập nhật [header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp):
    - Khi **chưa đăng nhập** (`empty sessionScope.currentUserId`): hiển thị link **Đăng nhập** (`<c:url value="/login"/>`) và **Tạo tài khoản** (`<c:url value="/register"/>`).
    - Khi **đã đăng nhập** (`not empty sessionScope.currentUserId`): hiển thị thông tin phiên (ví dụ tên/vai trò hoặc link Hồ sơ) và **nút Đăng xuất nằm trong `<form method="post" action="${logoutUrl}">` kèm `csrfToken`**, thay thế nút đăng nhập/đăng ký.
  - Dùng lại layout và component sẵn có ([layout.tag](src/main/webapp/WEB-INF/tags/layout.tag), [form-field.tag](src/main/webapp/WEB-INF/tags/form-field.tag), [alert.tag](src/main/webapp/WEB-INF/tags/alert.tag), [button.tag](src/main/webapp/WEB-INF/tags/button.tag)); không viết Java scriptlet hay SQL trong JSP.

### C. Kết quả nghiệm thu cần đạt
Theo checklist của `AUTH-02` trong [worklog.md](worklog.md):
1. **Cô lập session:** Hai trình duyệt (hoặc trình duyệt thường + ẩn danh) đăng nhập 2 tài khoản khác nhau có `JSESSIONID` và `currentUserId`/`currentUserRole` hoàn toàn độc lập.
2. **Bảo mật xác thực & đăng xuất:**
   - Sai mật khẩu hoặc email không tồn tại → không tạo phiên đăng nhập, hiện lỗi an toàn (không tiết lộ email đúng/sai, không lộ stack trace hay hash).
   - Đăng xuất xong (`POST /logout`) → session cũ bị hủy; truy cập lại trang cần login không còn nhận diện là đã đăng nhập; bấm Back hoặc F5 không tự đăng nhập lại.
   - Không lưu `password` hoặc `passwordHash` vào `HttpSession`, HTML, URL hay log.
3. **Ổn định khi refresh (PRG):**
   - Sau khi login thành công và redirect, F5/Refresh giữ nguyên trạng thái đã đăng nhập (không hiện cảnh báo Resubmit Form, không đổi sang session người khác).
   - Sau khi login thất bại, F5 không tự tạo session; khi `POST /login` thành công, Session ID đã được đổi mới so với trước lúc login.
4. **Build sạch:** `mvn clean verify` đạt `BUILD SUCCESS` và sinh `target/english-web.war`.

---

## 3. Các phần phụ thuộc vào task của thành viên khác (Cần note & phối hợp rõ)

| Phụ thuộc vào | Người nhận | Mức độ ảnh hưởng tới `AUTH-02` | Cần phối hợp / xử lý thế nào? |
|---|---|---|---|
| **AUTH-01** (`AUTH-01-BE`, `AUTH-01-FE`) | **Thành Huy** *(Đang làm)* | **Phụ thuộc cứng (Blocker)** | 1. **Thư viện & chuẩn băm mật khẩu:** [pom.xml](pom.xml) hiện chưa có dependency hash mật khẩu (như `jBCrypt` hoặc `BCrypt`/Argon2). Bạn và Thành Huy **bắt buộc phải chốt chung 1 thư viện và dùng chung 1 hàm/class hash & verify** (cùng nằm trong `AuthService` hoặc `PasswordHasher`) để chuỗi hash do `AUTH-01` lưu lúc đăng ký verify khớp 100% ở `AUTH-02`.<br>2. **Route `/register`:** Trong lúc chờ `AUTH-01` merge, link "Tạo tài khoản" trên trang login & header có thể trỏ `/register` theo `domain-contract.md` (hoặc giữ fallback nếu chưa merge), nhưng khi test end-to-end đăng ký → đăng nhập cần dữ liệu tạo từ `AUTH-01` (vì user seed trong `DevelopmentData` đang gán `DEMO_LOGIN_DISABLED`). |
| **UI-01** (`UI-01-FE`) | **Nhựt Quân** *(Đang làm)* | **Phụ thuộc mềm** | Layout và prototype `auth-login.jsp`, `header.jsp`, `app.css` đã có trên `master`. Tuy nhiên vì `UI-01` vẫn ghi "Đang làm", **trước khi sửa `header.jsp` hoặc thêm class CSS cho form logout**, cần kiểm tra xem Nhựt Quân có PR nào đang mở sửa `header.jsp` / `app.css` không để tránh conflict. Không sửa file prototype gốc nếu Nhựt Quân đang review; hãy tạo view thật trong `WEB-INF/views/auth/login.jsp`. |
| **AUTH-03** (`AUTH-03-BE`, `AUTH-03-FE`) | *(Chưa nhận)* | **Phụ thuộc xuôi & giao điểm CSRF** | `AUTH-03` phụ thuộc vào `AUTH-02` để chạy `AuthFilter` / `AdminFilter` / `CsrfFilter`. Tuy nhiên có 2 điểm giao thoa bạn cần làm chuẩn sẵn cho `AUTH-03`:<br>1. `AUTH-02` phải set đúng **`currentUserId`**, **`currentUserRole`** và **`csrfToken`** trong session theo tên key ở `domain-contract.md`.<br>2. Trong `LoginServlet`/`LogoutServlet` (khi `CsrfFilter` của `AUTH-03` chưa có), bạn vẫn nên sinh `csrfToken` khi mở form `GET /login` và **tự kiểm tra `csrfToken` trong `POST /logout`** (và có thể ở `POST /login` nếu session đã có token) để khi `AUTH-03` gắn `CsrfFilter` vào mọi `POST` thì login/logout không bị vỡ. |
| **AUTH-04** (`AUTH-04-FE`, `AUTH-04-BE`) | **Minh Quân** *(Đang làm)* | **Giao điểm điều hướng trên Header** | `AUTH-04` cần `AUTH-02` để lấy `currentUserId` từ session. Khi bạn cập nhật [header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp) cho trạng thái đã đăng nhập, hãy thống nhất với Minh Quân link dẫn tới `/profile` (Hồ sơ cá nhân) và tên session attribute hiển thị tên người dùng (nếu có). |
| **QA-01** (`QA-01-QA`) | **Thành Huy** *(Hoàn thành)* | **Tham khảo kiểm thử** | Sử dụng các ca kiểm thử phân quyền & session (`AUTH-01`..`AUTH-05`) trong [docs/test-cases.md](docs/test-cases.md) để đối chiếu kết quả. |

---

## 4. Quy trình thực hiện chi tiết từng bước

### Bước 1: Đồng bộ code, tạo branch & chốt hợp đồng kỹ thuật với nhóm
1. Pull code mới nhất từ `master`:
   ```bash
   git checkout master && git pull origin master
   ```
   Tạo branch theo gợi ý trong `worklog.md`: làm chung 1 PR hoặc tách 2 branch tuần tự `feat/auth-02-session-be` (Backend trước) và `feat/auth-02-session-fe` (Frontend sau).
2. **Trao đổi gấp với Thành Huy (`AUTH-01`) trước khi viết code:**
   - Thống nhất thư viện băm mật khẩu thêm vào [pom.xml](pom.xml) (khuyến nghị `org.mindrot:jbcrypt` bản `0.4` hoặc `at.favre.lib:bcrypt` — Java 17 thuần, nhẹ, không kéo cả Spring).
   - Thống nhất chữ ký dùng chung của `AuthService` (hoặc `PasswordUtil`) và cấu trúc gói để cả `RegisterServlet` (`AUTH-01`) và `LoginServlet` (`AUTH-02`) cùng dùng mà không đè code nhau.
   - Xác nhận với Minh Quân (`AUTH-04`) về link `/profile` trên header sau khi đăng nhập.
3. Kiểm tra môi trường chạy local theo [database/README.md](database/README.md): đảm bảo Tomcat 10.1 + PostgreSQL chạy được `/english-web/home` với `DB_SCHEMA_ACTION=init`, `DB_SEED_DEMO=true`.

---

### Bước 2: Thiết kế & cài đặt tầng Service / Bảo mật (`AUTH-02-BE`)
1. **Thêm thư viện hash mật khẩu vào [pom.xml](pom.xml)** (nếu `AUTH-01` chưa merge lên `master`, nhớ báo Thành Huy dùng đúng `groupId/artifactId/version` đó để khi merge không xung đột).
2. **Tạo lớp tiện ích/nghiệp vụ băm & kiểm tra mật khẩu** (ví dụ `util/PasswordHasher.java` hoặc method trong `service/AuthService.java`):
   - Hàm `verify(String rawPassword, String storedHash)`:
     - Trả về `false` ngay nếu `rawPassword == null || rawPassword.isEmpty() || storedHash == null || storedHash.isBlank()`.
     - Bắt trường hợp `storedHash` không đúng định dạng BCrypt (như `"DEMO_LOGIN_DISABLED"` trong `DevelopmentData`) bằng `try/catch (IllegalArgumentException)` hoặc kiểm tra prefix `$2a$`/`$2b$`/`$2y$` → trả `false`, **không ném HTTP 500**.
3. **Tạo DTO kết quả xác thực** (ví dụ `dto/AuthenticatedUser.java` hoặc `AuthService.LoginResult`, `implements Serializable` không chứa `passwordHash`):
   - Chỉ chứa `id` (`String`), `fullName` (`String`), `email` (`String`), `role` (`String`).
4. **Viết `service/AuthService.java`:**
   - Nhận `DBUtil` (từ `ServletContext`), khởi tạo `Transactions` và `UserDB`.
   - Hàm `Optional<AuthenticatedUser> login(String email, String rawPassword)`:
     - Kiểm tra `email` không null/blank và `rawPassword` không null/empty; chuẩn hóa `email.strip().toLowerCase(Locale.ROOT)`.
     - Chạy trong `transactions.run(em -> ...)`: gọi `userDB.findByEmail(em, email)`.
     - Nếu tìm thấy user, kiểm tra `PasswordHasher.verify(rawPassword, user.getPasswordHash())`.
     - Chỉ khi khớp mới map sang `AuthenticatedUser` (đọc xong mọi field trong transaction). Nếu không tìm thấy hoặc sai mật khẩu → trả `Optional.empty()`.
5. **Tạo helper quản lý Session & CSRF** (ví dụ `util/SessionAuth.java` để `AUTH-02`, `AUTH-03`, `AUTH-04` dùng lại thống nhất):
   - Hằng số chuẩn theo `domain-contract.md`:
     - `ATTR_USER_ID = "currentUserId"`
     - `ATTR_USER_ROLE = "currentUserRole"`
     - `ATTR_CSRF_TOKEN = "csrfToken"`
     - (Tùy chọn phục vụ UI header: `ATTR_USER_NAME = "currentUserName"`)
   - Hàm `ensureCsrfToken(HttpSession session)`: nếu chưa có `csrfToken` trong session thì tạo chuỗi ngẫu nhiên bằng `java.security.SecureRandom` (32 byte hex hoặc Base64 URL-safe) và lưu vào session.
   - Hàm `isValidCsrf(HttpServletRequest request)`: đọc token từ param `csrfToken` hoặc header `X-CSRF-Token`, so sánh hằng thời gian (`MessageDigest.isEqual`) với token trong session hiện tại (nếu có session).
   - Hàm `establishLoginSession(HttpServletRequest request, AuthenticatedUser user)`:
     - Lấy hoặc tạo session (`request.getSession(true)`).
     - Gọi **`request.changeSessionId()`** để chống Session Fixation.
     - Ghi `currentUserId`, `currentUserRole` (và `currentUserName` nếu dùng), đồng thời **tạo mới `csrfToken`** lưu vào session.

---

### Bước 3: Cài đặt `LoginServlet` và `LogoutServlet` (`AUTH-02-BE`)
1. **Tạo `controllers/LoginServlet.java` (`@WebServlet("/login")`):**
   - Trong `init()`: có thể giữ reference `UserDB` hoặc tạo `AuthService` từ `ServletContext.getAttribute(PersistenceListener.DATABASE_ATTRIBUTE)`. *(Lưu ý: tuyệt đối không giữ `EntityManager` làm field của Servlet).*
   - **`doGet`:**
     - Kiểm tra nếu session đã có `currentUserId` → `response.sendRedirect(request.getContextPath() + "/home")`.
     - Lấy/tạo session và gọi `ensureCsrfToken(session)` để form login có sẵn token.
     - Nếu có thông báo trạng thái từ query/flash (ví dụ vừa đăng xuất thành công), gán attribute hiển thị an toàn.
     - Forward tới `/WEB-INF/views/auth/login.jsp` (gán `pageTitle = "ListenLab | Đăng nhập"`, `activePage = "login"`).
   - **`doPost`:**
     - Đặt encoding UTF-8; kiểm tra `csrfToken` hợp lệ (nếu thiếu/sai → trả `403` hoặc báo lỗi phiên hết hạn và render lại form kèm token mới).
     - Đọc `email` và `password` từ `request.getParameter(...)`.
     - Kiểm tra định dạng đầu vào cơ bản (rỗng/trống từng trường): nếu thiếu, gán map lỗi theo trường (`emailError`, `passwordError`), giữ lại `email` (không giữ `password`), đặt HTTP status `400` hoặc forward lại `/WEB-INF/views/auth/login.jsp`.
     - Gọi `authService.login(email, password)`:
       - **Thất bại:** gán thông báo lỗi chung (`loginError = "Email hoặc mật khẩu chưa chính xác."`), giữ lại `email` đã nhập, **không giữ `password`**, đảm bảo không tiết lộ email có tồn tại hay không, forward lại `/WEB-INF/views/auth/login.jsp`.
       - **Thành công:** gọi `establishLoginSession(request, authUser)` (đổi session ID + lưu `currentUserId`, `currentUserRole`, `csrfToken` mới), thực hiện **PRG Redirect**: `response.sendRedirect(request.getContextPath() + "/home")` (hoặc `/profile` / trang đích nếu nhóm có `returnUrl` đã kiểm tra an toàn — tránh Open Redirect).
2. **Tạo `controllers/LogoutServlet.java` (`@WebServlet("/logout")`):**
   - **Không implement `doGet`** (hoặc mặc định Servlet trả `405 Method Not Allowed`), bảo đảm quy tắc `domain-contract.md`: không dùng GET để thay đổi dữ liệu.
   - **`doPost`:**
     - Lấy `HttpSession session = request.getSession(false)`.
     - Nếu `session != null`: kiểm tra `csrfToken` từ form/header khớp `session.getAttribute("csrfToken")`. Nếu thiếu/sai → `response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ.")` và **không** hủy session.
     - Nếu hợp lệ (hoặc đã hết session từ trước): gọi `session.invalidate()` (nếu `session != null`), sau đó redirect về `request.getContextPath() + "/login?loggedOut=1"` (hoặc `/home`).

---

### Bước 4: Xây dựng giao diện Đăng nhập & Cập nhật Header/Đăng xuất (`AUTH-02-FE`)
1. **Tạo `src/main/webapp/WEB-INF/views/auth/login.jsp`:**
   - Copy cấu trúc HTML/CSS chuẩn từ [src/main/webapp/WEB-INF/views/prototype/auth-login.jsp](src/main/webapp/WEB-INF/views/prototype/auth-login.jsp) (giữ nguyên class CSS `auth-section`, `auth-layout`, `form-panel`, `demo-form`... trong `app.css`).
   - Bỏ các `<t:alert>` xem trước và thông báo lỗi mẫu.
   - Sửa `<form class="demo-form" method="post" action="${loginPostUrl}">` (với `<c:url var="loginPostUrl" value="/login" />`).
   - Thêm `<input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />`.
   - Bỏ `disabled="true"` trên 2 `<t:form-field>` (`email`, `password`) và nút submit `<t:button text="Đăng nhập" type="submit" variant="primary" />`.
   - Truyền `value="${emailValue}"`, `error="${emailError}"` cho field `email`; `error="${passwordError}"` cho field `password` (**không bao giờ điền lại `value` cho field `password`**).
   - Hiển thị `<t:alert type="error" .../>` khi có `loginError` và `<t:alert type="success" .../>` khi vừa đăng xuất (`param.loggedOut eq '1'`).
   - Cập nhật link "Tạo tài khoản" trỏ `<c:url value="/register" />` (theo `domain-contract.md`; hoặc ghi chú rõ nếu chờ `AUTH-01`).
   - Kiểm tra an toàn XSS: mọi dữ liệu xuất ra JSP phải dùng `<c:out>` hoặc tag `<t:form-field>`/`<t:alert>` đã escape sẵn; **không dùng scriptlet `<% ... %>`**.
2. **Cập nhật [src/main/webapp/WEB-INF/views/common/header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp):**
   - Dùng `<c:choose>` kiểm tra `not empty sessionScope.currentUserId`:
     - **`<c:when test="${not empty sessionScope.currentUserId}">`:**
       - Hiển thị tên/vai trò người dùng (escape qua `<c:out value="${sessionScope.currentUserName}" />`, kèm link tới `<c:url value="/profile" />` hoặc `<c:url value="/admin/users" />` nếu `sessionScope.currentUserRole eq 'ADMIN'`).
       - Hiển thị nút **Đăng xuất** bên trong một `<form method="post" action="${logoutUrl}" class="header-logout-form">` với `<input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />` và `<button type="submit" class="button button--secondary button--small">Đăng xuất</button>`.
     - **`<c:otherwise>`:**
       - Đổi link `Đăng nhập` sang `<c:url value="/login" />` và `Tạo tài khoản` sang `<c:url value="/register" />` (lưu ý: nếu vẫn muốn giữ chế độ preview cho `/ui-preview` khi `previewMode eq true` thì có thể xét điều kiện `not empty sessionScope.currentUserId` trước).
3. **Kiểm tra CSS trong [src/main/webapp/assets/css/app.css](src/main/webapp/assets/css/app.css):**
   - Nếu thêm form logout inline trong `.header-actions`, kiểm tra hiển thị trên cả desktop và mobile (viewport < 900px) không bị vỡ layout; nếu có sửa `app.css`, thông báo cho Nhựt Quân (`UI-01`) biết theo đúng quy ước trong `worklog.md`.

---

### Bước 5: Kiểm thử cục bộ & Kiểm tra điều kiện nghiệm thu
*(Lưu ý: Hiện `AUTH-01` đang làm, nên để test đăng nhập trước khi `AUTH-01` merge, bạn có thể tạm tạo 1 user test trong PostgreSQL bằng đúng thuật toán BCrypt đã chốt với Thành Huy — tuyệt đối không commit mật khẩu/user test đó lên Git.)*

Thực hiện đủ các ca kiểm thử sau trên Smart Tomcat + PostgreSQL:
1. **Build Maven:** Chạy `mvn clean verify` → phải `BUILD SUCCESS`, đóng gói `target/english-web.war` không lỗi.
2. **Test đăng nhập hợp lệ:**
   - Mở `GET /english-web/login`, kiểm tra HTML trả về có `csrfToken` ẩn trong form, không có `passwordHash`.
   - Đăng nhập đúng email (thử cả viết HOA/thường và khoảng trắng đầu cuối) + đúng mật khẩu → chuyển hướng `302` sang `/home`, header hiện tên người dùng và nút **Đăng xuất**.
   - Kiểm tra DevTools (Network/Application Cookies): giá trị `JSESSIONID` **sau khi login khác với trước khi login**.
3. **Test refresh & PRG:**
   - Sau khi login thành công, bấm F5 nhiều lần → vẫn giữ trạng thái đăng nhập, không hiện popup xác nhận gửi lại form.
4. **Test đăng nhập sai & tài khoản demo:**
   - Sai mật khẩu / email không tồn tại / tài khoản `demo.learner@example.test` (`DEMO_LOGIN_DISABLED`) → báo lỗi chung, không tạo `currentUserId` trong session, không lộ stack trace hay hash, field password trống.
5. **Test 2 trình duyệt độc lập:**
   - Chrome thường đăng nhập User A, Chrome Incognito (hoặc Edge) đăng nhập User B → F5 cả hai bên vẫn hiển thị đúng session của từng người, không lẫn nhau.
6. **Test đăng xuất & CSRF:**
   - Thử gửi `GET /english-web/logout` → bị từ chối (`405`).
   - Thử gửi `POST /english-web/logout` thiếu hoặc sai `csrfToken` → bị từ chối (`403`), session không bị hủy nhầm.
   - Bấm nút **Đăng xuất** hợp lệ → session bị hủy, quay lại header khách; mở lại `/home` hoặc bấm nút Back rồi F5 không tự đăng nhập lại.
7. *(Khuyến nghị thêm Unit Test)* Viết unit test kiểm tra `PasswordHasher` / `AuthService` (hoặc ít nhất test `PasswordHasher.verify` với BCrypt hợp lệ, sai password, và `"DEMO_LOGIN_DISABLED"`) để `mvn clean verify` và GitHub Actions CI ([.github/workflows/build.yml](.github/workflows/build.yml)) tự động kiểm tra mỗi khi mở PR.

---

### Bước 6: Tạo Pull Request & Cập nhật `worklog.md`
1. Kiểm tra `git status` và `git diff`: chắc chắn không commit mật khẩu DB, file `.env`, `target/`, hay `.idea/` thay đổi ngoài ý muốn.
2. Push branch (`feat/auth-02-session-be` / `feat/auth-02-session-fe`) và mở Pull Request vào `master` theo mẫu [.github/pull_request_template.md](.github/pull_request_template.md).
3. Chỉ đánh dấu tích các ô nghiệm thu của `AUTH-02` và cập nhật trạng thái `"Hoàn thành"` trong [worklog.md](worklog.md) sau khi đã test chạy thật cùng `AUTH-01` (hoặc ghi rõ phần đã test độc lập nếu chờ merge `AUTH-01`) và được thành viên khác review PR.
