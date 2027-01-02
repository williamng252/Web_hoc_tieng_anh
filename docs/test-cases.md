# QA-01-QA - Kịch bản kiểm thử

- Người phụ trách: Thành Huy
- Nhánh: `test/qa-01-fixtures`
- Trạng thái: Planned (Đã lập kế hoạch)
- Tài liệu tham chiếu: `docs/domain-contract.md`

## 1. Phạm vi

Chuẩn bị dữ liệu mẫu và kịch bản kiểm thử có thể tái sử dụng cho:

- Phân tích và kiểm tra giới hạn phụ đề SRT.
- Chấm điểm luyện nghe theo từng từ.
- Chức năng Hiện từ và Hiện toàn bộ đoạn.
- Lưu trữ lượt luyện nghe bằng JPA/Hibernate.
- Phiên đăng nhập, phân quyền và kiểm tra dữ liệu API.
- Xử lý giao dịch và yêu cầu đồng thời.

Các quy tắc nghiệp vụ tuân theo tài liệu CORE-01 đã cập nhật. Toàn bộ kịch bản mới được lập kế hoạch, chưa chạy kiểm thử chức năng.

## 2. Kiểm thử bộ phân tích SRT

Thư mục dữ liệu mẫu: `src/test/resources/srt/`

### 2.1. Quy tắc kiểm tra

- File SRT sử dụng UTF-8, hỗ trợ BOM.
- Dung lượng tối đa: 2 MiB (2.097.152 byte).
- Số đoạn tối đa: 2.000.
- Bài học phải có ít nhất một đoạn.
- Vị trí các đoạn bắt đầu từ 0 và liên tục.
- Mốc thời gian phải hữu hạn.
- Thời gian bắt đầu không âm.
- Thời gian kết thúc lớn hơn thời gian bắt đầu và không vượt thời lượng bài học.
- Kiểm tra nội dung và định dạng phụ đề trước khi lưu.

### 2.2. Chi tiết kịch bản

| Mã | File mẫu | Mục đích | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|
| SRT-01 | valid.srt | SRT hợp lệ gồm 3 đoạn | Phân tích được 3 đoạn có vị trí 0, 1, 2 | Planned |
| SRT-02 | empty.srt | File rỗng | Từ chối và báo lỗi kiểm tra dữ liệu | Planned |
| SRT-03 | invalid_timestamp.srt | Sai định dạng thời gian | Từ chối và báo lỗi kiểm tra dữ liệu | Planned |
| SRT-04 | reversed_timestamp.srt | Kết thúc trước khi bắt đầu | Từ chối và báo lỗi kiểm tra dữ liệu | Planned |
| SRT-05 | multiline.srt | Phụ đề nhiều dòng | Phân tích 2 đoạn, không mất nội dung | Planned |
| SRT-06 | with_bom.srt | UTF-8 có BOM | Phân tích thành công 2 đoạn | Planned |
| SRT-07 | max_size.srt | Đúng 2.097.152 byte, 1.000 đoạn | Chấp nhận file hợp lệ tại giới hạn dung lượng | Planned |
| SRT-08 | over_max_size.srt | 2.097.153 byte, 1.000 đoạn | Từ chối do vượt 2 MiB | Planned |
| SRT-09 | max_segments.srt | Đúng 2.000 đoạn, dưới 2 MiB | Chấp nhận tại giới hạn số đoạn | Planned |
| SRT-10 | over_max_segments.srt | 2.001 đoạn, dưới 2 MiB | Từ chối do vượt 2.000 đoạn | Planned |

### 2.3. Thông tin dữ liệu kiểm thử giới hạn

| File mẫu | Dung lượng | Số đoạn | Thời lượng bài học tối thiểu |
|---|---:|---:|---:|
| max_size.srt | 2097152 byte | 1000 | 1999 giây |
| over_max_size.srt | 2097153 byte | 1000 | 1999 giây |
| max_segments.srt | Dưới 2 MiB | 2000 | 3999 giây |
| over_max_segments.srt | Dưới 2 MiB | 2001 | 4001 giây |

Các file kiểm thử dung lượng có ít hơn 2.000 đoạn để cô lập quy tắc dung lượng. Các file kiểm thử số đoạn có dung lượng dưới 2 MiB để cô lập quy tắc số đoạn.

