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

## 7. Cấu hình PostgreSQL cho Tomcat

Làm theo [hướng dẫn database](database/README.md) để tạo database, chạy schema và nạp fixture local. Build bằng `mvn verify` trên Java 17 rồi triển khai `target/english-web.war` vào Tomcat 10.1. Trang khung ở `/english-web/home`.

Tomcat đọc `DB_URL`, `DB_USER`, `DB_PASSWORD` từ môi trường **của tiến trình Tomcat**. `.env.example` liệt kê tên biến. Với IntelliJ hoặc Windows service, cấu hình biến trong môi trường khởi chạy tương ứng rồi restart. Ví dụ PowerShell 7 khi khởi động Tomcat trực tiếp:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/english_web'
$env:DB_USER = 'english_web'
$env:DB_PASSWORD = Read-Host 'Mật khẩu PostgreSQL' -MaskInput
& 'D:\duong-dan-den-tomcat\bin\catalina.bat' run
```

Giữ thông tin đăng nhập ngoài `DB_URL` và Git. Đổi tên DB, cổng và đường dẫn Tomcat theo cấu hình local. Với PostgreSQL từ xa, cấu hình xác thực TLS theo môi trường triển khai.

### Connection và transaction

`ConnectionFactory.open()` cấp connection riêng cho thao tác đọc đơn lẻ. Tầng gọi đóng connection bằng try-with-resources. Với nghiệp vụ nhiều bước, Service gọi `Transactions.run(connection -> ...)` và truyền chính connection đó cho từng DAO. Helper commit khi mọi bước thành công và rollback khi một bước ném lỗi. DAO dùng `PreparedStatement`, bind giá trị qua `?`, đóng statement/result set bằng try-with-resources và để Service quản lý connection. Servlet chỉ gọi Service.

Lỗi mở connection được ghi phía server bằng SQLSTATE hoặc tên biến thiếu. Trang lỗi HTTP 500 trả thông báo tiếng Việt chung. [Hướng dẫn kiểm thử JDBC và quy ước thời gian](database/README.md).

