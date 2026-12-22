# Bảng nhận việc · Website luyện nghe tiếng Anh

Mỗi mục Epic gom một nhóm chức năng. Mỗi Story giữ mã cũ, mô tả đầu ra và tiêu chí nghiệm thu. Mỗi dòng dưới **Task để nhận** là một việc có người nhận, trạng thái và PR riêng. FE phụ trách JSP, CSS và JavaScript. BE phụ trách Servlet, Service, DAO hoặc SQL.

## Epic 1 · Nền tảng phát triển

### Story TEAM-01 · Chuẩn hóa môi trường và cách làm Git cho nhóm

M0 · Nền tảng · P0 · 3 giờ dự kiến cho cả story

**Phụ thuộc** · Nhận ngay

**Phạm vi**

- Một người làm đầu mối kiểm tra Java 17, Maven, Tomcat 10.1 và PostgreSQL của nhóm.
- Mời thành viên vào repo, hướng dẫn clone, tạo branch theo mã task và mở PR.
- Ghi đúng biến DB_URL, DB_USER, DB_PASSWORD; .env.example không tự được Tomcat nạp.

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
| CORE-01-DESIGN | Chốt 7 model và hợp đồng giữa các chức năng. Bàn giao theo checklist bên dưới. |Anh Quân | Đang Làm | … |

**File liên quan** · docs/domain-contract.md; src/main/java/vn/edu/hcmute/englishweb/model/

**Branch gợi ý** · `docs/core-01-contracts`

**Nghiệm thu story**

- [ ] Có tài liệu hợp đồng được nhóm review và các POJO thống nhất tên field/getter/setter.
- [ ] Phân biệt người đăng bài với người học bài; nhiều user học nhiều bài qua nhiều attempt.
- [ ] User không cần field pet/studyStreak/vocabularyCards; các quan hệ vẫn được giữ.
- [ ] Không có luật thưởng hoặc chức năng mới được tự thêm.

Một người điều phối, cần trao đổi với người làm bài nghe, player và DAO. Luật gamification/ôn từ được chốt riêng ở RULE-01.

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
- Soạn cặp transcript và câu trả lời có viết hoa, dấu câu, thiếu/thừa/lặp từ.
- Viết kịch bản hai user cùng học một bài, refresh, học lại và kiểm tra quyền.
- Dùng nội dung tự soạn hoặc có quyền sử dụng; không đưa mật khẩu thật vào fixture.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| QA-01-QA | Chuẩn bị dữ liệu mẫu và checklist kiểm thử. Bàn giao theo checklist bên dưới. | Thành Huy | Hoàn thành | … |

**File liên quan** · src/test/resources/; docs/test-cases.md

**Branch gợi ý** · `test/qa-01-fixtures`

**Nghiệm thu story**

- [ ] Mỗi fixture ghi rõ đầu vào, mục đích và kết quả mong đợi hoặc điểm còn cần nhóm chốt.
- [ ] Có checklist để người làm parser, chấm bài và DAO tái sử dụng.
- [ ] Phân biệt ca sẽ kiểm thử với ca đã chạy; chưa đánh dấu pass khi chức năng chưa tồn tại.

Phù hợp người muốn bắt đầu từ kiểm thử/tài liệu. Kết quả chấm chính thức phải cập nhật theo CORE-01.

### Story DB-01 · Thiết kế và tạo schema PostgreSQL

M0 · Nền tảng · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01

**Phạm vi**

- Tạo users, lessons, listening_segments, listening_attempts, attempt_answers, vocabulary_cards, pets và study_streaks.
- Lesson có created_by; một video có thể xuất hiện trong nhiều bài đăng độc lập.
- Định nghĩa PK/FK, email không trùng khác hoa/thường, thứ tự segment duy nhất trong bài và câu trả lời thuộc đúng lesson của attempt.
- Cho phép user học lại cùng bài; không đặt UNIQUE(user_id, lesson_id) trên attempt.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|-----------|---|
| DB-01-BE | Thiết kế và tạo schema PostgreSQL. Bàn giao theo checklist bên dưới. | Xuân Nhật  | Đang làm  | … |

