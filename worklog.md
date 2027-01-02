# Bảng nhận việc · Website luyện nghe tiếng Anh

Mỗi mục Epic gom một nhóm chức năng. Mỗi Story giữ mã cũ, mô tả đầu ra và tiêu chí nghiệm thu. Mỗi dòng dưới **Task để nhận** là một việc có người nhận, trạng thái và PR riêng. FE phụ trách JSP, CSS và JavaScript. BE phụ trách Servlet, Service và truy xuất dữ liệu qua JPA/Hibernate. Package theo Murach: business (JavaBean/Entity), data (DAO JPA đặt tên ...DB), controllers (Servlet), service (nghiệp vụ); filter giữ riêng. Nhật phụ trách mapping Entity và cấu hình JPA trong DB-01/DB-02; các task chức năng dùng các lớp ...DB theo hợp đồng chung.

## Epic 1 · Nền tảng phát triển

### Story TEAM-01 · Chuẩn hóa môi trường và cách làm Git cho nhóm

M0 · Nền tảng · P0 · 3 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Một người làm đầu mối kiểm tra Java 17, Maven, Tomcat 10.1 và PostgreSQL của nhóm.
- Mời thành viên vào repo, hướng dẫn clone, tạo branch theo mã task và mở PR.
- Ghi đúng biến DB_URL, DB_USER, DB_PASSWORD để cấu hình JPA/Hibernate khi chạy Tomcat; .env.example chỉ là mẫu và không tự được Tomcat nạp.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| TEAM-01-OPS | Chuẩn hóa môi trường và cách làm Git cho nhóm. Bàn giao theo checklist bên dưới. | Anh Quân | Hoàn thành | … |

**File liên quan** · README.md; .gitignore; .env.example; cài đặt repo GitHub

**Branch gợi ý** · `chore/team-01-setup`

**Nghiệm thu story**

- [x] Cả 5 người mở được /english-web/home trên máy mình.
- [x] Mỗi người tạo thử branch/PR và biết cập nhật main.
- [x] Thống nhất main giữ bản chạy được, người khác review trước khi merge, không commit mật khẩu/target/.idea.

Task điều phối: một người nhận chính, cả nhóm xác nhận đã chạy được. Không tạo thêm repo riêng cho mỗi thành viên.

### Story CORE-01 · Chốt 7 model và hợp đồng giữa các chức năng

M0 · Nền tảng · P0 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Chốt User, Lesson, ListeningSegment, ListeningAttempt, VocabularyCard, Pet, StudyStreak.
- Một Lesson cộng đồng có một video và một bộ transcript/SRT; user/admin đều đăng được. Không có PublicLesson/PersonalLesson.
- Chốt UUID, role USER/ADMIN, vị trí segment từ 0, session keys, tên route, DTO/JSON cho player và DAO.
- Chốt chuẩn chấm, giới hạn SRT, và quy tắc sửa/xóa bài đã có lượt luyện trước khi viết phần phụ thuộc.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| CORE-01-DESIGN | Chốt 7 model và hợp đồng giữa các chức năng. Bàn giao theo checklist bên dưới. |Anh Quân | Hoàn Thành | … |

**File liên quan** · docs/domain-contract.md; src/main/java/vn/edu/hcmute/englishweb/business/

**Branch gợi ý** · `docs/core-01-contracts`

**Nghiệm thu story**

- [x] Có tài liệu hợp đồng được nhóm review và các POJO thống nhất tên field/getter/setter.
- [x] Phân biệt người đăng bài với người học bài; nhiều user học nhiều bài qua nhiều attempt.
- [x] User không cần field pet/studyStreak/vocabularyCards; các quan hệ vẫn được giữ.
- [x] Không có luật thưởng hoặc chức năng mới được tự thêm.


### Story UI-01 · Dựng layout JSP và CSS dùng chung

M0 · Nền tảng · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Tạo header, navigation, footer, form input, nút, thông báo lỗi và thẻ bài nghe dùng chung.
- Chốt bố cục desktop/mobile và quy ước class CSS để các bạn làm màn riêng dùng lại.
- Dùng JSP/EL/JSTL, c:url theo context /english-web; không viết SQL hoặc Java scriptlet trong JSP.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| UI-01-FE | Dựng layout JSP và CSS dùng chung. Bàn giao theo checklist bên dưới. | Nhựt Quân | Đang Làm | … |

**File liên quan** · WEB-INF/views/common/; assets/css/; assets/js/; home.jsp

**Branch gợi ý** · `feat/ui-01-layout`

**Nghiệm thu story**

- [ ] Có trang mẫu hiển thị rõ trên điện thoại và desktop.
- [ ] Các trang dùng lại layout mà không phải chép CSS riêng.
- [ ] Không có liên kết chức năng giả được trình bày như đã hoạt động; biểu mẫu có label và thông báo dễ hiểu.

Có thể dùng dữ liệu mẫu để làm UI; chưa cần chờ database. Người sửa CSS chung cần báo cho nhóm.

### Story QA-01 · Chuẩn bị dữ liệu mẫu và checklist kiểm thử

M0 · Nền tảng · P0 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Chuẩn bị SRT hợp lệ ≥3 đoạn và các file rỗng/sai timestamp/nhiều dòng/có BOM.
- Soạn ca nhập từng từ đúng/sai, thử lại, khác hoa/thường, dấu câu, nhập thừa nhiều từ, Hiện từ, Hiện toàn bộ đoạn; ghi expected cursor, mặt nạ và điểm theo domain-contract.md.
- Viết kịch bản hai user cùng học một bài, refresh, học lại và kiểm tra quyền.
- Dùng nội dung tự soạn hoặc có quyền sử dụng; không đưa mật khẩu thật vào fixture.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| QA-01-QA | Chuẩn bị dữ liệu mẫu và checklist kiểm thử. Bàn giao theo checklist bên dưới. | Thành Huy | Hoàn thành | … |

**File liên quan** · src/test/resources/; docs/test-cases.md

**Branch gợi ý** · `test/qa-01-fixtures`

**Nghiệm thu story**

- [x] Mỗi fixture ghi rõ đầu vào, mục đích và kết quả mong đợi hoặc điểm còn cần nhóm chốt.
- [x] Có checklist để người làm parser, chấm bài và DAO tái sử dụng.
- [x] Phân biệt ca sẽ kiểm thử với ca đã chạy; chưa đánh dấu pass khi chức năng chưa tồn tại.

Phù hợp người muốn bắt đầu từ kiểm thử/tài liệu. Kết quả chấm chính thức theo cơ chế từng từ trong domain-contract.md; Huy cập nhật PR QA-01.

### Story DB-01 · Thiết kế Entity JPA và ánh xạ schema PostgreSQL

M0 · Nền tảng · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01

**Phạm vi**

- Bổ sung annotation Jakarta Persistence vào 7 JavaBean trong package business. Dùng @Entity, @Table, @Id, @Column và annotation quan hệ phù hợp; giữ constructor rỗng, getter/setter, Serializable và nghiệp vụ đã chốt. Chỉ thêm/thay đổi field khi thực sự cần mapping và thống nhất với nhóm.
- Ánh xạ các bảng users, lessons, listening_segments, listening_attempts, attempt_answers, vocabulary_cards, pets và study_streaks. Chọn và kiểm chứng cách ánh xạ ID UUID phù hợp Java/Hibernate/PostgreSQL.
- User đăng nhiều Lesson qua createdBy; một Lesson gồm nhiều ListeningSegment; mỗi ListeningAttempt thuộc đúng User và Lesson. User có nhiều thẻ từ, tối đa một pet và một streak. Xác định owner, mappedBy, khóa ngoại, UNIQUE và cascade phù hợp, bảo toàn lịch sử học.
- Ánh xạ attempt_answers để lưu câu đã mở, vị trí từ, nguồn tự nhập đúng/gợi ý (CORRECT/HINT); lưu current_word_index và revealed_word_count. Chọn Entity phụ hoặc mapping tập hợp phù hợp, bảo đảm dữ liệu từng đoạn khớp lesson của attempt.
- Email không trùng khác hoa/thường, thứ tự segment duy nhất trong bài, ID/khóa ngoại hợp lệ. Cho phép học lại nhiều lần; không đặt UNIQUE(user_id, lesson_id) trên attempt.
- Thiết kế ERD từ mapping JPA và phối hợp DB-02 kiểm tra schema sinh trên PostgreSQL mới. Nếu dùng SQL bổ sung để tạo ràng buộc hoặc migration thì lưu trong database/, truy xuất nghiệp vụ vẫn qua JPA.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|-----------|---|
| DB-01-BE | Bổ sung mapping Entity JPA, quan hệ và schema PostgreSQL. Bàn giao theo checklist bên dưới. | Xuân Nhật | Hoàn thành | … |

