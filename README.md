# Giới thiệu đồ án và công nghệ sử dụng

## 1. Đồ án của nhóm là gì?

Nhóm 5 thành viên xây dựng **website học tiếng Anh theo hướng luyện nghe và chép chính tả (Listening & Dictation)**, kết hợp chia sẻ bài nghe trong cộng đồng.

Người học chọn một bài có video YouTube, nghe từng đoạn ngắn rồi nhập lại nội dung mình nghe được. Hệ thống đối chiếu câu trả lời với transcript, hiển thị kết quả và lưu tiến độ để người học có thể tiếp tục hoặc luyện lại.

Điểm chính của đồ án là làm được một luồng học tập thực tế: có tài khoản, có bài nghe, có xử lý đáp án và dữ liệu được lưu vào database.

## 2. Bài nghe cộng đồng hoạt động thế nào?

**Mỗi bài đăng có một video YouTube và một bộ transcript/SRT.** Người dùng và quản trị viên đều có thể đăng bài nghe.

SRT là file phụ đề có nội dung câu và mốc thời gian bắt đầu/kết thúc. Website đọc các mốc này để chia bài nghe thành những đoạn luyện tập. Video được phát qua YouTube Embed/IFrame Player API; nội dung bài và timestamp được lưu trong PostgreSQL.

Ví dụ: một thành viên đăng video “At the café” cùng file SRT. Người khác mở bài, nghe đoạn 00:05–00:09, gõ lại câu nghe được rồi nộp đáp án. Hệ thống chấm đoạn đó và lưu kết quả vào lượt luyện của người học.

Người đăng bài và người học bài là hai vai trò khác nhau trong dữ liệu. Một người có thể đăng nhiều bài, học nhiều bài của người khác và luyện lại cùng một bài nhiều lần.

## 3. Các nhóm chức năng

| Nhóm chức năng | Nội dung |
|---|---|
| Tài khoản | Đăng ký, đăng nhập, đăng xuất và quản lý thông tin cá nhân. |
| Bài nghe cộng đồng | Đăng video kèm SRT, xem thư viện, lọc bài theo chủ đề/trình độ, xem chi tiết và quản lý bài của mình. |
| Luyện nghe và chép chính tả | Phát/nghe lại từng đoạn, nhập đáp án, chấm câu trả lời, lưu tiến độ, tiếp tục bài và xem kết quả/lịch sử. |
| Từ vựng | Lưu từ/cụm từ cùng nghĩa và câu ngữ cảnh; xem lại và ôn tập. |
| Động lực học tập | Theo dõi streak, khiên bảo vệ, xu và pet đồng hành. Số khiên tối đa là 2. |
| Quản trị | Quản lý tài khoản và bài nghe theo quyền của quản trị viên. |

Người dùng quản lý dữ liệu cá nhân và bài do mình đăng; admin quản lý nội dung theo phạm vi được nhóm thống nhất. Các thao tác cần được kiểm tra quyền ở server.

Ưu tiên đầu tiên là hoàn thành luồng: **đăng ký → đăng nhập → đăng bài nghe/SRT → chọn bài → luyện từng đoạn → lưu/tiếp tục → xem kết quả**. Sau đó tích hợp từ vựng, streak, khiên, xu, pet và quản trị.

## 4. Công nghệ sử dụng