**File liên quan** · database/001_init.sql; database/README.md; ERD

**Branch gợi ý** · `feat/db-01-schema`

**Nghiệm thu story**

- [ ] SQL chạy được trên PostgreSQL sạch và có hướng dẫn tạo DB/chạy schema.
- [ ] Bảo đảm tối đa một pet/streak mỗi user và shield nằm trong 0..2.
- [ ] Có fixture hai user, một lesson, ≥3 segment để người khác chạy thử; không seed mật khẩu gốc.
- [ ] Ghi rõ Service còn phải kiểm tra những quy tắc DB chưa bảo đảm được.

Một đầu mối giữ schema chung. Sau khi nhóm đã dùng baseline, thêm migration mới thay vì sửa âm thầm SQL cũ.

### Story DB-02 · Cấu hình JDBC và quy ước transaction

M0 · Nền tảng · P0 · 4 giờ dự kiến cho cả story

**Phụ thuộc** · DB-01

**Phạm vi**

- Đọc DB_URL, DB_USER, DB_PASSWORD từ môi trường chạy Tomcat; dùng PostgreSQL JDBC.
- Mỗi thao tác mở Connection riêng; Service truyền cùng Connection cho các DAO trong một transaction.
- Dùng PreparedStatement và try-with-resources; không lưu Connection dùng chung trong Servlet.
- Ghi quy ước UTC cho timestamp và Asia/Ho_Chi_Minh cho ngày streak.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|------------|----------|---|
| DB-02-BE | Cấu hình JDBC và quy ước transaction. Bàn giao theo checklist bên dưới. | Xuân Nhật  | Đang làm | … |

**File liên quan** · config/ hoặc util/ConnectionFactory.java; DAO base nếu cần; README.md

**Branch gợi ý** · `feat/db-02-jdbc`

**Nghiệm thu story**

- [ ] Kết nối được PostgreSQL thật và đọc được fixture.
- [ ] Thử transaction nhiều bước: lỗi ở bước sau phải rollback bước trước.
- [ ] Lỗi kết nối được ghi log phía server, không lộ password/stack trace trên JSP.
- [ ] README có hướng dẫn cấu hình trên máy khác.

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
| OPS-01-OPS | Thêm CI build WAR cho Pull Request. Bàn giao theo checklist bên dưới. |Minh Quân | Đang làm | … |

**File liên quan** · .github/workflows/build.yml; .github/pull_request_template.md

**Branch gợi ý** · `ci/ops-01-build`

**Nghiệm thu story**

- [ ] PR có build thành công và sinh WAR tên thống nhất english-web.war.
- [ ] Một commit cố ý không compile phải làm check fail; sửa lại thì pass.
- [ ] Không đưa thông tin DB production vào workflow hoặc log.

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

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| AUTH-01-FE | Dựng form đăng ký. Hiện lỗi theo trường và điều hướng sau khi đăng ký thành công. | … | Chưa nhận | … |
| AUTH-01-BE | Tạo tài khoản trong một transaction. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · RegisterServlet; AuthService; UserDao/JdbcUserDao; views/auth/register.jsp

**Branch gợi ý** · `feat/auth-01-register-fe`, `feat/auth-01-register-be`

**Nghiệm thu story**

- [ ] Đăng ký thành công lưu dữ liệu thật; DB không chứa mật khẩu gốc.
- [ ] Email trùng khác hoa/thường bị từ chối.
- [ ] Không thể gửi thêm role=ADMIN để nâng quyền.
- [ ] Lỗi giữa transaction không để lại tài khoản hoặc trạng thái con dở dang.

### Story AUTH-02 · Đăng nhập, đăng xuất và session

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · AUTH-01

**Phạm vi**

- Kiểm tra email và password hash, tạo session theo hợp đồng CORE-01.
- Đổi session ID sau login, không lưu password/hash vào session.
- Logout hủy session; thông báo lỗi đăng nhập không tiết lộ dữ liệu nhạy cảm.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| AUTH-02-FE | Làm màn đăng nhập và nút đăng xuất. Hiển thị lỗi đăng nhập và cập nhật thanh điều hướng theo phiên. | … | Chưa nhận | … |
| AUTH-02-BE | Xác thực mật khẩu và quản lý session. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · LoginServlet; LogoutServlet; AuthService; views/auth/login.jsp