**File liên quan** · src/main/java/vn/edu/hcmute/englishweb/business/; database/README.md; ERD; SQL bổ sung nếu cần

**Branch gợi ý** · `feat/db-01-schema`

**Nghiệm thu story**

- [x] 7 model nghiệp vụ được ánh xạ JPA, Hibernate khởi tạo mapping và tạo/kiểm tra schema trên PostgreSQL sạch khi kết hợp DB-02.
- [x] PK/FK/UNIQUE, ID UUID, ownership, thứ tự segment và quan hệ đúng theo domain-contract.md. Mỗi user có tối đa một pet/streak và số khiên nằm trong 0..2.
- [x] Với fixture hai tài khoản và một bài có ít nhất 3 segment, mỗi tài khoản lưu được lượt luyện riêng; học lại tạo attempt mới. Dữ liệu từng từ được lưu để resume và tính điểm.
- [x] Tài liệu mapping khớp schema thực tế, ghi rõ ràng buộc còn do Service kiểm tra.
- [x] Chính sách tạo schema phát triển và migration rõ ràng; dữ liệu đang dùng không bị xóa khi restart.

Nhật giữ đầu mối mapping Entity và schema. DB-01 và DB-02 phối hợp vì chạy thử mapping cần provider đã cấu hình.

### Story DB-02 · Cấu hình JPA/Hibernate và quy ước transaction

M0 · Nền tảng · P0 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · DB-01 (có thể chuẩn bị cấu hình song song, nghiệm thu cùng mapping)

**Phạm vi**

- Thêm dependency Jakarta Persistence và Hibernate tương thích Java 17/Tomcat 10.1 vào pom.xml; giữ PostgreSQL JDBC Driver để Hibernate kết nối.
- Tạo src/main/resources/META-INF/persistence.xml với persistence unit thống nhất và transaction-type RESOURCE_LOCAL. Khai báo Entity đã ánh xạ; lấy DB_URL, DB_USER và DB_PASSWORD từ môi trường chạy thông qua cấu hình khởi tạo, không commit mật khẩu.
- Viết data/DBUtil.java khởi tạo EntityManagerFactory dùng chung ở cấp ứng dụng và tạo EntityManager cho từng nghiệp vụ. Khởi tạo/đóng factory theo vòng đời ứng dụng, đóng EntityManager sau mỗi lần dùng.
- Thống nhất các lớp ...DB dùng EntityManager, persist/find/merge/remove và JPQL với tham số. Service quản lý begin/commit/rollback, truyền cùng EntityManager tới các lớp ...DB cho toàn bộ nghiệp vụ; không lưu EntityManager trong field Servlet.
- Cấu hình kết nối/pool do provider hoặc DataSource quản lý nếu cần. Dùng chế độ tạo/kiểm tra schema trên database phát triển sạch và cấu hình an toàn cho database có dữ liệu.
- Chuẩn bị CRUD mẫu để các thành viên làm theo (ví dụ UserDB), ghi quy ước UTC cho timestamp và Asia/Ho_Chi_Minh cho ngày streak.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|----------|---|
| DB-02-BE | Cấu hình JPA/Hibernate, EntityManager và transaction. Bàn giao theo checklist bên dưới. | Xuân Nhật | Hoàn thành | … |

**File liên quan** · pom.xml; src/main/resources/META-INF/persistence.xml; data/DBUtil.java; cấu hình vòng đời ứng dụng nếu cần; README.md

**Branch gợi ý** · `feat/db-02-jpa` (nếu đã tạo `feat/db-02-jdbc` thì có thể tiếp tục branch đó và cập nhật PR)

**Nghiệm thu story**

- [x] Maven đóng WAR thành công, Hibernate khởi tạo EntityManagerFactory và kết nối được PostgreSQL thật.
- [x] CRUD mẫu dùng EntityManager/JPQL, đọc được fixture và đóng EntityManager sau mỗi nghiệp vụ.
- [x] Transaction nhiều bước rollback toàn bộ khi một bước lỗi; không chia nhỏ giao dịch giữa các DAO tham gia cùng nghiệp vụ.
- [x] Restart giữ dữ liệu đã lưu; thông tin đăng nhập database nằm ngoài Git, lỗi chỉ log phía server.
- [x] Có README hướng dẫn thành viên khác cấu hình database và tái sử dụng DBUtil, lớp ...DB và transaction.

Kết quả và lệnh kiểm tra nằm trong [database/README.md](database/README.md).

### Story OPS-01 · Thêm CI build WAR cho Pull Request

M0 · Nền tảng · P0 · 3 giờ dự kiến cho cả story

**Phụ thuộc** · TEAM-01

**Phạm vi**

- Chạy Maven trên Java 17 khi mở PR vào main; khi đã có test thì chạy cùng build.
- Tạo template PR có mô tả thay đổi, cách thử và thay đổi SQL.
- Ghi cách chọn status check của workflow trong rule bảo vệ main.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| OPS-01-OPS | Thêm CI build WAR cho Pull Request. Bàn giao theo checklist bên dưới. |Minh Quân | Hoàn thành | … |

**File liên quan** · .github/workflows/build.yml; .github/pull_request_template.md

**Branch gợi ý** · `ci/ops-01-build`

**Nghiệm thu story**

- [x] PR có build thành công và sinh WAR tên thống nhất english-web.war.
- [x] Một commit cố ý không compile phải làm check fail; sửa lại thì pass.
- [x] Không đưa thông tin DB production vào workflow hoặc log.

## Epic 2 · Tài khoản và quyền truy cập

### Story AUTH-01 · Đăng ký tài khoản

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · DB-02, UI-01

**Phạm vi**

- Tạo form đăng ký, kiểm tra họ tên/email/mật khẩu và xác nhận mật khẩu.
- Băm mật khẩu bằng thư viện nhóm đã chốt; tài khoản mới luôn role USER.
- Tạo user và trạng thái pet/streak mặc định theo schema trong một transaction.
- Hiển thị lỗi email trùng hoặc dữ liệu không hợp lệ.

**Task để nhận**

| **Mã task** | **Việc bàn giao** | **Người nhận** | **Trạng thái** | **PR** |
| ----------- | ----------------- | -------------- | -------------- | ------ |
| AUTH-01-FE | Dựng form đăng ký. Hiện lỗi theo trường và điều hướng sau khi đăng ký thành công. | Thành Huy | Hoàn thành | … |
| AUTH-01-BE | Tạo tài khoản trong một transaction. Đáp ứng các điều kiện phía server trong checklist của story. | Thành Huy | Hoàn thành | … |

**File liên quan** · RegisterServlet; AuthService; UserDB; views/auth/register.jsp

**Branch gợi ý** · `feat/auth-01-register-fe`, `feat/auth-01-register-be`

**Nghiệm thu story**

- [x] Đăng ký thành công lưu dữ liệu thật ; DB không chứa mật khẩu gốc.
- [x] Email trùng khác hoa/thường bị từ chối.
- [x] Không thể gửi thêm role=ADMIN để nâng quyền.
- [x] Lỗi giữa transaction không để lại tài khoản hoặc trạng thái con dở dang.

### Story AUTH-02 · Đăng nhập, đăng xuất và session

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · AUTH-01

**Phạm vi**

- Kiểm tra email và password hash, tạo session theo hợp đồng CORE-01.
- Đổi session ID sau login, không lưu password/hash vào session.
- Logout hủy session; thông báo lỗi đăng nhập không tiết lộ dữ liệu nhạy cảm.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|-----------|---|
| AUTH-02-FE | Làm màn đăng nhập và nút đăng xuất. Hiển thị lỗi đăng nhập và cập nhật thanh điều hướng theo phiên. | Xuân Nhật | Đã triển khai và kiểm thử, đã nghiệm thu tích hợp AUTH-03, chờ review | … |
| AUTH-02-BE | Xác thực mật khẩu và quản lý session. Đáp ứng các điều kiện phía server trong checklist của story. | Xuân Nhật | Đã triển khai và kiểm thử, đã nghiệm thu tích hợp AUTH-03, chờ review | … |

**File liên quan** · LoginServlet; LogoutServlet; AuthService; views/auth/login.jsp

**Branch gợi ý** · `feat/auth-02-session-fe`, `feat/auth-02-session-be`