| Thành phần | Công nghệ | Vai trò trong đồ án |
|---|---|---|
| Ngôn ngữ backend | **Java 17** | Viết xử lý phía server: tài khoản, bài nghe, chấm đáp án, tiến độ và các quy tắc học tập. |
| Tiếp nhận request | **Jakarta Servlet 6.0** | Nhận yêu cầu từ trình duyệt, đọc dữ liệu gửi lên, gọi Service và trả kết quả hoặc điều hướng sang JSP. |
| Trang giao diện động | **JSP 3.1, EL và JSTL** | Tạo trang HTML có dữ liệu từ server: danh sách bài nghe, hồ sơ, kết quả luyện tập. EL dùng để đọc dữ liệu; JSTL hỗ trợ điều kiện và lặp danh sách. |
| Cấu trúc và trình bày | **HTML và CSS** | Xây dựng nội dung trang, biểu mẫu, bố cục, màu sắc và giao diện phù hợp desktop/mobile. |
| Tương tác trên trình duyệt | **JavaScript** | Điều khiển player, phát lại từng đoạn, gửi câu trả lời và cập nhật kết quả trên màn hình. |
| Phát video | **YouTube Embed / IFrame Player API** | Nhúng video và điều khiển việc phát theo timestamp của đoạn nghe. |
| Truy cập database | **Jakarta Persistence (JPA) + Hibernate** | Ánh xạ Entity Java với bảng PostgreSQL, thực hiện CRUD qua EntityManager và truy vấn JPQL có tham số. PostgreSQL JDBC Driver phục vụ Hibernate ở tầng bên dưới. |
| Cơ sở dữ liệu | **PostgreSQL** | Lưu tài khoản, bài nghe, các đoạn, lượt luyện, đáp án, từ vựng và dữ liệu pet/streak. |
| Server chạy ứng dụng | **Apache Tomcat 10.1.x** | Chạy Servlet, xử lý JSP và phục vụ ứng dụng web cho trình duyệt. |
| Quản lý thư viện và build | **Maven** | Khai báo dependency trong pom.xml, biên dịch, chạy test khi có và đóng gói ứng dụng thành file WAR. |
| Môi trường lập trình | **IntelliJ IDEA** | Viết code, quản lý project Maven, chạy và debug ứng dụng. |
| Quản lý phiên bản | **Git** | Lưu lịch sử thay đổi và làm việc bằng branch trên máy. |
| Kho code và phối hợp nhóm | **GitHub** | Lưu repo chung, nhận code được push lên, review Pull Request và merge vào main. |
| Quản lý công việc | **Notion** | Chia task, tự nhận việc, theo dõi trạng thái, phụ thuộc và tiêu chí hoàn thành. |

Ứng dụng được đóng gói dưới dạng **WAR** rồi triển khai lên Tomcat. Nhóm thống nhất dùng package `jakarta.servlet.*` phù hợp Tomcat 10.1. Thư viện JSTL gồm cả API và implementation trong bản khung đã kiểm tra.

## 5. Các tầng xử lý trong code

Package theo Murach: `business` chứa JavaBean Serializable và Entity JPA, `data` chứa các lớp DAO đặt tên `...DB` dùng EntityManager, `controllers` chứa Servlet, `service` chứa nghiệp vụ, `filter` chứa filter.

Theo yêu cầu môn học, ứng dụng dùng JPA/Hibernate cho truy cập dữ liệu. Xuân Nhật phụ trách DB-01 và DB-02: bổ sung mapping Entity, dependency Maven, persistence.xml, quản lý EntityManager và kiểm chứng schema trên PostgreSQL. Các task khác sử dụng lớp ...DB và hợp đồng chung.

Luồng request chính:

**Trình duyệt → Servlet → Service → DAO/JPA (Hibernate) → PostgreSQL**

Dữ liệu được trả ngược về Servlet. Servlet có thể chuyển sang JSP để tạo trang HTML, hoặc trả dữ liệu cho JavaScript ở những thao tác như nộp đáp án luyện nghe.