**Branch gợi ý** · `feat/auth-02-session-fe`, `feat/auth-02-session-be`

**Nghiệm thu story**

- [ ] Hai trình duyệt/tài khoản có session riêng.
- [ ] Sai mật khẩu không vào được tài khoản; logout xong không truy cập được màn cần login.
- [ ] Refresh không làm đăng nhập lại hoặc tạo session người khác.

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
| AUTH-03-FE | Gửi token từ form và JavaScript. POST gửi đúng token và giao diện báo khi phiên hết hạn. | … | Chưa nhận | … |
| AUTH-03-BE | Viết filter xác thực, quyền và CSRF. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · filter/AuthFilter; filter/AdminFilter; filter/CsrfFilter; form và request JS dùng chung

**Branch gợi ý** · `feat/auth-03-filters-fe`, `feat/auth-03-filters-be`

**Nghiệm thu story**

- [ ] User chưa login và user thường không gọi được API quản trị.
- [ ] Request POST thiếu/sai CSRF token bị từ chối, token hợp lệ vẫn làm việc.
- [ ] Không dùng GET để thay đổi dữ liệu; các form/request liên quan được cập nhật cùng PR.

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
| AUTH-04-FE | Làm màn hồ sơ. Hiển thị thông tin hiện tại, cho sửa họ tên và hiển thị kết quả lưu. | Minh Quân | Đang làm | … |
| AUTH-04-BE | Đọc và cập nhật hồ sơ theo session. Đáp ứng các điều kiện phía server trong checklist của story. | … | Đang làm | … |

**File liên quan** · ProfileServlet; UserService; UserDao; views/profile/

**Branch gợi ý** · `feat/auth-04-profile-fe`, `feat/auth-04-profile-be`

**Nghiệm thu story**

- [ ] Sửa họ tên tồn tại sau khi restart ứng dụng.
- [ ] Thay userId trên request không sửa được hồ sơ người khác.
- [ ] Thông tin nhạy cảm không xuất hiện trong response.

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
| LESS-01-BE | Viết parser URL YouTube và phụ đề SRT. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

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
| LESS-02-FE | Làm form đăng video và xem trước SRT. Hiển thị thứ tự, timestamp, nội dung từng đoạn và lỗi trước khi xác nhận. | … | Chưa nhận | … |
| LESS-02-BE | Kiểm tra file và lưu bài cùng các đoạn. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · LessonCreateServlet; LessonService; LessonDao; SegmentDao; views/lesson/create.jsp

**Branch gợi ý** · `feat/less-02-upload-fe`, `feat/less-02-upload-be`

**Nghiệm thu story**

- [ ] Bài hợp lệ lưu thật, có ≥1 segment đúng thứ tự và chỉ một bộ transcript.
- [ ] File lỗi/không hợp lệ không tạo bài một phần.
- [ ] Không truy cập file đáp án trực tiếp qua URL công khai.
- [ ] User khác thấy bài đã đăng trong thư viện.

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
| LESS-03-FE | Dựng thư viện và trang chi tiết. Lọc theo chủ đề/trình độ, mở bài và hiển thị danh sách trống. | … | Chưa nhận | … |
| LESS-03-BE | Truy vấn thư viện và chi tiết bài. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · LessonListServlet; LessonDetailServlet; LessonDao; views/lesson/

**Branch gợi ý** · `feat/less-03-library-fe`, `feat/less-03-library-be`

**Nghiệm thu story**

- [ ] User thứ hai tìm và mở được bài do user thứ nhất đăng.
- [ ] Lọc trả đúng dữ liệu; không hardcode danh sách mẫu.
- [ ] Không gửi toàn bộ transcript đáp án vào dữ liệu khởi tạo màn luyện.

### Story LESS-04 · Bài của tôi và quyền sửa/xóa bài

M2 · Hoàn thiện chức năng · P1 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-03, AUTH-03

**Phạm vi**