**Cập nhật tích hợp AUTH-01 (26/12/2026)** · Đã sửa verify theo Argon2id/Password4j của đăng ký, giữ luồng session/CSRF tương thích. Đã chạy WAR trên Tomcat + PostgreSQL thật: đăng ký → login, PRG, đổi JSESSIONID/token, hai cookie jar độc lập và refresh, CSRF login/logout, GET logout 405, logout về khách đều đạt. Hai tài khoản thử đã được dọn. Xem [báo cáo AUTH-02](docs/auth-02-session.md). Đã triển khai và kiểm thử, chờ review và nghiệm thu tích hợp với AUTH-03; chưa xác nhận chặn route bảo vệ sau logout.

**Cập nhật UI trực tiếp (26/12/2026)** · Đã thao tác và quan sát trên Chromium desktop 1440×900, mobile viewport 390×844 và 320×740: form login, required, lỗi sai thông tin, thông báo đăng ký/logout, header trước/sau login, refresh, logout và menu mobile. Đã sửa header tràn ngang/cắt menu tại 320px, hiện lại link login trên mobile, giữ tên dài rút gọn và nút logout; thêm phiên bản CSS để tránh cache bản cũ. Kiểm tra lại đạt. AUTH-02 đã có kiểm thử giao diện; còn chờ review PR. **Để sau AUTH-03:** AuthFilter/AdminFilter/CsrfFilter chung, từ chối route cần login/quản trị sau logout; chưa tích nghiệm thu cho phần filter. Form đăng ký tối thiểu vẫn chờ AUTH-01-FE, không phải lỗi của luồng login.

**Nghiệm thu story**

- [x] Hai tài khoản có session riêng — đã kiểm thử HTTP bằng hai cookie jar độc lập; chưa chạy hai trình duyệt thật đồng thời.
- [x] Sai mật khẩu không vào được tài khoản; thông báo lỗi chung không tiết lộ tài khoản tồn tại hay không.
- [x] Logout hủy session; refresh trang chủ trở lại trạng thái khách, không ảnh hưởng phiên tài khoản khác.
- [x] Refresh không làm đăng nhập lại hoặc tạo session người khác — đã kiểm thử HTTP và trực tiếp trên trình duyệt.
- [x] Logout xong không truy cập được màn/API cần login

**Tích hợp AUTH-03 đã nghiệm thu (30/12/2026)** · AuthFilter, AdminFilter và CsrfFilter đã có và dùng đúng session key của AUTH-02. Login/logout dùng kiểm tra CSRF chung của filter. Đã kiểm thử hai phiên độc lập: đăng ký/login qua filter; đổi session ID/token; GET logout 405 khi đang login; logout thiếu/sai token 403 và giữ phiên; logout đúng token hủy phiên; route bảo vệ HTML/JSON/POST bị chặn sau logout và khi replay cookie cũ; USER không vào được route ADMIN; logout một phiên không ảnh hưởng phiên khác. Không cần sửa code production. Đã dọn đúng hai tài khoản thử cùng pet/streak. Toàn bộ checklist AUTH-02 đã đạt trong phạm vi kiểm thử ghi nhận; còn chờ review PR. Các ghi chú chờ AUTH-03 ngày 26/12 ở trên là lịch sử trước tích hợp, được thay thế bởi kết quả này. Chi tiết và cách chạy lại: [báo cáo AUTH-02](docs/auth-02-session.md).

### Story AUTH-03 · Filter đăng nhập, quyền và CSRF

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · AUTH-02, CORE-01

**Phạm vi**

- Áp dụng kiểm tra session cho route cần login và role ADMIN cho route quản trị.
- Kiểm tra CSRF token cho request thay đổi dữ liệu, kể cả request từ JavaScript.
- Thống nhất cách trả lỗi cho form và JSON; lỗi 401/403 không trả thành trang thành công.
- Ownership vẫn phải kiểm tra trong Service của mỗi feature.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| AUTH-03-FE | Gửi token từ form và JavaScript. POST gửi đúng token và giao diện báo khi phiên hết hạn. | Anh Quân | Hoàn thành | … |
| AUTH-03-BE | Viết filter xác thực, quyền và CSRF. Đáp ứng các điều kiện phía server trong checklist của story. | Anh Quân | Hoàn thành | … |

**File liên quan** · filter/AuthFilter; filter/AdminFilter; filter/CsrfFilter; form và request JS dùng chung

**Branch gợi ý** · `feat/auth-03-filters-fe`, `feat/auth-03-filters-be`

**Nghiệm thu story**

- [x] User chưa login và user thường không gọi được API quản trị.
- [x] Request POST thiếu/sai CSRF token bị từ chối, token hợp lệ vẫn làm việc.
- [x] Không dùng GET để thay đổi dữ liệu; các form/request liên quan được cập nhật cùng PR.

### Story AUTH-04 · Trang hồ sơ người dùng

M2 · Hoàn thiện chức năng · P1 · 3 giờ dự kiến cho cả story

**Phụ thuộc** · AUTH-03, UI-01

**Phạm vi**

- Hiển thị thông tin tài khoản hiện tại và cho sửa họ tên.
- Lấy user ID từ session; không cho form sửa coins, role hoặc passwordHash.
- Không trả passwordHash về HTML/JSON.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| AUTH-04-FE | Làm màn hồ sơ. Hiển thị thông tin hiện tại, cho sửa họ tên và hiển thị kết quả lưu. | Minh Quân | Hoàn thành | … |
| AUTH-04-BE | Đọc và cập nhật hồ sơ theo session. Đáp ứng các điều kiện phía server trong checklist của story. | Minh Quân | Hoàn thành | … |

**File liên quan** · ProfileServlet; UserService; UserDB; views/profile/

**Branch gợi ý** · `feat/auth-04-profile-fe`, `feat/auth-04-profile-be`

**Nghiệm thu story**

- [x] Sửa họ tên tồn tại sau khi restart ứng dụng.
- [x] Thay userId trên request không sửa được hồ sơ người khác.
- [x] Thông tin nhạy cảm không xuất hiện trong response.

## Epic 3 · Chia sẻ bài nghe cộng đồng

### Story LESS-01 · Viết parser URL YouTube và phụ đề SRT

M0 · Nền tảng · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Nhận diện video ID từ URL watch và youtu.be; kiểm tra host/ID, không tải video hoặc tự lấy transcript.
- Đọc SRT UTF-8, timestamp mili giây, nội dung nhiều dòng, BOM và dòng trống.
- Trả các đoạn có thứ tự từ 0, startSeconds/endSeconds/transcript; không trả về HTML.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| LESS-01-BE | Viết parser URL YouTube và phụ đề SRT. Bàn giao theo checklist bên dưới. | Nhựt Quân | Đã triển khai; chờ nghiệm thu local | Chưa tạo |

**File liên quan** · util/YouTubeUrlParser.java; util/SrtParser.java; test cho parser

**Branch gợi ý** · `feat/less-01-parsers`

**Nghiệm thu story**

- [ ] SRT có ít nhất 3 đoạn được parse đúng thứ tự và timestamp.
- [ ] Có ca kiểm tra file lỗi, timestamp kết thúc trước bắt đầu, file rỗng và link không phải YouTube.
- [ ] Không yêu cầu database/Tomcat để chạy parser; chuẩn dữ liệu cuối khớp CORE-01.

Có thể bắt đầu bằng dữ liệu bàn giao; trao đổi với CORE-01 để tránh lệch kiểu trả về. Giới hạn upload được kiểm tra tiếp ở LESS-02.

### Story LESS-02 · Đăng bài nghe cộng đồng kèm SRT

M1 · MVP luyện nghe · P0 · 8 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-01, DB-02, AUTH-03, UI-01

**Phạm vi**

- Form gồm tiêu đề, YouTube URL, chủ đề, trình độ và SRT; xem trước các đoạn trước khi lưu.
- User/admin đăng bằng cùng luồng; created_by lấy từ session.
- Lưu lesson và toàn bộ segment trong một transaction; tên file upload do server tạo.
- Kiểm tra giới hạn file/nội dung, timestamp và đường dẫn; upload nằm ngoài thư mục web công khai.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| LESS-02-FE | Làm form đăng video và xem trước SRT. Hiển thị thứ tự, timestamp, nội dung từng đoạn và lỗi trước khi xác nhận. | Nhựt Quân | Đã triển khai; chờ nghiệm thu local | Chưa tạo |
| LESS-02-BE | Kiểm tra file và lưu bài cùng các đoạn. Đáp ứng các điều kiện phía server trong checklist của story. | Nhựt Quân | Đã triển khai; chờ nghiệm thu local | Chưa tạo |