Sử dụng thời lượng bài học đủ lớn để việc kiểm tra thời gian không ảnh hưởng đến kiểm thử giới hạn.

File `.gitattributes` vô hiệu hóa chuyển đổi ký tự xuống dòng cho hai file có dung lượng chính xác nhằm bảo toàn số byte. Sáu file SRT ban đầu được giữ nguyên.

### 2.4. Danh sách kiểm tra bộ phân tích

- [ ] Phân tích mốc thời gian hợp lệ.
- [ ] Bảo toàn nội dung phụ đề.
- [ ] Gán vị trí đoạn liên tục từ 0.
- [ ] Từ chối file rỗng.
- [ ] Từ chối định dạng thời gian sai.
- [ ] Từ chối thời gian âm hoặc không hữu hạn.
- [ ] Từ chối thời gian kết thúc không lớn hơn thời gian bắt đầu.
- [ ] Từ chối thời gian vượt thời lượng bài học.
- [ ] Hỗ trợ phụ đề nhiều dòng.
- [ ] Hỗ trợ UTF-8 có và không có BOM.
- [ ] Chấp nhận file hợp lệ đúng 2 MiB.
- [ ] Từ chối file vượt 2 MiB.
- [ ] Chấp nhận đúng 2.000 đoạn hợp lệ.
- [ ] Từ chối trên 2.000 đoạn.
- [ ] Đảm bảo dữ liệu SRT không hợp lệ không được lưu.

## 3. Kiểm thử chấm điểm

File dữ liệu mẫu: `src/test/resources/grading/grading_cases.json`

### 3.1. Quy tắc chấm điểm đã thống nhất

#### Tách và chuẩn hóa từ

- Tách các từ trong phụ đề theo khoảng trắng.
- Không phân biệt chữ hoa và chữ thường khi so sánh.
- Loại bỏ dấu câu ở hai đầu từ.
- Loại bỏ từ rỗng sau chuẩn hóa.
- Giữ dấu nháy đơn và dấu gạch nối bên trong từ.
- Mỗi câu trả lời chỉ chấp nhận một từ sau chuẩn hóa.
- Từ chối dữ liệu rỗng hoặc chứa nhiều từ.
- Giữ nguyên chữ hoa, chữ thường và dấu câu khi hiển thị từ đã mở.
- Tạo chuỗi dấu sao che từ theo độ dài từ đã chuẩn hóa.

#### Kiểm tra câu trả lời tuần tự

- Chỉ số đoạn và từ ban đầu bằng 0.
- So sánh câu trả lời với từ hiện tại cần nhập.
- Trả lời đúng sẽ mở từ và chuyển vị trí.
- Tăng `correctWordCount` một lần cho mỗi từ đúng.
- Trả lời sai không thay đổi vị trí hoặc điểm.
- Người dùng có thể nhập lại mà không bị trừ điểm.
- Nhập sai rồi sửa đúng vẫn được tính đầy đủ điểm.
- Các từ lặp lại được kiểm tra riêng theo từng vị trí.

#### Chức năng gợi ý

- Chế độ `WORD` mở từ hiện tại, chuyển sang từ tiếp theo và tăng `revealedWordCount` một lần.
- Từ được gợi ý không làm tăng `correctWordCount`.
- Chế độ `SEGMENT` mở tất cả từ còn lại trong đoạn hiện tại.
- Tăng `revealedWordCount` theo số từ mới được mở.
- Giữ nguyên điểm các từ đã tự nhập đúng.
- Không mở nội dung các đoạn tiếp theo.

#### Tiến độ và hoàn thành

- Hoàn thành đoạn chưa phải cuối sẽ chuyển sang đoạn tiếp theo.
- Đoạn mới bắt đầu tại chỉ số từ 0.
- Xử lý hết từ của đoạn cuối giúp lượt luyện đủ điều kiện hoàn thành.
- API hoàn thành không được kết thúc lượt luyện khi còn từ chưa xử lý.
- Gửi yêu cầu hoàn thành nhiều lần không làm thay đổi điểm.
- Yêu cầu có chỉ số đoạn hoặc từ đã cũ trả về HTTP 409 cùng trạng thái hiện tại.
- Yêu cầu trùng lặp không được tăng bộ đếm hai lần.