- Danh sách Bài của tôi lọc theo created_by.
- Chỉ chủ bài hoặc admin được sửa/xóa theo hợp đồng CORE-01.
- Bảo toàn lịch sử khi bài đã có attempt; không xóa dây chuyền hoặc đổi đáp án làm sai kết quả cũ.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| LESS-04-FE | Làm màn Bài của tôi. Cho sửa hoặc xác nhận xóa, hiển thị lý do khi bài có lịch sử luyện. | … | Chưa nhận | … |
| LESS-04-BE | Kiểm tra chủ bài và bảo toàn lịch sử. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · MyLessonsServlet; LessonUpdateServlet; LessonDeleteServlet; LessonService; views/lesson/

**Branch gợi ý** · `feat/less-04-my-lessons-fe`, `feat/less-04-my-lessons-be`

**Nghiệm thu story**

- [ ] Sửa/xóa bài mình được khi đúng quy tắc, gọi trực tiếp URL của người khác bị chặn.
- [ ] Có ca kiểm tra bài đã có lượt luyện.
- [ ] Dữ liệu và file upload được xử lý nhất quán, không chỉ ẩn nút phía giao diện.

## Epic 4 · Luyện nghe và lưu kết quả

### Story PRA-01 · Player nghe và phát lại từng đoạn

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01, UI-01, QA-01

**Phạm vi**

- Nhúng video bằng YouTube IFrame Player API; nhận video ID và timestamp từ DTO.
- Phát từ startSeconds, dừng ở endSeconds, nghe lại và chuyển đoạn đúng trạng thái.
- Xử lý video không nhúng được, tải lỗi và player chưa sẵn sàng.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-01-FE | Player nghe và phát lại từng đoạn. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · views/practice/; assets/js/dictation-player.js

**Branch gợi ý** · `feat/pra-01-player`

**Nghiệm thu story**

- [ ] Ít nhất 3 đoạn phát/nghe lại đúng khoảng thời gian.
- [ ] Bấm nhanh/chuyển đoạn không để video tiếp tục ở đoạn cũ.
- [ ] Có thông báo rõ khi video không khả dụng.
- [ ] Có thể làm với fixture trước khi nối dữ liệu thật ở INT-01.

### Story PRA-02 · Hàm chấm đáp án và đối chiếu từ

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · CORE-01, QA-01

**Phạm vi**

- Thực hiện chuẩn so sánh đã chốt, xử lý hoa/thường, dấu câu, khoảng trắng và thứ tự từ.
- Trả kết quả đúng/sai, phần cần sửa, correctWordCount và totalWordCount.
- Xử lý từ thiếu/thừa/lặp để không chấm lệch toàn bộ phần sau một từ thiếu.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-02-BE | Hàm chấm đáp án và đối chiếu từ. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · service/AnswerGradingService; dto/GradingResult; unit test

**Branch gợi ý** · `feat/pra-02-grading`

**Nghiệm thu story**

- [ ] Có test câu đúng, rỗng, sai một từ, thiếu/thừa/lặp từ và khác dấu câu/hoa thường.
- [ ] Đếm số từ đúng không vượt tổng số từ.
- [ ] Cùng input cho cùng output; không phụ thuộc Servlet hoặc DB.

### Story PRA-03 · Tạo lượt luyện và nạp dữ liệu đoạn

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · LESS-03, AUTH-03, DB-02

**Phạm vi**

- Tạo ListeningAttempt gắn user hiện tại và lesson được chọn.
- Trả attempt ID, video ID, thứ tự/timestamp đoạn và tiến độ cần thiết cho player.
- Không gửi đáp án transcript trong request khởi tạo luyện.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-03-BE | Tạo lượt luyện và nạp dữ liệu đoạn. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · AttemptStartServlet; PracticeService; AttemptDao; SegmentDao; DTO player

**Branch gợi ý** · `feat/pra-03-start-attempt`

**Nghiệm thu story**

- [ ] Hai user tạo lượt luyện riêng trên cùng bài.
- [ ] User học lại tạo attempt mới; lesson không tồn tại bị từ chối.
- [ ] Không thể gửi userId khác để tạo lượt luyện hộ người khác.

### Story PRA-04 · Nộp câu trả lời, chấm và lưu từng đoạn