**File liên quan** · LessonCreateServlet; LessonService; LessonDB; SegmentDB; views/lesson/create.jsp

**Branch gợi ý** · `feat/less-02-upload-fe`, `feat/less-02-upload-be`

**Nghiệm thu story**

- [ ] Bài hợp lệ lưu thật, có ≥1 segment đúng thứ tự và chỉ một bộ transcript.
- [ ] File lỗi/không hợp lệ không tạo bài một phần.
- [ ] Không truy cập file đáp án trực tiếp qua URL công khai.
- [ ] User khác thấy bài đã đăng trong thư viện.


**Ghi chú triển khai (bản làm lại):** đã bổ sung parser và test; tạo form JSP nghiệp vụ có input thật, file picker/kéo-thả, preview server và lưu. Các đường dẫn Chia sẻ bài nghe trong navigation/trang chủ/footer và nút Đăng bài từ prototype đã được chuyển sang `/lessons/create`; prototype vẫn được giữ làm tham chiếu; URL upload cũ và menu preview được chuyển hướng đến form nghiệp vụ để không mở nhầm input minh họa. Backend dùng preview fingerprint SHA-256 trong session để chỉ chấp nhận Save cho đúng bộ trường và byte SRT vừa được preview, rồi lưu Lesson + segments trong một transaction. Chưa thay đổi schema. Các ô nghiệm thu vẫn để trống cho đến khi chạy Maven và kiểm tra Tomcat/PostgreSQL local. Xem `docs/less-01-parsers.md`, `docs/less-02-upload.md`, `INTELLIJ_SETUP_EPIC3.md`.

### Story LESS-03 · Thư viện và chi tiết bài nghe

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-02, UI-01

**Phạm vi**

- Hiển thị bài cộng đồng, lọc chủ đề/trình độ và thông tin người đăng.
- Trang chi tiết có tiêu đề, video, thời lượng và nút bắt đầu luyện.
- Dữ liệu lấy từ PostgreSQL; xử lý danh sách trống và lesson ID không tồn tại.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| LESS-03-FE | Dựng thư viện và trang chi tiết. Lọc theo chủ đề/trình độ, mở bài và hiển thị danh sách trống. | Thành Huy | Hoàn thành | #18 |
| LESS-03-BE | Truy vấn thư viện và chi tiết bài. Đáp ứng các điều kiện phía server trong checklist của story. | Thành Huy | Hoàn thành | #18 |

**File liên quan** · LessonListServlet; LessonDetailServlet; LessonDB; views/lesson/

**Branch gợi ý** · `feat/less-03-library-fe`, `feat/less-03-library-be`

**Nghiệm thu story**

- [x] User thứ hai tìm và mở được bài do user thứ nhất đăng.
- [x] Lọc trả đúng dữ liệu; không hardcode danh sách mẫu.
- [x] Không gửi toàn bộ transcript đáp án vào dữ liệu khởi tạo màn luyện.

### Story LESS-04 · Bài của tôi và quyền sửa/xóa bài

M2 · Hoàn thiện chức năng · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-03, AUTH-03

**Phạm vi**

- Danh sách Bài của tôi lọc theo created_by.
- Chỉ chủ bài hoặc admin được sửa/xóa theo hợp đồng CORE-01.
- Bảo toàn lịch sử khi bài đã có attempt; không xóa dây chuyền hoặc đổi đáp án làm sai kết quả cũ.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|------------|---|
| LESS-04-FE | Làm màn Bài của tôi. Cho sửa hoặc xác nhận xóa, hiển thị lý do khi bài có lịch sử luyện. | Minh Quân  | Hoàn thành | … |
| LESS-04-BE | Kiểm tra chủ bài và bảo toàn lịch sử. Đáp ứng các điều kiện phía server trong checklist của story. | Minh Quân  | Hoàn thành | … |

**File liên quan** · MyLessonsServlet; LessonUpdateServlet; LessonDeleteServlet; LessonService; views/lesson/

**Branch gợi ý** · `feat/less-04-my-lessons-fe`, `feat/less-04-my-lessons-be`

**Nghiệm thu story**

- [x] Sửa/xóa bài mình được khi đúng quy tắc, gọi trực tiếp URL của người khác bị chặn.
- [x] Có ca kiểm tra bài đã có lượt luyện.
- [x] Dữ liệu và file upload được xử lý nhất quán, không chỉ ẩn nút phía giao diện.

## Epic 4 · Luyện nghe và lưu kết quả

### Story PRA-01 · Player nghe và phát lại từng đoạn

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01, UI-01, QA-01

**Phạm vi**

- Nhúng video bằng YouTube IFrame Player API; nhận video ID và timestamp từ DTO.
- Phát từ startSeconds, dừng ở endSeconds, nghe lại và chuyển đoạn đúng trạng thái. Hiển thị mặt nạ từ, ô nhập từng từ, nút Hiện từ và Hiện toàn bộ đoạn theo phản hồi server.
- Xử lý video không nhúng được, tải lỗi và player chưa sẵn sàng.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|------------|---|
| PRA-01-FE | Player nghe và phát lại từng đoạn. Bàn giao theo checklist bên dưới. | Xuân Nhật | Đã triển khai và nghiệm thu với fixture, chờ review | … |

**File liên quan** · views/practice/; assets/js/dictation-player.js

**Branch gợi ý** · `feat/pra-01-player`

**Nghiệm thu story**

- [x] Ba đoạn phát/nghe lại và dừng ở cuối đoạn. Đã kiểm tra YouTube IFrame thật trên Chromium và kiểm tra tham số bắt đầu/kết thúc bằng Node.
- [x] Bấm nghe lại nhanh rồi chuyển đoạn dừng đoạn cũ. Đã kiểm tra trên trình duyệt và bằng test mô phỏng trạng thái buffering cũ.
- [x] Có thông báo và link mở YouTube khi video không nhúng được, script tải lỗi hoặc player chưa sẵn sàng. Kiểm tra ba trường hợp lỗi bằng test JavaScript.
- [x] Fixture trả mặt nạ và tiến độ từ server. Nhập sai giữ nguyên vị trí. Gợi ý mở đúng phạm vi, không tăng số từ tự nhập đúng. Đã kiểm tra trên Tomcat và bằng test Java.

**Chạy thử** · Mở `/english-web/practice-demo` hoặc bấm **Luyện nghe**. Video thử dùng ba mốc 30.250–34.500, 39.125–43.750 và 51.500–55.875 giây. Từ mẫu dùng kiểm tra giao diện và phản hồi server, độc lập với lời thoại của video. Fixture lưu theo phiên và không ghi lượt luyện vào DB. API luyện thật và lưu tiến độ thuộc các story PRA tiếp theo và INT-01.

**Chuyển đoạn theo thao tác người dùng** · Trong fixture PRA-01, mở hoặc nhập đúng từ cuối giữ nguyên mặt nạ đã mở và mốc phát của đoạn. Nút **Đoạn tiếp theo** chỉ bật khi mở hết từ và chỉ chuyển đoạn khi bấm. Đoạn cuối vẫn nghe lại được sau khi hoàn tất. Nút Play gốc của YouTube tiếp tục đoạn đã tạm dừng và vẫn dừng ở mốc cuối.

**Kiểm thử** · `mvn verify` với `LESSON_DB_TESTS=true` và `PROFILE_DB_TESTS=true` đạt 36/36. `node --test src/test/js/dictation-player.test.cjs` đạt 3/3. Trên Tomcat thử cổng 18082, `python src/test/scripts/pra01-integration.py` kiểm tra JSP, CSRF, gợi ý giữ nguyên đoạn, chuyển đoạn thủ công, request cũ và làm lại. Chromium phát/nghe lại đủ ba đoạn bằng YouTube IFrame. Bản sửa đã thử mở toàn bộ đoạn 1, mở từng từ đến cuối đoạn 2, bấm **Đoạn tiếp theo**, và tạm dừng rồi bấm Play trực tiếp trên YouTube đến đúng mốc cuối đoạn. Giao diện mobile kiểm tra tại viewport 390 px ở lần nghiệm thu đầu.

**Kiểm tra hồi quy sau pull/merge (2027-01-01)** · Kiểm tra nhánh `feat/pra-01` tại `6b5ae3d`, đối chiếu với bản PRA-01 `c0dd3ba`. Merge bổ sung LESS-03 và chuyển link thư viện ở trang chủ/navigation/footer sang `/lessons`; không thay đổi servlet/fixture, JSP/CSS/JavaScript hoặc test của PRA-01. Không phát hiện ảnh hưởng cần sửa trong phạm vi PRA-01; giữ trạng thái **Đã triển khai và nghiệm thu với fixture, chờ review**.

