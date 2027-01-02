# RULE-01 — Luật streak, khiên, xu, pet và lịch ôn từ

- Story: `RULE-01`
- Người phụ trách bản nháp: Nhựt Quân
- Phiên bản tài liệu: `0.1-draft`
- Ngày soạn: 02/01/2027
- Trạng thái: **ĐỀ XUẤT CHỜ NHÓM REVIEW — CHƯA PHẢI LUẬT ĐÃ ĐƯỢC PHÊ DUYỆT**
- Phạm vi: chốt đầu vào cho `GAM-01`, `GAM-02`, `GAM-03` và `VOC-02`; chưa triển khai tính streak, cấp khiên, thưởng xu/XP hoặc thao tác ôn thẻ.

> Tài liệu CORE-01/domain-contract đã xác định ngày học dùng `Asia/Ho_Chi_Minh`, thời gian học do server ghi nhận, kho khiên tối đa là 2 và PRA-06 chưa tự thưởng. Các con số/luật còn lại dưới đây là phương án đề xuất để nhóm thảo luận; không được xem là quyết định của cả nhóm cho đến khi điền bảng xác nhận ở cuối tài liệu.

## 1. Những điều đã có trong hợp đồng và những điều còn phải quyết định

| Nội dung | Đã có trong hợp đồng hiện tại | Đề xuất trong bản nháp này | Trạng thái |
|---|---|---|---|
| Múi giờ ngày học | `Asia/Ho_Chi_Minh` | Giữ nguyên; không lấy ngày từ trình duyệt | Đã thống nhất ở CORE-01 |
| Nguồn thời gian học | `studySeconds` do heartbeat server ghi nhận; bỏ khoảng heartbeat quá 30 giây | Cộng thời gian hợp lệ từ các attempt trong cùng ngày địa phương | Cần nhóm duyệt quy tắc đạt mục tiêu |
| Mốc khiên | Dự kiến 7 ngày thực học | Mỗi 7 ngày hợp lệ nhận 1 khiên nếu kho còn chỗ | Cần nhóm xác nhận |
| Sức chứa khiên | Tối đa 2 | Không vượt 2; khi đầy thì tạm dừng bộ đếm tiến tới khiên mới | Cần nhóm xác nhận |
| Streak khi nghỉ | Chưa chốt | Mỗi ngày nghỉ liên tiếp tiêu hao 1 khiên; hết khiên thì streak bị ngắt | Cần nhóm xác nhận |
| Mất streak và pet | Chưa chốt; `Pet` hiện có `level`, `xp`, `evolutionStage`, chưa có cột `status` | Không reset tiến trình pet; chỉ đổi trạng thái hiển thị được suy ra từ streak | Cần nhóm xác nhận |
| Xu và XP | Chưa chốt; `User.coins` và `Pet.xp` do server quản lý | 5 xu và 10 XP cho mỗi ngày học hợp lệ, tối đa một lần/ngày | Cần nhóm xác nhận |
| Lịch ôn | Chưa chốt | Khoảng 1, 3, 7, 14, 30 ngày theo cấp 0–4 | Cần nhóm xác nhận |

## 2. Định nghĩa ngày học hợp lệ (đề xuất)

Một ngày địa phương được đánh dấu là **ngày học hợp lệ** khi đồng thời thỏa mãn:

1. Tổng `studySeconds` được server ghi nhận của user trong ngày đó đạt ít nhất **600 giây (10 phút)**. Có thể cộng dồn từ nhiều attempt; không lấy số giây do client tự gửi.
2. Trong ngày có ít nhất một attempt hoàn thành **ít nhất một segment**. Attempt hoàn thành toàn bài không phải điều kiện bắt buộc; điều kiện này tránh tính thời gian mở trang nhưng không luyện từ nào.
3. Chỉ tính theo ngày `Asia/Ho_Chi_Minh`. Mọi phép cộng dồn dùng mốc thời gian lưu từ server và chuyển sang ngày địa phương ở tầng nghiệp vụ.

Ví dụ: user có 4 phút hợp lệ ở attempt A và 6 phút hợp lệ ở attempt B trong cùng ngày, đồng thời đã mở hết ít nhất một segment, thì ngày đó đạt mục tiêu. Nếu chỉ có 10 phút nhưng chưa hoàn thành segment nào, đề xuất chưa tính là ngày học hợp lệ.