#### Tính điểm

Công thức phần trăm điểm:

    (correctWordCount / totalWordCount) * 100

- `correctWordCount`: số từ tự nhập đúng.
- `revealedWordCount`: số từ mở bằng gợi ý.
- `totalWordCount`: tổng số từ đã chuẩn hóa của toàn bộ bài học.
- Nhập sai không làm giảm điểm.
- Từ mở bằng gợi ý không đóng góp vào điểm.

Các điều kiện luôn phải thỏa mãn:

    correctWordCount >= 0
    revealedWordCount >= 0
    correctWordCount + revealedWordCount <= totalWordCount

Khi tất cả từ đã được xử lý:

    correctWordCount + revealedWordCount = totalWordCount

### 3.2. Chi tiết kịch bản

| Mã | Kịch bản | Kết quả mong đợi | Trạng thái |
|---|---|---|---|
| GR-01 | Nhập đúng từ hiện tại | Chuyển chỉ số 1 sang 2; số từ đúng thành 2; số từ gợi ý giữ 0 | Planned |
| GR-02 | Nhập sai từ hiện tại | Giữ chỉ số 1, số từ đúng 1 và số từ gợi ý 0 | Planned |
| GR-03 | Nhập lại sau khi sai | Kết quả sai rồi đúng; chỉ số 1 rồi 2; số từ đúng 1 rồi 2 | Planned |
| GR-04 | Không phân biệt hoa thường | Chấp nhận từ viết thường tương ứng từ viết hoa trong phụ đề | Planned |
| GR-05 | Chuẩn hóa dấu câu | Chấp nhận Hello thay cho Hello, và tăng số từ đúng | Planned |
| GR-06 | Khoảng trắng thừa | Chấp nhận một từ đúng có khoảng trắng bao quanh | Planned |
| GR-07 | Dữ liệu nhập rỗng | HTTP 400; giữ vị trí và bộ đếm | Planned |
| GR-08 | Nhập từ không đúng thứ tự | Đánh giá sai; giữ vị trí và điểm | Planned |
| GR-09 | Nhập nhiều từ cùng lúc | HTTP 400; giữ vị trí và bộ đếm | Planned |
| GR-10 | Từ lặp trong phụ đề | Kiểm tra riêng từng từ lặp; số từ đúng thành 3 | Planned |
| GR-11 | Hiện từ không cộng điểm | Chuyển chỉ số sang 2; số từ đúng giữ 1; số từ gợi ý thành 1 | Planned |
| GR-12 | Lặp yêu cầu hiện cùng một từ | Lần đầu mở một từ; yêu cầu cũ trả HTTP 409, không tăng bộ đếm | Planned |
| GR-13 | Hiện toàn bộ đoạn | Mở 3 từ; số từ đúng 0; số từ gợi ý 3; điểm 0% | Planned |
| GR-14 | Hiện đoạn sau khi đã nhập một phần | Giữ 1 từ đúng; mở 2 từ còn lại; điểm khoảng 33,33% | Planned |
| GR-15 | Hoàn thành từ cuối của đoạn chưa phải cuối | Chuyển sang đoạn 1, từ 0; số từ đúng thành 3 | Planned |
| GR-16 | Hoàn thành từ cuối của đoạn cuối | Đúng cả 5 từ; điểm 100%; đủ điều kiện hoàn thành | Planned |
| GR-17 | Hoàn thành không dùng gợi ý | Số từ đúng 3; số từ gợi ý 0; điểm 100% | Planned |
| GR-18 | Hoàn thành có dùng gợi ý | Số từ đúng 2; số từ gợi ý 1; điểm khoảng 66,67% | Planned |
| GR-19 | Giữ dấu nháy đơn bên trong từ | Từ chối dont cho Don't; chấp nhận don't | Planned |
| GR-20 | Giữ dấu gạch nối bên trong từ | Từ chối wellknown cho Well-known; chấp nhận well-known | Planned |
| GR-21 | Dữ liệu chỉ chứa dấu câu | HTTP 400 do từ rỗng sau chuẩn hóa; giữ bộ đếm | Planned |
| GR-22 | Giữ nguyên nội dung hiển thị | Chấp nhận hello! và hiển thị Hello, | Planned |
| GR-23 | Chỉ hiện đoạn hiện tại | Mở 2 từ còn lại; giữ 1 từ đúng; chuyển sang đoạn tiếp theo còn che | Planned |
| GR-24 | Từ chối câu trả lời trùng tại chỉ số cũ | HTTP 409 khi gửi lại; số từ đúng giữ 2 | Planned |
| GR-25 | Tạo dấu sao từ các từ đã chuẩn hóa | Bỏ từ chỉ chứa dấu câu; tạo hai chuỗi che dài 5 ký tự | Planned |
| GR-26 | Tính điểm trên toàn bộ bài học | Đúng 2/5 từ; số từ gợi ý 3; điểm 40% | Planned |