- [x] Chạy lại `mvn verify` với `LESSON_DB_TESTS=true`, `PROFILE_DB_TESTS=true`, schema `validate`, không seed: 36 test đạt, 0 bỏ qua, 0 lỗi. Lần chạy trong sandbox không kết nối được PostgreSQL; chạy lại với quyền kết nối local đã đạt.
- [x] Chạy lại `node --test src/test/js/dictation-player.test.cjs`: 3/3 đạt, gồm biên ba đoạn, nghe lại/chuyển nhanh, Play gốc tiếp tục sau tạm dừng và các trạng thái lỗi player.
- [x] Deploy WAR mới trên Tomcat riêng cổng 18082; `python src/test/scripts/pra01-integration.py http://localhost:18082/english-web` đạt: JSP/DTO, CSRF, nhập sai, gợi ý, từ chối request cũ, ba đoạn và làm lại. Smoke test xác nhận `/lessons` và `/practice-demo` cùng hoạt động sau merge.
- [x] Kiểm tra lại trên trình duyệt: phát ba đoạn tới thông báo cuối đoạn, nghe lại đoạn 1 và bấm nghe lại nhanh ở đoạn 3; mở toàn bộ đoạn 1 giữ nguyên đoạn; mở từng từ đến từ cuối đoạn 2 giữ nguyên đoạn; chuyển bằng **Đoạn tiếp theo**; hoàn tất đoạn cuối và làm lại. Viewport mobile 390 × 844 px hiển thị các nút/tiến độ, không tràn ngang và phát được sau khi làm lại.

**Tích hợp với PRA-03/PRA-04** · Màn luyện thật dùng bố cục ba cột trên desktop và xếp dọc trên mobile. Có thanh tua đồng bộ với đoạn SRT, danh sách đoạn cuộn riêng, tốc độ phát theo video và phím tắt tự gán lưu trong trình duyệt. Video dừng ở cuối đoạn kể cả khi phát sau khi tua, hoặc khi đoạn vừa được chấm hoàn thành. Phím bổ trợ như Ctrl có thể gán riêng và chỉ chạy khi được nhấn/thả một mình. Hộp Cài đặt luyện nghe có công tắc riêng cho tiếng gõ và tiếng hoàn thành đoạn, lưu trên trình duyệt. Tiếng gõ dùng một mẫu phím 60 ms cắt từ bản thu người dùng cung cấp và phát một lần cho mỗi ký tự gõ. Báo hoàn thành dùng file chime người dùng cung cấp. `/practice-demo` vẫn dùng fixture theo session, phục vụ kiểm tra player độc lập.

### Story PRA-02 · Hàm chấm đáp án và đối chiếu từ

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01, QA-01

**Phạm vi**

- Chuẩn hóa từng token theo domain-contract.md, so sánh một từ với từ hiện tại ở server.
- Trả đúng/sai, mặt nạ đã mở, vị trí từ tiếp theo, correctWordCount, revealedWordCount và totalWordCount.
- Từ sai không chuyển vị trí. Nhập đúng tăng điểm một lần; gợi ý WORD mở một từ, SEGMENT mở phần còn lại của đoạn, đều không tăng điểm.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-02-BE | Hàm chấm đáp án và đối chiếu từ. Bàn giao theo checklist bên dưới. | Thành Huy | Hoàn thành | … |

**File liên quan** · service/AnswerGradingService; dto/GradingResult; unit test

**Branch gợi ý** · `feat/pra-02-grading`

**Nghiệm thu story**

- [x] Có test từ đúng/sai/rỗng, nhiều token, khác dấu câu/hoa thường, thử lại, gợi ý một từ và cả đoạn; kiểm tra cursor, mặt nạ và điểm.
- [x] Đếm số từ đúng không vượt tổng số từ.
- [x] Cùng input cho cùng output; không phụ thuộc Servlet hoặc DB.

### Story PRA-03 · Tạo lượt luyện và nạp dữ liệu đoạn

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-03, AUTH-03, DB-02

**Phạm vi**

- Tạo ListeningAttempt gắn user hiện tại và lesson được chọn.
- Trả attempt ID, video ID, thứ tự/timestamp, mặt nạ từ và vị trí đoạn/từ, điểm và số từ dùng gợi ý.
- Không gửi đáp án transcript trong request khởi tạo luyện.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-03-BE | Tạo lượt luyện và nạp dữ liệu đoạn. Bàn giao theo checklist bên dưới. | Anh Quân | Đã merge | #22 |

**File liên quan** · AttemptStartServlet; PracticeService; AttemptDB; SegmentDB; DTO player

**Branch gợi ý** · `feat/pra-03-start-attempt`

**Nghiệm thu story**

- [x] Hai user tạo lượt luyện riêng trên cùng bài.
- [x] User học lại tạo attempt mới; lesson không tồn tại bị từ chối.
- [x] Không thể gửi userId khác để tạo lượt luyện hộ người khác.

### Story PRA-04 · Nộp câu trả lời, chấm và lưu từng đoạn

M1 · MVP luyện nghe · P0 · 8 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-02, PRA-03

**Phạm vi**

- Tự chấm từ hoặc cụm từ khi người học gõ. Gợi ý WORD/SEGMENT áp dụng cho đoạn đang chọn. Server xác nhận quyền sở hữu, kiểm tra segment và vị trí từ của chính đoạn đó.
- Lấy transcript ở server, gọi hàm chấm hoặc mở gợi ý, lưu nguồn mở từng từ và cập nhật tiến độ/thống kê trong transaction.
- Xử lý gửi lại request và hai tab; không cộng dồn số từ hoặc tạo bản ghi trùng.
- Cho tua hoặc chọn đoạn khác khi chưa xong. Khi cả đoạn đã được xử lý, giữ kết quả và chờ người học bấm **Tiếp theo** để chuyển đoạn và phát ngay từ mốc bắt đầu. Video tự dừng khi tới cuối đoạn mới.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-04-BE | Nộp câu trả lời, chấm và lưu từng đoạn. Bàn giao theo checklist bên dưới. | Anh Quân | Hoàn thành | … |

**File liên quan** · AttemptAnswerServlet; PracticeService; AttemptAnswerDB; AttemptDB; DTO kết quả

**Branch gợi ý** · `feat/pra-04-answer`

**Nghiệm thu story**

- [x] Kết quả chấm và câu trả lời còn sau restart PostgreSQL.
- [x] Gửi segment của bài khác hoặc attempt của user khác bị chặn.
- [x] Nộp lặp cùng vị trí hoặc hai tab không tăng điểm/gợi ý nhiều lần; request cũ nhận trạng thái hiện tại.
- [x] Response có kết quả cần hiển thị sau khi nộp, không tin số điểm client gửi.

**Kiểm thử cập nhật** · 48 test Maven đạt trên PostgreSQL riêng, 8 test JavaScript đạt. Đã thử trên Tomcat việc tự chấm nhiều từ, làm đoạn khác rồi quay lại, CSRF và request lặp. Edge với player mô phỏng đã kiểm tra tô màu từ, bấm Tiếp theo, tua vào vùng trống, tự dừng sau khi tua, Ctrl phát lại không ảnh hưởng Ctrl+C và khôi phục đoạn cũ. Sau restart PostgreSQL thử nghiệm, truy vấn xác nhận vẫn có 4 từ đúng và đáp án của 2 đoạn. Đã thử luồng gõ và tua trên video thật, kiểm tra nút Tiếp theo tự phát trên player mô phỏng, cùng hai công tắc và mẫu âm thanh trên Edge. Luồng mở lại cả lượt từ giao diện thuộc PRA-05.

### Story PRA-05 · Lưu tiến độ và tiếp tục bài đang học

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-01, PRA-04

**Phạm vi**

- Load lại đúng attempt, mở đoạn gần nhất đã lưu, mặt nạ và nguồn của các từ đã mở. Hiển thị đúng các đoạn đã hoàn thành dù người học làm không theo thứ tự.
- Sắp xếp theo position đoạn/từ; giữ mặt nạ với từ chưa mở và nguồn CORRECT/HINT để khôi phục điểm.
- Phân biệt Tiếp tục và Làm lại; chỉ chủ attempt được resume.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-05-FE | Khôi phục trạng thái player. Mở lại đúng đoạn và câu đã gõ, phân biệt nút Tiếp tục với Làm lại. | Thành Huy | Hoàn thành | … |
| PRA-05-BE | Đọc tiến độ và đáp án theo đúng lượt. Đáp ứng các điều kiện phía server trong checklist của story. | Thành Huy | Hoàn thành | … |