**Cần nhóm xác nhận:** mục tiêu 10 phút và điều kiện hoàn thành một segment. CORE-01 không quy định các ngưỡng này; đây là đề xuất để có một tiêu chí kiểm tra được.

## 3. Quy tắc streak và ngày nghỉ (đề xuất)

- Một user chỉ tăng streak tối đa một lần trong một ngày địa phương.
- Ngày học hợp lệ đầu tiên của user chưa có lịch sử sẽ đặt `currentStreak = 1` và `longestStreak = max(longestStreak, 1)`.
- Nếu ngày học hợp lệ kế tiếp liền sau ngày học hợp lệ trước đó, tăng `currentStreak` thêm 1.
- Nhiều attempt trong cùng ngày vẫn chỉ tạo một ngày streak.
- Khi xử lý ngày trở lại, server lần lượt xét từng ngày lịch chưa được xử lý giữa `lastProcessedDate` và hôm nay. Mỗi ngày không đạt mục tiêu tiêu hao tối đa một khiên. Nếu không còn khiên để bảo vệ một ngày nghỉ, streak được đặt về 0. Ngày học hợp lệ hôm nay sau khi streak đã bị ngắt bắt đầu streak mới bằng 1.
- Ngày được khiên bảo vệ không được tính là ngày thực học, không cộng `daysTowardNextShield`, không cấp xu/XP; khiên chỉ giữ streak không bị ngắt.
- `longestStreak` chỉ tăng khi có ngày học hợp lệ và không giảm khi streak hiện tại bị ngắt.

### Ví dụ streak theo ngày

Giả sử trạng thái đầu ngày 02/01/2027 là `currentStreak = 5`, `lastStudyDate = 01/01/2027`, `lastProcessedDate = 01/01/2027`, và user đạt mục tiêu ngày 02/01:

| Tình huống | Kết quả đề xuất | Lý do |
|---|---|---|
| Học hợp lệ ngày 02/01; gửi lại request cùng ngày | Streak vẫn là 6; không tăng lần hai | Một ngày địa phương chỉ ghi nhận một lần |
| Học hợp lệ liên tiếp ngày 02/01 rồi 03/01 | Ngày 02/01 tăng lên 6; ngày 03/01 tăng lên 7 | Hai ngày học thực tế liên tiếp |
| Nghỉ 01 ngày (02/01), trở lại học 03/01, có 0 khiên | Ngày nghỉ làm streak cũ bị ngắt; ngày 03/01 bắt đầu streak = 1 | Không có khiên bảo vệ |
| Nghỉ 01 ngày, trở lại 03/01, có 1 khiên | Tiêu hao 1 khiên; streak cũ được giữ, ngày 03/01 tăng streak từ 5 lên 6 | Một khiên bảo vệ một ngày nghỉ |
| Nghỉ 01 ngày, trở lại 03/01, có 2 khiên | Tiêu hao 1 khiên; streak tăng từ 5 lên 6; còn 1 khiên | Chỉ dùng số khiên cần thiết |
| Nghỉ liên tiếp 02 ngày (02–03/01), trở lại 04/01, có 0 khiên | Streak cũ bị ngắt; ngày 04/01 bắt đầu bằng 1 | Không bảo vệ được ngày nghỉ đầu tiên |
| Nghỉ liên tiếp 02 ngày, trở lại 04/01, có 1 khiên | Khiên bảo vệ ngày nghỉ đầu tiên; ngày nghỉ thứ hai làm streak ngắt; ngày 04/01 bắt đầu bằng 1 | Cần một khiên cho mỗi ngày nghỉ |
| Nghỉ liên tiếp 02 ngày, trở lại 04/01, có 2 khiên | Tiêu hao 2 khiên; streak cũ được giữ; ngày 04/01 tăng streak từ 5 lên 6 | Đủ khiên bảo vệ cả hai ngày |
| Nghỉ liên tiếp 03 ngày (02–04/01), trở lại 05/01, có 0/1/2 khiên | Cả ba trường hợp đều bắt đầu lại bằng 1; số khiên còn lại bằng 0 | Kho tối đa 2 nên không bảo vệ được 3 ngày nghỉ |

## 4. Quy tắc khiên (đề xuất)