### 3.3. Danh sách kiểm tra chấm điểm

- [ ] Chấp nhận từ hiện tại đúng.
- [ ] Chuyển vị trí sau câu trả lời đúng.
- [ ] Giữ vị trí sau câu trả lời sai.
- [ ] Cộng điểm khi sửa câu trả lời sai thành đúng.
- [ ] Bỏ qua khác biệt hoa thường.
- [ ] Bỏ dấu câu ở hai đầu từ.
- [ ] Chuẩn hóa khoảng trắng bao quanh.
- [ ] Giữ dấu nháy đơn bên trong từ.
- [ ] Giữ dấu gạch nối bên trong từ.
- [ ] Từ chối dữ liệu rỗng.
- [ ] Từ chối dữ liệu chỉ chứa dấu câu.
- [ ] Từ chối dữ liệu nhiều từ.
- [ ] Ngăn trả lời sai thứ tự.
- [ ] Kiểm tra riêng các từ lặp.
- [ ] Giữ nội dung hiển thị gốc.
- [ ] Tạo dấu sao từ từ đã chuẩn hóa.
- [ ] Chuyển vị trí sau gợi ý WORD.
- [ ] Không cộng điểm cho từ gợi ý.
- [ ] Chỉ mở từ còn lại trong chế độ SEGMENT.
- [ ] Giữ điểm đã đạt.
- [ ] Không mở các đoạn sau.
- [ ] Trả HTTP 409 cho yêu cầu cũ.
- [ ] Ngăn tăng điểm và bộ đếm gợi ý trùng lặp.
- [ ] Tự động chuyển sang đoạn tiếp theo.
- [ ] Đặt lại chỉ số từ khi vào đoạn mới.
- [ ] Kiểm tra điều kiện hoàn thành sau từ cuối.
- [ ] Tính điểm theo tổng số từ toàn bài.
- [ ] Kiểm tra bộ đếm không âm và các điều kiện tính điểm.

### 3.4. Quy ước dữ liệu mẫu

JSON mô tả dữ liệu đầu vào, trạng thái ban đầu, thao tác logic và kết quả mong đợi.

- `transcript`: phụ đề gốc của đoạn hiện tại.
- `segments`: danh sách phụ đề theo thứ tự của bài nhiều đoạn.
- `currentSegmentIndex`: vị trí đoạn hiện tại.
- `currentWordIndex`: vị trí từ tiếp theo cần xử lý.
- `correctWordCount`: số từ tự nhập đúng.
- `revealedWordCount`: số từ mở bằng gợi ý.
- `totalWordCount`: tổng số từ chuẩn hóa của toàn bài.
- `action`: thao tác kiểm thử logic.
- `expected`: kết quả hoặc điều kiện mong đợi.
- `maskedWords`: trạng thái hiển thị mong đợi.
- `wordSources`: nguồn mở từ CORRECT hoặc HINT.
- `eligibleForCompletion`: tất cả từ đã được xử lý.
- `scorePercentage`: phần trăm điểm mong đợi.

Nếu không có `segments`, dữ liệu đại diện cho bài học một đoạn sử dụng `transcript`. Nếu không có `currentSegmentIndex`, giá trị ban đầu là 0.

Với dữ liệu bắt đầu ở chỉ số từ khác 0, các từ đã mở trước đó được thể hiện qua bộ đếm ban đầu và mặc định là từ tự nhập đúng nếu không có quy định khác.