**File liên quan** · AttemptResumeServlet; PracticeService; AttemptDB; assets/js/dictation-player.js

**Branch gợi ý** · `feat/pra-05-resume-fe`, `feat/pra-05-resume-be`

**Nghiệm thu story**

- [x] Refresh, đóng/mở lại trình duyệt sau login và quay lại đều tiếp tục đúng bài/đoạn.
- [x] Không mất câu đã lưu hoặc lấy nhầm tiến độ người khác.
- [x] Làm lại tạo lượt mới và giữ kết quả lượt cũ.

### Story PRA-06 · Hoàn thành lượt luyện, kết quả và lịch sử

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-05

**Phạm vi**

- Server kiểm tra toàn bộ từ của mọi đoạn luyện được đã được xử lý. Người học có thể làm các đoạn theo thứ tự bất kỳ. Điểm tính từ số từ tự nhập đúng chia tổng số từ và thời gian học được tính theo hợp đồng.
- Không coi toàn bộ thời gian mở tab là thời gian học; xử lý pause/tab ẩn/timeout theo hợp đồng.
- Hiển thị trang kết quả và danh sách lượt học của user; nộp hoàn thành lặp không đổi kết quả nhiều lần.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-06-FE | Làm trang kết quả và lịch sử. Hiển thị điểm, thời gian và từng lần học lại từ dữ liệu server. | Nhựt Quân | Hoàn Thành | … |
| PRA-06-BE | Chốt kết quả và truy vấn lịch sử. Đáp ứng các điều kiện phía server trong checklist của story. | Nhựt Quân | Hoàn Thành | … |

**File liên quan** · AttemptCompleteServlet; ResultServlet; HistoryServlet; PracticeService; views/practice/

**Branch gợi ý** · `feat/pra-06-results-fe`, `feat/pra-06-results-be`

**Nghiệm thu story**

- [ ] Lịch sử tồn tại sau restart, đúng user và phân biệt các lượt học lại.
- [ ] Không thể tự gửi completed=true hoặc số điểm để hoàn thành giả.
- [ ] Có đầu vào ổn định cho task tính streak/xu; chưa tự cộng thưởng trước khi RULE-01 được chốt.

### Story INT-01 · Tích hợp trọn luồng MVP bằng hai tài khoản

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-06, PRA-01, AUTH-03, LESS-03

**Phạm vi**

- Nối dữ liệu thật từ DB vào player và response chấm bài vào giao diện.
- Chạy từ DB sạch: user A đăng video/SRT, user B tìm bài, luyện ≥3 đoạn, refresh/resume và xem kết quả.
- Học lại tạo lượt mới; sửa các lỗi nối route/DTO/session phát hiện trong luồng.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| INT-01-FE | Nối player với API thật. Gửi đáp án, hiển thị phản hồi và khôi phục màn luyện sau refresh. | Xuân Nhật | Đã kiểm thử local; chờ review | … |
| INT-01-BE | Đối chiếu và sửa hợp đồng API trên dữ liệu thật. Đáp ứng các điều kiện phía server trong checklist của story. | Xuân Nhật | Đã kiểm thử local; chờ review | … |
| INT-01-QA | Chạy kịch bản hai tài khoản trên Tomcat và PostgreSQL, ghi kết quả sau khi khởi động lại. | Xuân Nhật | Đã kiểm thử local; chờ review | … |

**File liên quan** · UI/Servlet/Service/DAO của luồng MVP; docs/test-results.md

**Branch gợi ý** · `test/int-01-mvp-fe`, `test/int-01-mvp-be`, `test/int-01-mvp-qa`

**Nghiệm thu story**

- [x] Luồng luyện bài thật chạy trên Tomcat 10.1 + PostgreSQL, dùng lesson/SRT và kết quả từ database; khu vực prototype riêng vẫn còn để tham khảo.
- [x] Có ghi kết quả thử và cách tái hiện, kể cả kiểm tra sau restart.
- [ ] Main có bản MVP chạy được trước khi ưu tiên hiệu ứng pet hoặc chức năng mở rộng. Chờ review, merge và kiểm tra trên main.

**Kiểm thử tích hợp local (02/01/2027)** · Nhánh `feat/int-01`, PostgreSQL 17 database sạch tách riêng, Tomcat 10.1.61; `DB_SCHEMA_ACTION=init`, `DB_SEED_DEMO=false`, thư mục SRT riêng. User A đăng video YouTube và SRT ba đoạn; user B tìm bài theo chủ đề/trình độ, mở chi tiết và tạo lượt. Nhập sai giữ cursor, nhập đúng từng đoạn, khôi phục tiến độ, hoàn thành và xem điểm 100%; user A không được xem lượt của B; học lại tạo attempt khác. Restart Tomcat với `DB_SCHEMA_ACTION=validate`, đăng nhập lại B: bài đăng, lịch sử và kết quả vẫn còn. Kiểm tra trên Chromium với tài khoản thử bổ sung: nhập đúng đoạn đầu, refresh giữ tiến độ, dùng gợi ý hai đoạn còn lại và kết quả 33,33% (2/6 từ đúng, 4 từ gợi ý). Video kiểm thử và câu SRT chỉ dùng kiểm tra kỹ thuật, không khẳng định lời SRT khớp nội dung video.

**Sửa tích hợp** · Link Luyện nghe dẫn tới thư viện thật để chọn bài; lịch sử trên trang chủ/footer và alias cũ dẫn đến lịch sử thật. Bỏ thẻ bài mẫu và thanh preview khỏi trang chủ. `/practice-demo` vẫn là đường dẫn fixture riêng. `mvn verify` đạt (các test database cần biến môi trường riêng bị bỏ qua); `node --test src/test/js/dictation-player.test.cjs` đạt 9/9. Chưa kết luận hoàn thành trên main.

**Tái hiện thủ công** · Dùng database PostgreSQL sạch riêng và thư mục upload ngoài webroot, đặt `DB_SCHEMA_ACTION=init`, `DB_SEED_DEMO=false`, chạy Tomcat. Đăng ký A và B; A đăng YouTube URL hợp lệ cùng SRT ít nhất 3 đoạn và xem trước trước khi lưu. B đăng nhập, vào Thư viện, lọc và mở bài A; bấm bắt đầu, nhập từng đoạn và thử refresh giữa lượt; hoàn thành, xem điểm/lịch sử rồi luyện lại. Dừng Tomcat, chạy lại với `DB_SCHEMA_ACTION=validate`, đăng nhập B và kiểm tra lại bài, lịch sử, kết quả. Với database đã có dữ liệu, áp dụng migration PRA-06 trước khi chạy bản này.

## Epic 5 · Ôn từ và duy trì thói quen học

### Story RULE-01 · Chốt luật streak, khiên, xu, pet và lịch ôn

M2 · Hoàn thiện chức năng · P1 · 3 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01

**Phạm vi**

- Nhóm quyết định mục tiêu ngày và cách xác nhận học hợp lệ.
- Xác nhận mốc nhận khiên dự kiến 7 ngày thực học, kho tối đa 2, bộ đếm khi kho đầy và xử lý ngày nghỉ liên tiếp.
- Chọn luật pet khi mất streak giữa hai bản bàn giao: reset level/XP hay chỉ trạng thái; chọn mức xu/XP.
- Chốt khoảng ôn từ theo reviewLevel và cách xử lý câu trả lời sai.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| RULE-01-DESIGN | Chốt luật streak, khiên, xu, pet và lịch ôn. Bàn giao theo checklist bên dưới. | Nhựt Quân | Có bản nháp 0.1, chờ nhóm review | … |

**File liên quan** · docs/business-rules.md; bộ ví dụ kỳ vọng

**Branch gợi ý** · `docs/rule-01-gamification`

**Nghiệm thu story**

- [ ] Có bảng luật và ví dụ cho cùng ngày, ngày kế tiếp, nghỉ nhiều ngày, 0/1/2 khiên và gửi lại request.
- [ ] Điểm chưa thống nhất được ghi rõ, không giấu giả định trong code.
- [ ] Cả nhóm review trước khi nhận task phụ thuộc.

Giữ phạm vi vừa phải: chưa làm shop thức ăn, like, ranking, nhiều transcript hoặc tự tải phụ đề.

### Story VOC-01 · Lưu và quản lý thẻ từ vựng cá nhân

M2 · Hoàn thiện chức năng · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-04, DB-02, UI-01