- Mỗi **7 ngày học hợp lệ thực tế** tích lũy nhận 1 khiên nếu kho chưa đầy.
- Khi nhận khiên, đặt `daysTowardNextShield = 0`; `shieldCount` không được vượt quá 2.
- Ngày được khiên bảo vệ không được tính vào 7 ngày thực học.
- Khi `shieldCount = 2`, bộ đếm **tạm dừng tại giá trị hiện có (0–6)**; ngày học tiếp theo không làm tăng bộ đếm. Khi user tiêu hao khiên và kho còn chỗ, bộ đếm tiếp tục tăng từ giá trị đã lưu. Cách này giữ tiến độ một phần nhưng không tích lũy quá 7 khi kho đang đầy.
- Nếu streak bị ngắt do thiếu khiên, đề xuất đặt `daysTowardNextShield = 0`; nếu streak được bảo vệ hoàn toàn, giữ bộ đếm đã có.
- Nếu bộ đếm đạt 7 trong lúc kho còn 1 khiên, thêm khiên thứ hai và đặt bộ đếm về 0. Không lưu trạng thái `daysTowardNextShield = 7` khi kho đã đầy.

### Ví dụ bộ đếm khiên

| Trạng thái trước ngày học hợp lệ | Kết quả đề xuất |
|---|---|
| 0 khiên, bộ đếm 6 | Nhận 1 khiên; bộ đếm về 0 |
| 1 khiên, bộ đếm 6 | Nhận khiên thứ hai; bộ đếm về 0 |
| 2 khiên, bộ đếm 3 | Vẫn có 2 khiên; bộ đếm giữ ở 3, không tăng |
| 2 khiên, đã học thêm 5 ngày | Vẫn có 2 khiên; bộ đếm vẫn giữ ở 3 |
| Sau đó tiêu hao 1 khiên, kho còn 1; học hợp lệ ngày tiếp theo | Bộ đếm tăng từ 3 lên 4 |

## 5. Quy tắc gửi lại request và đồng thời (đề xuất)

- Một ngày hợp lệ được định danh theo cặp `(userId, localStudyDate)`; dữ liệu xử lý ngày phải nằm trong transaction khóa bản ghi `StudyStreak` của user.
- `lastProcessedDate` là mốc ngày lịch cuối cùng đã được xét, bao gồm ngày nghỉ được bảo vệ hoặc ngày làm streak bị ngắt. Không xử lý lại ngày đã qua mốc này.
- Gửi lại request, mở hai tab hoặc hoàn thành nhiều attempt trong cùng ngày không được tăng streak, cấp khiên, xu hoặc XP lần thứ hai.
- Nếu request đầu tiên chưa đạt mục tiêu, request tiếp theo trong cùng ngày vẫn có thể làm tổng thời gian đạt ngưỡng; chỉ tại thời điểm đạt đủ điều kiện mới ghi nhận ngày đó. Sau khi ngày đã được ghi nhận, các request sau là no-op đối với phần thưởng và streak.
- Khi xử lý bù nhiều ngày, phải xử lý theo thứ tự ngày tăng dần; không chỉ lấy ngày hiện tại để trừ một khiên duy nhất.

## 6. Xu, XP và pet (đề xuất)

| Sự kiện | Thay đổi đề xuất | Ghi chú |
|---|---:|---|
| Một ngày học hợp lệ | `User.coins + 5` | Chỉ một lần cho mỗi user/ngày |
| Một ngày học hợp lệ | `Pet.xp + 10` | Chỉ một lần cho mỗi user/ngày |
| Đủ 100 XP | Tăng 1 level, trừ 100 XP và giữ phần dư | Đề xuất; cần nhóm xác nhận cách lưu XP là XP dư hay tổng XP |
| Mất streak | Không trừ coins, không reset level/XP/evolutionStage | Tránh phạt hai lần sau khi user đã mất streak |
| Trạng thái pet khi streak = 0 | Chỉ đổi trạng thái/biểu cảm hiển thị theo streak; không ghi thêm cột status ở bản này | Entity `Pet` hiện chưa có thuộc tính status; có thể suy ra ở DTO/view |

**Chưa đề xuất** thưởng thêm theo số ngày streak, theo điểm bài luyện hoặc theo số từ đúng. Những hệ số này dễ làm tăng phạm vi và chưa được Epic 5 yêu cầu chi tiết. Ngưỡng tiến hóa `evolutionStage` cũng cần nhóm chốt riêng trước khi GAM-03 triển khai.

## 7. Lịch ôn từ theo reviewLevel (đề xuất)

Đề xuất dùng `reviewLevel` trong khoảng 0–4 và tính ngày theo `Asia/Ho_Chi_Minh`:

| reviewLevel hiện tại | Nếu trả lời đúng | reviewLevel sau khi đúng | Khoảng đến lần ôn tiếp theo |
|---:|---|---:|---:|
| 0 | Tăng một cấp | 1 | 3 ngày |
| 1 | Tăng một cấp | 2 | 7 ngày |
| 2 | Tăng một cấp | 3 | 14 ngày |
| 3 | Tăng một cấp | 4 | 30 ngày |
| 4 | Giữ nguyên cấp tối đa | 4 | 30 ngày |

- Khi tạo thẻ mới: đặt `reviewLevel = 0`; đề xuất `nextReviewDate = ngày địa phương kế tiếp` để thẻ xuất hiện ở lần ôn đầu tiên sau một ngày.
- Trả lời đúng: tăng `reviewLevel` tối đa đến 4, sau đó tính `nextReviewDate` từ ngày ôn hiện tại cộng khoảng của cấp mới.
- Trả lời sai: đặt lại `reviewLevel = 0`, đặt `nextReviewDate` vào ngày địa phương kế tiếp; không cộng XP/xu từ riêng thao tác sai và không ảnh hưởng streak.
- Không cho một thẻ được ôn lặp trong cùng một request làm tăng cấp nhiều lần; cập nhật thẻ theo chủ sở hữu và transaction.

**Lưu ý triển khai hiện tại:** VOC-01 chỉ lưu `reviewLevel = 0`, `nextReviewDate = null`; chưa tự tạo lịch ôn khi RULE-01 còn chờ duyệt. VOC-02 mới thực hiện ngày đến hạn và cập nhật lịch theo bảng đã được nhóm phê duyệt.

## 8. Ví dụ xử lý câu trả lời sai/đúng

Giả sử thẻ đang ở `reviewLevel = 2` và được ôn vào ngày 10/01/2027:

| Kết quả | reviewLevel sau thao tác | nextReviewDate đề xuất |
|---|---:|---|
| Trả lời đúng | 3 | 24/01/2027 (sau 14 ngày) |
| Trả lời sai | 0 | 11/01/2027 (ngày kế tiếp) |
| Gửi lại request sai cùng mã thao tác | Giữ nguyên kết quả đã xử lý | Không cập nhật lần hai |

## 9. Các điểm bắt buộc nhóm xác nhận trước khi GAM/VOC-02 phụ thuộc

| Mã | Câu hỏi cần nhóm quyết định | Đề xuất hiện tại | Người xác nhận / ngày |
|---|---|---|---|
| R1 | Mục tiêu ngày là bao nhiêu phút? Có cần hoàn thành segment không? | 10 phút server-counted + mở hết ít nhất 1 segment | Chưa xác nhận |
| R2 | Khi nghỉ, một khiên bảo vệ một ngày lịch hay một ngày học? | Một ngày lịch không đạt mục tiêu | Chưa xác nhận |
| R3 | Khi kho đầy, bộ đếm khiên xử lý thế nào? | Tạm dừng ở 0–6, giữ tiến độ một phần | Chưa xác nhận |
| R4 | Nếu streak mất, pet reset XP/level hay chỉ đổi trạng thái? | Giữ XP/level/evolution; đổi trạng thái hiển thị | Chưa xác nhận |
| R5 | Mức thưởng cơ bản? | 5 xu + 10 XP/ngày hợp lệ | Chưa xác nhận |
| R6 | Ngưỡng lên level / tiến hóa pet? | 100 XP lên 1 level; evolutionStage để nhóm chốt | Chưa xác nhận |
| R7 | Khoảng ôn 0–4? | 1 / 3 / 7 / 14 / 30 ngày | Chưa xác nhận |
| R8 | Trả lời sai? | Về level 0, ôn lại ngày kế tiếp | Chưa xác nhận |

Không triển khai các quy tắc trong cột “Đề xuất hiện tại” vào GAM/VOC-02 cho đến khi nhóm review và ghi nhận quyết định. Khi chốt, cập nhật trạng thái tài liệu lên `Approved`, ghi người xác nhận, ngày và thay đổi so với bản đề xuất.

## 10. Ranh giới phạm vi

Tài liệu này không triển khai shop thức ăn, like, ranking, nhiều transcript, tải phụ đề tự động, phần thưởng theo điểm hoặc tiến hóa pet phức tạp. Không thêm thuộc tính vào `User`, `Pet`, `StudyStreak` chỉ để biến đề xuất thành code trước khi nhóm duyệt.