| Tầng | Trách nhiệm | Ví dụ |
|---|---|---|
| Giao diện | Hiển thị dữ liệu và nhận thao tác người dùng. | JSP chứa form đăng bài; JavaScript điều khiển video. |
| Servlet / Controller | Tiếp nhận request và điều phối đến Service. | Nhận câu trả lời cho một đoạn nghe. |
| Service | Xử lý nghiệp vụ, quyền sở hữu và transaction. | Kiểm tra lượt luyện thuộc người đang đăng nhập, chấm đáp án rồi yêu cầu lưu kết quả. |
| DAO | Thực hiện CRUD và truy vấn JPQL bằng EntityManager. | Lưu câu trả lời vào bảng chi tiết của lượt luyện. |
| Database | Lưu dữ liệu và bảo đảm các ràng buộc PK/FK/UNIQUE. | Liên kết lượt luyện với tài khoản và bài nghe. |

Servlet, Service và DAO là các phần do nhóm tự viết bằng Java. Ví dụ người học nộp đáp án: JavaScript gửi request → Servlet lấy dữ liệu/session → Service kiểm tra và chấm → DAO lưu vào PostgreSQL → kết quả trả lại màn hình.

## 6. Các lớp nghiệp vụ chính

| Lớp | Đại diện cho dữ liệu gì? |
|---|---|
| User | Tài khoản, vai trò và số xu của người dùng. |
| Lesson | Một bài nghe cộng đồng, video, người đăng và thông tin phân loại. |
| ListeningSegment | Một đoạn nghe có timestamp và transcript dùng để đối chiếu đáp án. |
| ListeningAttempt | Một lần người dùng luyện một bài, gồm tiến độ, câu trả lời và kết quả. |
| VocabularyCard | Một thẻ từ vựng cá nhân và lịch ôn. |
| Pet | Thú cưng đồng hành, level, XP và giai đoạn ngoại hình. |
| StudyStreak | Chuỗi học, số khiên và các ngày đã xử lý. |

## 7. Chạy local với PostgreSQL và Smart Tomcat

Làm theo [hướng dẫn database](database/README.md): tạo database bằng pgAdmin, chọn Java 17/Tomcat 10.1 và cấu hình Smart Tomcat với Deployment directory `src/main/webapp`.

Trong Environment variables của cấu hình Run, thêm:

| Biến | Giá trị local |
|---|---|
| DB_URL | jdbc:postgresql://localhost:5432/english_web_jpa |
| DB_USER | english_web |
| DB_PASSWORD | Mật khẩu PostgreSQL riêng của máy |
| DB_SCHEMA_ACTION | init |
| DB_SEED_DEMO | true |

Chạy Maven Lifecycle **clean → verify**, cấu hình Before launch chạy Maven `process-classes`, rồi Run Smart Tomcat. Mở `/english-web/home`. Khi nâng cấp một database PRA-05 đang có dữ liệu, chạy migration `database/migrations/V20270102__pra06_attempt_results_and_study_time.sql` trước lần Run đầu tiên của PRA-06 (xem [database README](database/README.md)). `.env.example` chỉ là mẫu, không tự được Tomcat nạp.

`init` tạo bảng từ Entity khi schema public trống, validate khi đã có bảng. Demo được nạp bằng JPA vào đủ 9 bảng khi dữ liệu nghiệp vụ còn trống; các lần restart giữ nguyên dữ liệu. Tài khoản/video demo chỉ phục vụ kiểm tra lưu trữ, xem giới hạn và số dòng mẫu trong README database.

DBUtil quản lý EntityManagerFactory và pool. Service dùng Transactions để commit/rollback toàn bộ nghiệp vụ qua cùng EntityManager và đóng manager sau mỗi lần dùng. Môi trường triển khai thật dùng `DB_SCHEMA_ACTION=validate`, `DB_SEED_DEMO=false` cùng quy trình migration đã kiểm tra.


## 8. Lưu đáp án luyện nghe qua AttemptAnswer — quy ước cho PRA

### Nguồn dữ liệu lưu xuống PostgreSQL

**Mọi thao tác ghi đáp án phải đi qua `AttemptAnswer`. `ListeningAttempt` không còn thuộc tính `answers` hoặc hàm `setAnswers(...)`.** Danh sách chuỗi không thể biểu diễn nguồn CORRECT/HINT của từng từ, nên không thể dùng nó để khôi phục đầy đủ tiến độ và tính điểm.