M1 · MVP luyện nghe · P0 · 8 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-02, PRA-03

**Phạm vi**

- Nhận câu trả lời cho một segment; xác nhận attempt thuộc user và segment thuộc lesson của attempt.
- Lấy transcript ở server, gọi hàm chấm, lưu đáp án và cập nhật tiến độ/thống kê trong transaction.
- Xử lý gửi lại request và hai tab; không cộng dồn số từ hoặc tạo bản ghi trùng.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-04-BE | Nộp câu trả lời, chấm và lưu từng đoạn. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

**File liên quan** · AttemptAnswerServlet; PracticeService; AttemptAnswerDao; AttemptDao; DTO kết quả

**Branch gợi ý** · `feat/pra-04-answer`

**Nghiệm thu story**

- [ ] Kết quả chấm và câu trả lời còn sau restart.
- [ ] Gửi segment của bài khác hoặc attempt của user khác bị chặn.
- [ ] Nộp lặp cùng đoạn không tăng tổng điểm nhiều lần.
- [ ] Response có kết quả cần hiển thị sau khi nộp, không tin số điểm client gửi.

### Story PRA-05 · Lưu tiến độ và tiếp tục bài đang học

M1 · MVP luyện nghe · P0 · 5 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-01, PRA-04

**Phạm vi**

- Load lại đúng attempt, đoạn đang học và các câu đã trả lời.
- Sắp xếp đáp án theo position, giữ chỗ trống cho đoạn chưa làm để không lệch index.
- Phân biệt Tiếp tục và Làm lại; chỉ chủ attempt được resume.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-05-FE | Khôi phục trạng thái player. Mở lại đúng đoạn và câu đã gõ, phân biệt nút Tiếp tục với Làm lại. | … | Chưa nhận | … |
| PRA-05-BE | Đọc tiến độ và đáp án theo đúng lượt. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · AttemptResumeServlet; PracticeService; AttemptDao; assets/js/dictation-player.js

**Branch gợi ý** · `feat/pra-05-resume-fe`, `feat/pra-05-resume-be`

**Nghiệm thu story**

- [ ] Refresh, đóng/mở lại trình duyệt sau login và quay lại đều tiếp tục đúng bài/đoạn.
- [ ] Không mất câu đã lưu hoặc lấy nhầm tiến độ người khác.
- [ ] Làm lại tạo lượt mới và giữ kết quả lượt cũ.

### Story PRA-06 · Hoàn thành lượt luyện, kết quả và lịch sử

M1 · MVP luyện nghe · P0 · 6 giờ dự kiến cho cả story

**Phụ thuộc** · PRA-05

**Phạm vi**

- Server kiểm tra điều kiện hoàn thành, tính tổng đúng/tổng từ và thời gian học hợp lệ.
- Không coi toàn bộ thời gian mở tab là thời gian học; xử lý pause/tab ẩn/timeout theo hợp đồng.
- Hiển thị trang kết quả và danh sách lượt học của user; nộp hoàn thành lặp không đổi kết quả nhiều lần.

**Task để nhận**

| Mã task | Việc bàn giao | Người nhận | Trạng thái | PR |
|---|---|---|---|---|
| PRA-06-FE | Làm trang kết quả và lịch sử. Hiển thị điểm, thời gian và từng lần học lại từ dữ liệu server. | … | Chưa nhận | … |
| PRA-06-BE | Chốt kết quả và truy vấn lịch sử. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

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
| INT-01-FE | Nối player với API thật. Gửi đáp án, hiển thị phản hồi và khôi phục màn luyện sau refresh. | … | Chưa nhận | … |
| INT-01-BE | Đối chiếu và sửa hợp đồng API trên dữ liệu thật. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |
| INT-01-QA | Chạy kịch bản hai tài khoản trên Tomcat và PostgreSQL, ghi kết quả sau khi khởi động lại. | … | Chưa nhận | … |

**File liên quan** · UI/Servlet/Service/DAO của luồng MVP; docs/test-results.md

**Branch gợi ý** · `test/int-01-mvp-fe`, `test/int-01-mvp-be`, `test/int-01-mvp-qa`

**Nghiệm thu story**