Các thao tác tuần tự sử dụng vị trí mới nhất từ máy chủ sau mỗi bước, trừ khi chỉ định rõ `wordIndex` cũ.

Các thao tác logic được hỗ trợ:

- `SUBMIT_WORD`: gửi một từ.
- `SUBMIT_SEQUENCE`: gửi tuần tự nhiều câu trả lời.
- `REVEAL_WORD`: hiện từ.
- `REPEAT_REVEAL_WORD`: lặp yêu cầu hiện từ.
- `REVEAL_SEGMENT`: hiện toàn bộ đoạn.
- `MIXED_SEQUENCE`: chuỗi thao tác kết hợp.
- `INITIALIZE_PLAYER`: khởi tạo trình luyện nghe.

Các tên trên là quy ước dữ liệu mẫu, không phải định nghĩa trường yêu cầu hoặc phản hồi của API.

Khi chuyển giữa các đoạn, `maskedWords` mô tả trạng thái hiển thị của đoạn mới. Phần trăm được biểu diễn đến hai chữ số thập phân khi cần để dễ đọc; so sánh kết quả công thức với sai số số học phù hợp.

## 4. DAO, phiên đăng nhập và phân quyền

### 4.1. Quy ước lưu trữ và API

Tầng dữ liệu sử dụng JPA/Hibernate với PostgreSQL.

- Các lớp DAO sử dụng `EntityManager`.
- Phương thức Service quản lý giao dịch `RESOURCE_LOCAL`.
- Các DAO trong cùng giao dịch dùng chung `EntityManager`.
- Không chia sẻ `EntityManager` giữa các yêu cầu.
- Lưu tiến độ từng từ và nguồn CORRECT/HINT.
- Xác định chủ sở hữu lượt luyện từ phiên đã xác thực.
- Khóa bản ghi lượt luyện khi cập nhật tiến độ đồng thời.
- Giao dịch thất bại phải hoàn tác, không lưu thay đổi dở dang.

Các khóa phiên đăng nhập:

- `currentUserId`
- `currentUserRole`
- `csrfToken`

Các API liên quan:

| Phương thức | Đường dẫn | Dữ liệu yêu cầu chính |
|---|---|---|
| POST | /attempts/start | lessonId |
| GET | /attempts/resume | attemptId |
| POST | /attempts/answer | attemptId, segmentId, wordIndex, answerText |
| POST | /attempts/hint | attemptId, segmentId, wordIndex, mode |
| POST | /attempts/complete | attemptId |
| GET | /attempts/result | attemptId |
| GET | /attempts/history | Phiên đã xác thực |

Chế độ gợi ý phải là WORD hoặc SEGMENT. Các yêu cầu thay đổi trạng thái cần được bảo vệ bằng CSRF.

### 4.2. Chi tiết kịch bản