| Thành phần | Vai trò |
|---|---|
| `ListeningAttempt` / `listening_attempts` | User, lesson, vị trí đang luyện và bộ đếm của toàn lượt |
| `AttemptAnswer` / `attempt_answers` | Một dòng cho mỗi cặp `(attempt_id, segment_id)`, cursor và số từ gợi ý trong đoạn |
| `AttemptAnswer.openedWords` / `attempt_answer_words` | Từng từ đã mở: `word_index`, chữ gốc `word_text`, nguồn `CORRECT` hoặc `HINT` |
| `ListeningAttempt.getAnswers()` | Danh sách **chỉ đọc**, dựng từ AttemptAnswer theo position của đoạn; đoạn chưa có đáp án là null |

Ví dụ `getAnswers()` trả `["Good morning.", null, null]`. Sửa list trả về cũng bị từ chối. JPA ánh xạ theo field nên getter này không tạo cột `answers`; Entity cũng không giữ bản sao answers riêng trong bộ nhớ. Nếu cần bean/DTO có setter để nhận dữ liệu request, tạo DTO riêng.

`getSegmentAnswers()` trả danh sách đáp án theo đoạn đã lưu. Service tìm đáp án theo cặp attempt/segment qua `AttemptAnswerDB`; nếu chưa có thì gọi `addSegmentAnswer(segment)` để tạo. Hàm thêm chỉ tạo mới; Service không gọi lại cho đoạn đã có đáp án. PK ghép ở database bảo vệ trùng cặp attempt/segment.

### Luồng Service và DAO thống nhất

1. Servlet lấy userId từ session và dữ liệu request rồi gọi Service.
2. Trong `Transactions.run(...)`, tải attempt của đúng người dùng bằng `AttemptDB.findOwnedForUpdate(...)` với `PESSIMISTIC_WRITE`. Cả nộp từ và gợi ý phải khóa cùng attempt trước khi đọc/ghi tiến độ.
3. Service kiểm tra quyền sở hữu, chưa hoàn thành, segment thuộc lesson. So sánh wordIndex từ request với cursor của AttemptAnswer cho đoạn được chọn; request cũ/hai tab phải trả 409, không mở thêm từ hay cộng điểm.
4. Service lấy transcript và token gốc từ server, chấm theo CORE-01. Nhập sai không gọi `openWord`, không tăng cursor/điểm. Không tin text gốc, CORRECT/HINT hoặc bộ đếm do client gửi.
5. Tìm đáp án qua `AttemptAnswerDB` theo cặp attempt/segment. Nếu chưa có, gọi `addSegmentAnswer(segment)` và `persist` đáp án mới; rồi `openWord` từng từ hợp lệ. Ghi tiến độ/bộ đếm của attempt trong **cùng transaction**.
6. Dựng DTO của đoạn được yêu cầu trước khi transaction đóng. Khi đoạn xong, người học chủ động bấm Tiếp theo. DAO nhận cùng EntityManager; DAO không tự commit.

### Ví dụ phần ghi dữ liệu

Đoạn dưới là phần persistence trong transaction của Service, sau khi Service đã khóa attempt và kiểm tra/chấm dữ liệu ở bước 2–4. `attempt` và `segment` phải là Entity đang managed trong cùng EntityManager; `originalWord` và `source` do server xác định. Đây chưa phải handler đầy đủ cho endpoint PRA.