- [ ] Luồng hoàn chỉnh chạy trên Tomcat 10.1 + PostgreSQL, không dùng dữ liệu giả ở UI.
- [ ] Có ghi kết quả thử và cách tái hiện, kể cả kiểm tra sau restart.
- [ ] Main có bản MVP chạy được trước khi ưu tiên hiệu ứng pet hoặc chức năng mở rộng.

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
| RULE-01-DESIGN | Chốt luật streak, khiên, xu, pet và lịch ôn. Bàn giao theo checklist bên dưới. | … | Chưa nhận | … |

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
| VOC-01-FE | Làm form và danh sách thẻ từ. Lưu từ từ câu vừa nghe, sửa nghĩa và xác nhận xóa trên danh sách cá nhân. | … | Chưa nhận | … |
| VOC-01-BE | Lưu và quản lý thẻ theo chủ sở hữu. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · VocabularyServlet; VocabularyService; VocabularyDao; views/vocabulary/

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
| VOC-02-FE | Dựng màn ôn thẻ. Hiển thị thẻ đến hạn, gửi phản hồi và báo khi đã ôn hết. | … | Chưa nhận | … |
| VOC-02-BE | Tính lịch ôn và cập nhật thẻ. Đáp ứng các điều kiện phía server trong checklist của story. | … | Chưa nhận | … |

**File liên quan** · VocabularyReviewServlet; VocabularyService; VocabularyDao; views/vocabulary/review.jsp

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

**File liên quan** · StudyStreakService; StudyStreakDao; tích hợp hoàn thành attempt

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

**File liên quan** · StudyStreakService; StudyStreakDao; test ngày học/ngày nghỉ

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

**File liên quan** · RewardService; PetService; PetDao; UserDao; views/pet/

**Branch gợi ý** · `feat/gam-03-pet-coins-fe`, `feat/gam-03-pet-coins-be`

**Nghiệm thu story**

- [ ] Nộp lại hoặc mở hai tab không nhận thưởng hai lần.
- [ ] Level, XP và coins tồn tại sau restart; không âm.
- [ ] User không tự gửi coins/XP để sửa số dư.
- [ ] Không thêm shop, thức ăn hoặc tiến hóa phức tạp ngoài luật nhóm.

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

**File liên quan** · AdminUserServlet; AdminService; UserDao; views/admin/users.jsp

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
- Thử gửi lặp, hai tab đồng thời, rollback khi một bước SQL lỗi và vượt giới hạn file.
- Kiểm tra không lộ transcript trước khi nộp hoặc secret trong HTML/log.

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
- Giải thích PK/FK, 1-1/1-N, User học nhiều Lesson qua Attempt và luồng JSP → Servlet → Service → DAO → PostgreSQL.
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
- Chia lượt trình bày cho 5 người, chuẩn bị câu hỏi về MVC, JDBC transaction, quyền và thuật toán chấm.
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


---

## Nhật ký cập nhật · UI-01-FE — Dựng layout JSP và CSS dùng chung

**Người phụ trách:** Nhựt Quân
**Story:** UI-01 · M0 · Nền tảng · P0
**Branch:** `feat/ui-01-layout`
**Trạng thái:** Đã cập nhật giao diện và tài liệu; chờ build/deploy JSP trên IntelliJ/Tomcat để nghiệm thu runtime.

### Nội dung đã thực hiện

