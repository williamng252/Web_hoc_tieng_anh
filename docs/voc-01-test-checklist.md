# VOC-01 — Checklist kiểm thử thẻ từ vựng cá nhân

- Phạm vi: `VocabularyServlet`, `VocabularyService`, `VocabularyDB`, `views/vocabulary/` và liên kết từ màn luyện nghe.
- Trạng thái: checklist bàn giao; cần chạy trên PostgreSQL 17 + Tomcat 10.1 sau khi build bằng Maven.

## 1. Điều kiện chuẩn bị

1. Dùng database thử nghiệm riêng, khởi tạo schema theo `database/README.md`; không chạy trên database có dữ liệu quan trọng.
2. Chạy ứng dụng và đăng ký hai tài khoản A, B bằng hai phiên trình duyệt riêng.
3. Tạo một bài nghe có phụ đề ít nhất hai đoạn, mỗi đoạn có từ/cụm từ phân biệt được.
4. Đăng nhập A, luyện một đoạn và mở hết từ (có thể nhập đúng hoặc dùng gợi ý). Chưa mở hết đoạn thì không được thấy nút lưu từ vựng.

## 2. Danh sách kiểm thử

| Mã | Thao tác | Kết quả mong đợi |
|---|---|---|
| VOC-01-01 | A mở `/vocabulary` khi chưa có thẻ | Hiển thị empty state; không có dữ liệu giả |
| VOC-01-02 | A mở hết một đoạn luyện | Nút “Lưu từ vựng” xuất hiện cho đúng đoạn hiện tại |
| VOC-01-03 | A chọn một từ gợi ý từ danh sách và nhập nghĩa hợp lệ | Tạo thẻ; câu ngữ cảnh lấy nguyên từ DB; quay lại danh sách thấy thẻ |
| VOC-01-04 | A nhập cụm nhiều từ liền nhau có trong transcript | Lưu đúng cụm từ từ transcript (giữ chữ hoa/dấu câu gốc) |
| VOC-01-05 | A nhập cụm gồm các từ không liền nhau trong transcript | Từ chối; không tạo thẻ |
| VOC-01-06 | Gửi trực tiếp POST với `attemptId` thuộc B | HTTP 404; không lộ nội dung lượt luyện của B |
| VOC-01-07 | Gửi trực tiếp POST với `segmentId` thuộc bài nghe khác | HTTP 404; không tạo thẻ |
| VOC-01-08 | Gửi lưu trước khi server đã mở hết các từ của đoạn | HTTP 409; không lộ transcript chưa mở và không tạo thẻ |
| VOC-01-09 | A mở danh sách sau khi lưu thẻ | Chỉ thấy thẻ có `user_id` của A |
| VOC-01-10 | B lưu cùng một từ/cụm từ như A từ lượt luyện của B | A và B có hai thẻ riêng; mỗi người không thấy/sửa/xóa được thẻ của người kia |
| VOC-01-11 | A sửa nghĩa thẻ của A | Chỉ trường meaning thay đổi; word và exampleSentence giữ nguyên |
| VOC-01-12 | A gửi `cardId` của B để sửa nghĩa | HTTP 404; dữ liệu B không thay đổi |
| VOC-01-13 | A gửi `cardId` của B để xóa | HTTP 404; dữ liệu B không thay đổi |
| VOC-01-14 | A xác nhận xóa thẻ của A | Xóa thành công; thẻ biến mất khỏi danh sách |
| VOC-01-15 | A bấm Hủy trên hộp thoại xác nhận xóa | Không gửi POST; thẻ vẫn còn |
| VOC-01-16 | Nhập nghĩa rỗng hoặc vượt 1.000 code point | HTTP 400/hiển thị lỗi; không thay đổi thẻ |
| VOC-01-17 | Nhập nghĩa có `<script>`, `<img onerror=...>` hoặc ký tự HTML | Nội dung được lưu như văn bản; danh sách không thực thi HTML/script |
| VOC-01-18 | Thiếu/sai CSRF token khi POST | Filter từ chối HTTP 403 |
| VOC-01-19 | Hai tab cập nhật cùng một thẻ | Transaction khóa thẻ; không cập nhật chéo user |
| VOC-01-20 | Logout rồi gửi lại URL cá nhân | AuthFilter chuyển về login hoặc từ chối request |

## 3. Kiểm tra dữ liệu sau thao tác

- Truy vấn `vocabulary_cards` theo từng `user_id`, xác nhận thẻ của A/B có chủ sở hữu khác nhau.
- Xác nhận `word`, `meaning`, `example_sentence` được lưu; `review_level = 0`, `next_review_date IS NULL` ở VOC-01.
- Không thêm cột hoặc danh sách `vocabularyCards` vào `users`/entity `User`.
- Không cập nhật `coins`, `Pet.xp`, `StudyStreak` trong VOC-01.
- Kiểm tra HTML response: nội dung word/meaning/example được render qua `<c:out>`; không dùng raw HTML output.

## 4. Giới hạn nghiệm thu

Checklist trên mô tả các ca cần chạy khi có môi trường PostgreSQL/Tomcat. Test JavaScript hiện có và unit test văn bản không thay thế cho các ca tích hợp hai user, quyền sở hữu, CSRF và truy vấn JPA. Các ca tích hợp phải được ghi kết quả trong worklog sau khi chạy thực tế.