```java
// em được Transactions.run(...) truyền vào Service và DAO.
AttemptAnswer answer = attemptAnswers.find(em, UUID.fromString(attempt.getId()),
        UUID.fromString(segment.getId()));
if (answer == null) {
    answer = attempt.addSegmentAnswer(segment);
    em.persist(answer);
}

answer.openWord(wordIndex, originalWord, source);

// openWord chỉ cập nhật cursor/số gợi ý của ĐOẠN.
// Service đồng bộ bộ đếm của TOÀN LƯỢT trong cùng transaction.
attempt.setCurrentWordIndex(answer.getCurrentWordIndex());
if (source == AttemptAnswer.Source.CORRECT) {
    attempt.setCorrectWordCount(attempt.getCorrectWordCount() + 1);
} else {
    attempt.setRevealedWordCount(attempt.getRevealedWordCount() + 1);
}

// Service giữ đoạn đang xem khi hoàn thành. PRA-06 chốt kết quả và thời gian học.
// Dựng DTO tại đây khi quan hệ lazy vẫn truy cập được.
List<String> openedText = new ArrayList<>(attempt.getAnswers());
```

Cách mở transaction và lấy attempt để dùng phần ghi trên:

```java
transactions.run(em -> {
    ListeningAttempt attempt = em.find(
            ListeningAttempt.class,
            UUID.fromString(attemptId),
            LockModeType.PESSIMISTIC_WRITE);
    // Service xử lý 404 nếu attempt == null, ownership, vị trí request,
    // chấm từ, gọi DAO ghi như trên, chuyển đoạn và dựng DTO.
    return null;
});
```

- `openWord` yêu cầu vị trí tiếp theo, không cho mở lại cùng từ. Hàm này không tự chấm, không kiểm tra từ khớp transcript hoặc giới hạn tổng từ; Service làm các kiểm tra đó.
- Với HINT SEGMENT, gọi `openWord(..., HINT)` theo thứ tự cho từng từ còn lại của đoạn hiện tại, tăng tổng revealedWordCount đúng số từ mới mở; không thay nguồn/điểm các từ CORRECT trước đó.
- Khi hết từ, Service trả trạng thái hoàn thành của đoạn. Nút Tiếp theo, thanh tua và danh sách đoạn dùng `GET /attempts/segment` để đọc đoạn được chọn. Cursor trên AttemptAnswer giữ vị trí riêng của từng đoạn.
- Entity managed được Hibernate theo dõi thay đổi và ghi khi flush/commit. Không cần merge lại attempt đã managed. Không dùng merge một attempt detached để ghi cả cây đáp án: quan hệ hiện chỉ cascade PERSIST, không cascade MERGE.
- Tải lại attempt trong transaction mới để resume. Đọc `getAnswers()`, `getSegmentAnswers()` và `getOpenedWords()` trong transaction hoặc chuyển sang DTO trước khi EntityManager đóng. Không đưa nguyên Entity/transcript chưa mở ra JSON.
- Lỗi ở bất kỳ bước ghi nào phải đi ra khỏi `Transactions.run(...)` để rollback cả đáp án, từng từ và bộ đếm. Không bắt lỗi rồi tiếp tục commit transaction đó.

### Kiểm chứng cách lưu này

`src/test/java/vn/edu/hcmute/englishweb/data/JpaAcceptanceServlet.java` có ca kiểm tra tạo đáp án trên attempt đã lưu, đọc lại bằng EntityManager mới, bổ sung từ HINT vào đáp án có sẵn, rollback sau flush và đọc lại sau restart. Ca thử cũng kiểm tra danh sách answers được dựng lại từ các dòng đã lưu và không sửa trực tiếp được.