**Phạm vi**

- Lưu từ/cụm từ, nghĩa và câu ngữ cảnh từ đoạn vừa luyện.
- Hiển thị danh sách thẻ của user, sửa/xóa thẻ và kiểm tra đầu vào.
- User ID luôn lấy từ session; không cần thêm danh sách VocabularyCard vào User.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| VOC-01-FE | Làm form và danh sách thẻ từ. Lưu từ từ câu vừa nghe, sửa nghĩa và xác nhận xóa trên danh sách cá nhân. | Nhựt Quân | Đã triển khai local, chờ kiểm thử tích hợp/review | … |
| VOC-01-BE | Lưu và quản lý thẻ theo chủ sở hữu. Đáp ứng các điều kiện phía server trong checklist của story. | Nhựt Quân | Đã triển khai local, chờ kiểm thử tích hợp/review | … |

**File liên quan** · VocabularyServlet; VocabularyService; VocabularyDB; views/vocabulary/

**Branch gợi ý** · `feat/voc-01-cards-fe`, `feat/voc-01-cards-be`

**Nghiệm thu story**

- [ ] Từ vựng lưu thật và chỉ chủ thẻ đọc/sửa/xóa được qua route cá nhân.
- [ ] Hai user lưu cùng từ vẫn có thẻ riêng.
- [ ] Nội dung nhập chứa ký tự HTML được hiển thị an toàn.

### Story VOC-02 · Ôn thẻ từ đến hạn

M2 · Hoàn thiện chức năng · P1 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · VOC-01, RULE-01

**Phạm vi**

- Lấy thẻ đến hạn theo nextReviewDate và ngày học Việt Nam.
- Sau thao tác ôn, cập nhật reviewLevel và lịch tiếp theo đúng quy tắc RULE-01.
- Xử lý danh sách trống, thao tác lặp và quyền sở hữu.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| VOC-02-FE | Dựng màn ôn thẻ. Hiển thị thẻ đến hạn, gửi phản hồi và báo khi đã ôn hết. | Thành Huy | Đang làm | … |
| VOC-02-BE | Tính lịch ôn và cập nhật thẻ. Đáp ứng các điều kiện phía server trong checklist của story. | Thành Huy | Đang làm | … |

**File liên quan** · VocabularyReviewServlet; VocabularyService; VocabularyDB; views/vocabulary/review.jsp

**Branch gợi ý** · `feat/voc-02-review-fe`, `feat/voc-02-review-be`

**Nghiệm thu story**

- [ ] Đúng ngày thì thẻ xuất hiện, chưa đến hạn không lẫn vào danh sách cần ôn.
- [ ] Lịch ôn tồn tại sau restart.
- [ ] Có ca kiểm tra đúng/sai, đổi ngày và user khác truy cập thẻ.

### Story GAM-01 · Tính ngày học và duy trì streak

M2 · Hoàn thiện chức năng · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · RULE-01, PRA-06

**Phạm vi**

- Tính ngày theo Asia/Ho_Chi_Minh, dùng Clock có thể thay trong test.
- Cập nhật currentStreak, longestStreak, lastStudyDate, lastProcessedDate theo luật nhóm.
- Dùng transaction/khóa cần thiết để hai tab hoặc nhiều bài trong ngày không cộng nhiều ngày.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| GAM-01-BE | Tính ngày học và duy trì streak. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · StudyStreakService; StudyStreakDB; tích hợp hoàn thành attempt

**Branch gợi ý** · `feat/gam-01-streak`

**Nghiệm thu story**

- [ ] Test cùng ngày, ngày tiếp theo, khoảng nghỉ và giao ngày theo giờ Việt Nam.
- [ ] Xử lý lại cùng sự kiện không tăng streak lần nữa.
- [ ] Ngày được bảo vệ bởi khiên giữ nguyên số ngày thực học theo luật đã chốt; phối hợp GAM-02.

### Story GAM-02 · Cấp và tiêu hao khiên bảo vệ streak

M2 · Hoàn thiện chức năng · P1 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · GAM-01

**Phạm vi**

- Cấp khiên theo mốc nhóm đã xác nhận, giới hạn tồn kho 2.
- Xử lý ngày bỏ học, nhiều ngày chưa đăng nhập và cập nhật daysTowardNextShield/lastProcessedDate.
- Thực hiện cùng transaction với streak; không trừ hoặc cấp hai lần cho cùng ngày.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| GAM-02-BE | Cấp và tiêu hao khiên bảo vệ streak. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · StudyStreakService; StudyStreakDB; test ngày học/ngày nghỉ

**Branch gợi ý** · `feat/gam-02-shields`

**Nghiệm thu story**

- [ ] Có ca 0/1/2 khiên, đạt mốc khi kho đầy, nghỉ liên tiếp và xử lý lại cùng ngày.
- [ ] Kho không âm hoặc vượt 2; chuỗi đúng khi hết khiên.
- [ ] Không tự đổi mốc 7 ngày hoặc quy tắc bộ đếm sau khi nhóm đã chốt.

### Story GAM-03 · Thưởng xu, XP và hiển thị pet

M2 · Hoàn thiện chức năng · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · RULE-01, GAM-02

**Phạm vi**

- Thưởng xu/XP và cập nhật level/evolutionStage theo bảng luật.
- Hiển thị số xu và pet của user; áp dụng luật mất streak đã thống nhất.
- Dùng transaction và dấu xử lý/sự kiện hoàn thành để chống nhận thưởng lặp.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| GAM-03-FE | Hiển thị pet và phần thưởng. Hiện xu, XP, cấp và ngoại hình theo trạng thái server trả về. | … | Chưa nhận | … |
| GAM-03-BE | Tính thưởng xu và XP một lần. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · RewardService; PetService; PetDB; UserDB; views/pet/

**Branch gợi ý** · `feat/gam-03-pet-coins-fe`, `feat/gam-03-pet-coins-be`

**Nghiệm thu story**

- [ ] Nộp lại hoặc mở hai tab không nhận thưởng hai lần.
- [ ] Level, XP và coins tồn tại sau restart; không âm.
- [ ] User không tự gửi coins/XP để sửa số dư.
- [ ] Không thêm shop, thức ăn hoặc tiến hóa phức tạp ngoài luật nhóm.

### Bàn giao RULE-01 và VOC-01 (02/01/2027) — Nhựt Quân

- **RULE-01:** thêm `docs/business-rules.md` phiên bản `0.1-draft`. Tài liệu có bảng quy tắc, ví dụ cùng ngày/ngày kế tiếp/nghỉ 1–3 ngày với 0/1/2 khiên, bộ đếm khi kho đầy, request gửi lại, đề xuất xu/XP/pet và lịch ôn. Những nội dung chưa có trong CORE-01 được ghi rõ là đề xuất chờ nhóm duyệt; chưa thêm code GAM-01/02/03 hoặc VOC-02.
- **VOC-01-BE:** thêm `VocabularyServlet`, `VocabularyService`, `VocabularyDB`, DTO. User ID luôn lấy từ `currentUserId`; truy vấn đọc/sửa/xóa lọc theo `userId`; cập nhật/xóa khóa thẻ trong transaction; nguồn câu và từ lấy từ segment của attempt thuộc user, chỉ được dùng khi toàn bộ token đã được lưu trong `AttemptAnswer`.
- **VOC-01-FE:** thêm trang danh sách, form lưu từ/cụm từ từ đoạn đã luyện, sửa nghĩa và xác nhận xóa; thay link prototype bằng route `/vocabulary`; thêm nút lưu vào màn luyện nghe khi segment hoàn tất. JSP dùng `c:out`/`fn:escapeXml`; có kiểm tra cụm từ liên tiếp trong transcript.
- Không thêm quan hệ/danh sách `VocabularyCard` vào `User`, không thay đổi schema và không trao xu/XP/streak. Thẻ mới ở `reviewLevel = 0`, `nextReviewDate = null`; lịch ôn chờ VOC-02 sau khi RULE-01 được duyệt.
- Thêm `docs/voc-01-test-checklist.md` và `VocabularyTextRulesTest`. Bộ test JavaScript hiện có chạy đạt 9/9. Chưa chạy `mvn verify` hoặc test JPA/PostgreSQL/Tomcat trong môi trường tạo file vì không có lệnh Maven; các ca tích hợp hai user/ownership/CSRF vẫn cần chạy theo checklist.

## Epic 6 · Quản trị website

### Story ADM-01 · Quản trị danh sách tài khoản

M2 · Hoàn thiện chức năng · P1 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · AUTH-03, AUTH-04