- Đọc README dự án, README_UI-01 và toàn bộ worklog để bám đúng sản phẩm Listening & Dictation và các nhóm màn hình AUTH, LESS, PRA, VOC, GAM, ADM.
- Rà soát lại luồng sản phẩm: mỗi Lesson gồm một video YouTube và một file SRT; SRT được chia theo timestamp; người học nghe từng đoạn, nhập câu trả lời, server đối chiếu, lưu tiến độ và hiển thị kết quả/lịch sử.
- Chỉnh trang chủ theo hướng catalogue học nghe: mô tả đúng chức năng, thông tin cấu trúc Lesson, mức trình độ CEFR, bài nghe mẫu, quy trình luyện và liên kết đến khu vực cá nhân.
- Chỉnh header/navigation/footer dùng chung; rút gọn thanh điều hướng và gom menu preview thành nhóm tài khoản, bài nghe cộng đồng, luyện nghe, học tập cá nhân và quản trị.
- Đảm bảo mọi prototype luôn ở trạng thái khách; không giả lập session đăng nhập hoặc thao tác đăng xuất.
- Chỉnh lesson card theo bố cục catalogue, bỏ waveform/đồ họa giả; hiển thị chủ đề, level, thời lượng, mô tả và người đăng.
- Cập nhật `form-field.tag` có label, required, help/error, disabled/readonly và `aria-describedby`; giữ button, alert, lesson card là component tái sử dụng.
- Viết lại CSS theo design token và nhóm component; responsive desktop/tablet/mobile; sử dụng font stack hệ thống, không tải font/CDN hoặc ảnh stock.
- Giữ 15 màn hình preview theo các Story AUTH/LESS/PRA/VOC/GAM/ADM để nhóm review tổng thể; không coi prototype là nghiệp vụ đã hoàn thành.
- Không thay đổi luật nghiệp vụ chưa chốt ở RULE-01; không thêm like, ranking, shop, pet food, nhiều transcript, auto subtitle hoặc luồng duyệt bài.

### Đã kiểm tra

- Cấu trúc UTF-8, JSP directives và meta charset.
- Không có Java scriptlet hoặc SQL trong JSP.
- CSS/JS và link nội bộ dùng `c:url`; các prototype route nằm trong whitelist `UiPreviewServlet`.
- Kiểm tra cú pháp JavaScript bằng `node --check`; parse CSS và xác nhận không có lỗi cú pháp.
- Kiểm tra tĩnh route whitelist có đủ 15 màn hình, các view JSP tương ứng tồn tại và link tài nguyên dùng `c:url`.
- Rà soát các nhánh xử lý menu mobile trong mã: mở/đóng bằng nút, đóng khi chọn liên kết, bằng Escape, click ngoài và resize. Chưa chạy kiểm tra tương tác trình duyệt trong môi trường hiện tại.
- Rà soát các breakpoint responsive trong CSS; cần xác nhận trực quan trên trình duyệt ở 320, 360, 390, 430, 520, 768, 1024, 1366 và 1600 px trên máy chạy IntelliJ.
- Giữ nguyên `pom.xml`, `web.xml`, schema/database, SRT fixtures và nội dung QA-01.

### Lưu ý

- Các màn hình ngoài trang chủ là prototype dữ liệu mẫu; chưa thay thế AUTH/LESS/PRA/VOC/GAM/ADM.
- Transcript chuẩn không được hiển thị ở màn luyện; server sẽ chịu trách nhiệm đối chiếu khi tích hợp PRA.
- AUTH-04 chỉ cho sửa họ tên trong nghiệp vụ thật; prototype khóa form đến khi backend sẵn sàng, email/role chỉ đọc; user ID lấy từ session ở backend.
- Admin preview không có kiểm tra role. RULE-01 chưa chốt nên streak/coins/XP/pet/review schedule để trạng thái chờ; chỉ ghi nhận max shield = 2 theo CORE-01.
- Môi trường dựng hiện tại không cho Chromium mở trang (`ERR_BLOCKED_BY_ADMINISTRATOR`) và không có Maven/Tomcat; do đó chưa xác nhận giao diện bằng browser, chưa build Maven và chưa compile JSP. Cần chạy `mvn clean package`, deploy Tomcat 10.1 với context `/english-web`, mở đủ 15 route preview và kiểm tra Network/Console trên IntelliJ trước khi đánh dấu UI-01 hoàn thành.
- `assets/css/app.css` là stylesheet chung; người chỉnh sửa cần báo nhóm và kiểm tra mọi màn hình bị ảnh hưởng.

### Tổng phạm vi màn hình

16 màn hình gồm trang chủ và 15 prototype: đăng nhập, đăng ký, hồ sơ, thư viện, chi tiết bài nghe, đăng bài + SRT, bài của tôi, luyện nghe, kết quả, lịch sử, sổ từ vựng, ôn từ, góc học tập, quản trị tài khoản và quản trị bài nghe.