Không cần migration database cho thay đổi này; schema vẫn dùng `attempt_answers` và `attempt_answer_words`. Xem [cách chạy nghiệm thu](database/README.md#7-nghiệm-thu-db-01--db-02-bằng-smart-tomcat).


## 9. PRA-06 — hoàn thành lượt luyện, kết quả và lịch sử

- `POST /attempts/complete` chỉ nhận `attemptId`. Server khóa attempt theo user trong session, đọc `AttemptAnswer`/`attempt_answer_words` của **mọi đoạn có từ luyện được**, xác minh mọi vị trí đã được xử lý và tự tính điểm. Client không được gửi `completed`, số từ đúng, tổng từ hoặc điểm.
- Điểm là `CORRECT / TOTAL × 100`; từ có nguồn `HINT` không được tính. Đoạn được xử lý theo thứ tự bất kỳ; các lần luyện lại cùng bài là các attempt riêng.
- `GET /attempts/result?attemptId=...` chỉ trả trang kết quả cho attempt đã hoàn thành và thuộc user hiện tại. `GET /attempts/history` chỉ liệt kê attempt của user trong session, sắp xếp mới nhất trước; attempt dang dở không hiển thị điểm.
- `POST /attempts/time` chỉ nhận `START`, `HEARTBEAT` hoặc `PAUSE`; số giây và timestamp do server xác định. Client gửi heartbeat mỗi 10 giây khi tab hiển thị/có focus và đang tương tác gần đây (20 giây) hoặc trình phát đang phát; chuyển tab, mất focus hoặc rời trang thì gửi PAUSE. Server chỉ cộng một khoảng heartbeat tối đa 30 giây; khoảng dài hơn bị loại bỏ để tránh tính thời gian treo/timeout.
- Nút hoàn thành chỉ là thao tác UI. Máy chủ vẫn kiểm tra toàn bộ đáp án đã lưu trước khi chốt. Gửi lại request sau khi hoàn thành trả đúng kết quả đã chốt, không cộng thời gian hoặc tính điểm lần nữa.
- PRA-06 chỉ cung cấp `completedAt`, bộ đếm đúng/gợi ý/tổng và `studySeconds` làm đầu vào ổn định cho streak/xu. Không tự cộng xu, XP, pet hay streak trước khi RULE-01 được chốt.

## 10. Epic 3 — Đăng bài nghe cộng đồng (LESS-01 / LESS-02)

Các task Nhựt Quân đảm nhận gồm parser URL YouTube/SRT và luồng đăng bài nghe có preview:

- `GET /lessons/create`: form nhập tiêu đề, URL YouTube, chủ đề, trình độ và file SRT. Route yêu cầu đăng nhập; USER và ADMIN dùng chung.
- `POST /lessons/preview`: server xác thực URL, metadata và SRT UTF-8, sau đó trả JSON các đoạn phụ đề. Preview không ghi database.
- `POST /lessons/create`: chỉ lưu khi dữ liệu khớp preview ticket mới nhất trong session; backend parse lại SRT, lấy `createdBy` từ session và lưu `Lesson` cùng toàn bộ `ListeningSegment` trong một transaction.
- File SRT được lưu bằng tên UUID ở thư mục ngoài web root. Mặc định là `${user.home}/.listenlab/uploads`; có thể đặt `LESSON_UPLOAD_DIR`. Giới hạn là 2 MiB và 2.000 đoạn.
- Navigation, CTA trang chủ, footer và menu preview dẫn đến form nghiệp vụ. URL cũ `/ui-preview?screen=upload` được chuyển hướng sang form thật để không mở nhầm input minh họa bị khóa.

Xem [LESS-01](docs/less-01-parsers.md), [LESS-02](docs/less-02-upload.md), [hướng dẫn IntelliJ PRA-06](README-INTELLIJ-PRA06.md) và [hướng dẫn branch/PR](GITHUB_PR_GUIDE.md). Không thay đổi schema vì Entity `Lesson` và `ListeningSegment` đã có từ Epic 2.

**Giới hạn phạm vi:** LESS-03 (thư viện và chi tiết bài nghe động) do task khác đảm nhận. Phần này lưu bài vào PostgreSQL để LESS-03 sử dụng; việc bài mới xuất hiện trên màn thư viện động cần được tích hợp cùng LESS-03. `durationSeconds` suy ra từ timestamp kết thúc lớn nhất trong SRT và làm tròn lên; parser không kiểm tra video ID có tồn tại hoặc thời lượng thật trên YouTube.