| Mã | Kịch bản | Các bước kiểm thử | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|
| DAO-01 | Hai người học cùng bài | A và B bắt đầu cùng bài, gửi các từ khác nhau | Lượt luyện, vị trí, điểm và bộ đếm gợi ý độc lập | Planned |
| DAO-02 | Tải lại trang | Nhập đúng một từ, hiện một từ khác rồi tải lại hoặc tiếp tục | Khôi phục chỉ số, dấu sao, từ đã mở và hai bộ đếm | Planned |
| DAO-03 | Luyện lại bài | Hoàn thành bài rồi bắt đầu lại | Tạo lượt luyện mới, không ghi đè kết quả cũ | Planned |
| DAO-04 | Truy cập lượt luyện trái phép | B cố tiếp tục hoặc sửa lượt luyện của A | Từ chối, không tiết lộ hoặc sửa dữ liệu của A | Planned |
| DAO-05 | Gửi yêu cầu trùng lặp | Gửi lại câu trả lời hoặc gợi ý thành công với chỉ số cũ | HTTP 409 cùng trạng thái hiện tại; bộ đếm không đổi | Planned |
| DAO-06 | Hai tab gửi đồng thời | Gửi hai câu trả lời đúng đồng thời cho cùng lượt luyện và vị trí | Chỉ một yêu cầu cập nhật; yêu cầu cũ trả HTTP 409 | Planned |
| DAO-07 | Đoạn không thuộc bài học | Gửi yêu cầu chứa đoạn thuộc bài khác | Từ chối; tiến độ không đổi | Planned |
| DAO-08 | Hoàn thành quá sớm | Gọi complete khi còn từ chưa xử lý | Từ chối hoàn thành lượt luyện | Planned |
| DAO-09 | Hoàn thành nhiều lần | Xử lý hết từ và gọi complete hai lần | Hoàn thành có tính lũy đẳng; điểm và tiến độ không đổi | Planned |
| DAO-10 | Hoàn tác giao dịch | Mô phỏng lỗi lưu trữ khi cập nhật tiến độ | Hoàn tác mọi thay đổi liên quan; không lưu bộ đếm hoặc từ mở dở dang | Planned |
| DAO-11 | Lưu nguồn mở từ | Nhập đúng một từ, hiện từ khác rồi đọc lại lượt luyện từ cơ sở dữ liệu | Khôi phục nguồn CORRECT/HINT và bộ đếm tương ứng | Planned |
| AUTH-01 | Truy cập khi chưa đăng nhập | Mở trang luyện nghe hoặc API được bảo vệ khi chưa đăng nhập | Từ chối hoặc chuyển yêu cầu trang về đăng nhập | Planned |
| AUTH-02 | USER truy cập trang quản trị | Đăng nhập USER rồi yêu cầu trang quản trị | Từ chối truy cập | Planned |
| AUTH-03 | ADMIN truy cập trang quản trị | Đăng nhập ADMIN rồi yêu cầu trang quản trị | Cho phép truy cập được cấp quyền | Planned |
| AUTH-04 | Thiếu hoặc sai mã CSRF | Gửi yêu cầu thay đổi trạng thái với mã thiếu hoặc sai | Từ chối; tiến độ không đổi | Planned |
| AUTH-05 | Lộ phụ đề chưa mở | Kiểm tra phản hồi khởi tạo, tiếp tục và trả lời | Chỉ trả dữ liệu được phép và từ đã mở; không lộ phụ đề chưa mở hoặc passwordHash | Planned |

### 4.3. Danh sách kiểm tra tích hợp

- [ ] Kiểm tra chủ sở hữu lượt luyện.
- [ ] Kiểm tra lượt luyện độc lập giữa các người dùng.
- [ ] Kiểm tra lượt luyện riêng khi học lại.
- [ ] Kiểm tra lưu chỉ số đoạn và từ.
- [ ] Kiểm tra lưu bộ đếm từ đúng và từ gợi ý.
- [ ] Kiểm tra từ đã mở và dấu sao sau tải lại.
- [ ] Kiểm tra lưu nguồn CORRECT/HINT.
- [ ] Kiểm tra đoạn thuộc bài học.
- [ ] Kiểm tra yêu cầu trả lời trùng.
- [ ] Kiểm tra yêu cầu gợi ý trùng.
- [ ] Kiểm tra HTTP 409 cho yêu cầu cũ.
- [ ] Đảm bảo yêu cầu đồng thời không đếm từ hai lần.
- [ ] Kiểm tra hoàn tác giao dịch.
- [ ] Đảm bảo hoàn thành chỉ khi mọi từ đã xử lý.
- [ ] Kiểm tra tính lũy đẳng của yêu cầu hoàn thành.
- [ ] Kiểm tra xử lý phiên đã xác thực.
- [ ] Kiểm tra quyền USER và ADMIN.
- [ ] Kiểm tra bảo vệ CSRF.
- [ ] Đảm bảo không lộ phụ đề chưa mở.
- [ ] Đảm bảo không lộ dữ liệu riêng tư và passwordHash.

## 5. Ghi chú triển khai và thực thi kiểm thử

Các quy tắc chấm điểm, gợi ý, tính điểm, giới hạn SRT, phiên đăng nhập và xử lý đồng thời đã được xác nhận trong tài liệu CORE-01 cập nhật. Không còn quy tắc nghiệp vụ đã thống nhất nào chờ xác nhận trong dữ liệu chấm điểm.

Các chi tiết triển khai sau cần kiểm tra khi thành phần tương ứng sẵn sàng:

- Ánh xạ thực thể DB-01 và cấu trúc bảng `attempt_answers`.
- Cấu hình lưu trữ DB-02 và DBUtil.
- Ánh xạ trường DTO thực tế của Servlet.
- Thông báo lỗi cụ thể và ánh xạ phản hồi lỗi.
- Cách biểu diễn nội dung phụ đề nhiều dòng khi lưu trữ.

Các chi tiết triển khai này không thay đổi quy tắc nghiệp vụ đã thống nhất hoặc hành vi kiểm thử mong đợi. Tên trường dữ liệu mẫu không thay thế quy ước API chính thức.

## 6. Tổng hợp kết quả thực thi kiểm thử

| Nhóm kiểm thử | Tổng số | Đạt | Không đạt | Chưa chạy |
|---|---:|---:|---:|---:|
| Phân tích SRT | 10 | 0 | 0 | 10 |
| Chấm điểm | 26 | 0 | 0 | 26 |
| DAO và phân quyền | 16 | 0 | 0 | 16 |
| Tổng cộng | 52 | 0 | 0 | 52 |

Kiểm tra tính hợp lệ của dữ liệu mẫu không phải là chạy kiểm thử chức năng. Chỉ cập nhật bảng kết quả sau khi chạy kiểm thử trên các thành phần đã triển khai.

## 7. Lưu ý

- Nội dung phụ đề mẫu do nhóm tự tạo.
- Chỉ sử dụng tài khoản kiểm thử giả định.
- Không đưa mật khẩu thật hoặc thông tin cá nhân vào dữ liệu mẫu.
- Không commit thông tin đăng nhập cơ sở dữ liệu.
- Giữ nguyên sáu file SRT ban đầu.
- Bảo toàn dung lượng chính xác của các file kiểm thử giới hạn dung lượng.
- Đồng bộ mã kịch bản chấm điểm với tài liệu này.
- Không đánh dấu kiểm thử đạt trước khi thực thi.
- Tuân theo tài liệu nghiệp vụ CORE-01 mới nhất.


## LESS-01 / LESS-02 — Parser và đăng bài cộng đồng

Các ca parser, validate metadata, upload storage và preview ticket có JUnit trong `src/test/java`. Luồng giao diện + PostgreSQL cần kiểm tra thủ công theo `INTELLIJ_SETUP_EPIC3.md`: một bài hợp lệ tạo một Lesson và đúng số ListeningSegment; SRT/URL lỗi hoặc request không có preview ticket không tạo dữ liệu; `created_by` phải bằng user trong session.


### PRA-06 — Hoàn thành, kết quả và lịch sử

| Mã | Kịch bản | Kết quả mong đợi |
|---|---|---|
| PRA06-01 | Hoàn thành khi còn từ chưa mở ở một đoạn bất kỳ | HTTP 409; attempt chưa completed; điểm/thời gian không chốt |
| PRA06-02 | Xử lý các đoạn theo thứ tự bất kỳ rồi hoàn thành | Server xác minh toàn bộ segment và chốt một kết quả |
| PRA06-03 | Gửi `completed=true` hoặc `score` từ trình duyệt | Không có API field tương ứng; server chỉ nhận attemptId và tính lại từ DB |
| PRA06-04 | Mở từ bằng gợi ý | Tiến độ tăng, nhưng từ đó không được tính vào correctWordCount |
| PRA06-05 | Hoàn thành cùng attempt nhiều lần | Cùng một kết quả đã chốt; không cộng lại thời gian/điểm |
| PRA06-06 | User khác truy vấn attempt/result/history | Không đọc được attempt của user khác |
| PRA06-07 | Học lại cùng lesson | Có attemptId mới và một dòng lịch sử riêng |
| PRA06-08 | Restart ứng dụng sau khi hoàn thành | Result và history vẫn đọc từ PostgreSQL |
| PRA06-09 | Tab hidden/blur hoặc pagehide | Client gửi PAUSE; server đóng active interval |
| PRA06-10 | Heartbeat cách nhau quá 30 giây | Khoảng im lặng bị loại khỏi studySeconds |
| PRA06-11 | Đang hoạt động và heartbeat hợp lệ | Server cộng khoảng giữa hai timestamp server, không dùng số giây client gửi |
| PRA06-12 | Kiểm tra thưởng sau PRA-06 | Không tự cộng xu/XP/streak trước khi RULE-01 được chốt |