**Phạm vi**

- Hiển thị danh sách tài khoản, vai trò và thông tin cần quản trị; không lộ passwordHash.
- Thực hiện thay đổi tài khoản/vai trò trong phạm vi quyền nhóm chốt.
- Chuẩn bị cách tạo tài khoản admin ban đầu mà không commit mật khẩu thật.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| ADM-01-FE | Làm bảng quản trị tài khoản. Liệt kê tài khoản, gửi thay đổi và hiển thị phản hồi của server. | … | Chưa nhận | … |
| ADM-01-BE | Kiểm quyền và xử lý quản trị tài khoản. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · AdminUserServlet; AdminService; UserDB; views/admin/users.jsp

**Branch gợi ý** · `feat/adm-01-users-fe`, `feat/adm-01-users-be`

**Nghiệm thu story**

- [ ] Chỉ admin truy cập và thực hiện được thao tác quản trị.
- [ ] User thường gọi trực tiếp endpoint vẫn bị chặn.
- [ ] Thao tác không xóa dây chuyền dữ liệu lịch sử hoặc cho user tự nâng quyền.

### Story ADM-02 · Trang quản trị bài nghe cộng đồng

M2 · Hoàn thiện chức năng · P1 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-04, AUTH-03

**Phạm vi**

- Hiển thị bài đăng của mọi user và thông tin người đăng.
- Cho admin quản lý bài qua quyền đã có ở LessonService; tránh viết thêm một bộ nghiệp vụ khác.
- Đăng bài của admin vẫn dùng cùng loại Lesson và cùng luồng SRT.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| ADM-02-FE | Làm bảng quản trị bài nghe. Hiện bài của mọi người cùng tác giả và các thao tác quản trị. | … | Chưa nhận | … |
| ADM-02-BE | Kết nối route quản trị với LessonService. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · AdminLessonServlet; views/admin/lessons.jsp; tái sử dụng LessonService

**Branch gợi ý** · `feat/adm-02-lessons-fe`, `feat/adm-02-lessons-be`

**Nghiệm thu story**

- [ ] Admin quản lý bài của user trong phạm vi cho phép.
- [ ] User không xem/đổi được dữ liệu qua route admin.
- [ ] Không phát sinh PublicLesson, PersonalLesson hoặc quy trình duyệt bài chưa được yêu cầu.

## Epic 7 · Kiểm thử và bàn giao

### Story QA-02 · Kiểm tra quyền, dữ liệu đầu vào và request lặp

M3 · Kiểm thử và bàn giao · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · INT-01, LESS-04, VOC-01, GAM-03, ADM-02

**Phạm vi**

- Thử đổi userId/attemptId/lessonId/cardId, user thường gọi admin, thiếu CSRF và nội dung chứa HTML/SQL.
- Thử gửi lặp, hai tab đồng thời, rollback khi một bước ghi dữ liệu lỗi và vượt giới hạn file.
- Kiểm tra không lộ từ chưa mở trong transcript hoặc secret trong HTML/log.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| QA-02-QA | Kiểm tra quyền, dữ liệu đầu vào và request lặp. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · test tự động thích hợp; docs/test-results.md; các file có lỗi

**Branch gợi ý** · `test/qa-02-access-data`

**Nghiệm thu story**

- [ ] Mỗi ca có expected/actual và link lỗi hoặc PR sửa.
- [ ] Không còn lỗi cho phép truy cập dữ liệu người khác, nhận thưởng lặp hoặc tạo dữ liệu một phần.
- [ ] Các lỗi cần bảo vệ lâu dài có test phù hợp, không chỉ tick checklist.

### Story QA-03 · Kiểm tra giao diện và các tình huống học bị gián đoạn

M3 · Kiểm thử và bàn giao · P1 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · INT-01, VOC-02, GAM-03, ADM-02

**Phạm vi**

- Thử desktop/mobile, thông báo lỗi, form trống/dữ liệu dài và danh sách chưa có dữ liệu.
- Thử video bị chặn nhúng, mất kết nối, chuyển đoạn nhanh, refresh, logout khi đang luyện và session hết hạn.
- Rà tiếng Việt, URL theo context và khả năng tiếp tục bài.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| QA-03-QA | Kiểm tra giao diện và các tình huống học bị gián đoạn. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · JSP/CSS/JS liên quan; docs/test-results.md

**Branch gợi ý** · `test/qa-03-ui-playback`

**Nghiệm thu story**

- [ ] Luồng chính không bị kẹt hoặc mất dữ liệu đã lưu.
- [ ] Lỗi có thông báo rõ, không hiện stack trace hoặc trang thành công giả.
- [ ] Có danh sách trình duyệt/kích thước đã thử và lỗi còn lại nếu có.

### Story OPS-02 · Triển khai URL demo với PostgreSQL

M3 · Kiểm thử và bàn giao · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · OPS-01, INT-01, QA-02, QA-03

**Phạm vi**

- Dùng bản WAR đã chạy local, triển khai Tomcat 10.1 và PostgreSQL lên dịch vụ nhóm thống nhất; Render là phương án tham khảo trước đó.
- Cấu hình biến môi trường/port, chạy schema có kiểm soát và giữ file upload qua redeploy nếu còn cần file gốc.
- Ghi hướng dẫn deploy, khôi phục DB và kiểm tra log; không đưa secret vào Git.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| OPS-02-OPS | Triển khai URL demo với PostgreSQL. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · Dockerfile và cấu hình triển khai nếu dùng Render; README.md; biến môi trường

**Branch gợi ý** · `deploy/ops-02-demo`

**Nghiệm thu story**

- [ ] URL demo chạy trọn luồng hai user đăng bài/luyện/resume/kết quả trên dữ liệu thật.
- [ ] Redeploy không làm mất dữ liệu cần giữ.
- [ ] Người khác trong nhóm làm theo tài liệu được và biết cách xem lỗi triển khai.

Task này chỉ là phân công; file kế hoạch không tự tạo dịch vụ, mua gói hoặc triển khai thay nhóm.

### Story DOC-01 · Cập nhật UML, ERD và báo cáo kỹ thuật

M3 · Kiểm thử và bàn giao · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · INT-01, VOC-02, GAM-03, ADM-02

**Phạm vi**

- Cập nhật class diagram 7 lớp theo code; ERD theo schema thực tế, gồm bảng chi tiết answers.
- Giải thích PK/FK, 1-1/1-N, User học nhiều Lesson qua Attempt và luồng JSP → Servlet → Service → DAO/JPA → PostgreSQL.
- Viết hướng dẫn chạy, phạm vi đã làm/chưa làm, kết quả kiểm thử và đóng góp từng thành viên.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| DOC-01-DOC | Cập nhật UML, ERD và báo cáo kỹ thuật. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · docs/diagrams/; báo cáo; README.md

**Branch gợi ý** · `docs/doc-01-report`

**Nghiệm thu story**

- [ ] Không còn PublicLesson/PersonalLesson trong mô hình cộng đồng.
- [ ] Diagram đọc rõ, khớp tên field/quan hệ trong code và phân biệt model với bảng dữ liệu.
- [ ] Báo cáo có bằng chứng chức năng chạy thật, không mô tả task chưa làm như đã hoàn thành.

### Story DOC-02 · Chuẩn bị slide, kịch bản demo và bộ bàn giao

M3 · Kiểm thử và bàn giao · P1 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · DOC-01, OPS-02

**Phạm vi**

- Soạn demo từ tài khoản/bài nghe đến luyện, resume, từ vựng và streak/pet.
- Chia lượt trình bày cho 5 người, chuẩn bị câu hỏi về MVC, JPA transaction, quyền và thuật toán chấm.
- Chốt bộ source/WAR/schema/hướng dẫn và phiên bản nộp; diễn tập trước buổi bảo vệ.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| DOC-02-DOC | Chuẩn bị slide, kịch bản demo và bộ bàn giao. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · slide; docs/demo-script.md; hướng dẫn chạy; release notes

**Branch gợi ý** · `docs/doc-02-demo-handoff`

**Nghiệm thu story**

- [ ] Cả nhóm chạy ít nhất một lần toàn bộ kịch bản.
- [ ] Mỗi người giải thích được phần mình nhận và các điểm nối liên quan.
- [ ] Bộ bàn giao mở được, có dữ liệu demo phù hợp và không chứa mật khẩu production.

Một người điều phối tài liệu, tất cả thành viên tự viết/kiểm tra phần mình làm. Nếu nhóm chốt chỉ demo local thì điều chỉnh phụ thuộc OPS-02.
