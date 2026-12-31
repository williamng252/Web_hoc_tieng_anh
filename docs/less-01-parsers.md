# LESS-01-BE — Parser URL YouTube và phụ đề SRT

## Phạm vi

- Nhận diện Video ID từ URL `youtube.com/watch?v=...` và `youtu.be/...`.
- Chỉ xác thực cấu trúc URL, hostname và Video ID; không gọi YouTube API, không tải video và không tự lấy transcript.
- Đọc phụ đề SRT UTF-8 và chuyển thành danh sách `ParsedSegment` thuần Java.
- Thứ tự trả về bắt đầu từ `position = 0`; timestamp được giữ đến mili giây.

## Các lớp

| Lớp | Trách nhiệm |
|---|---|
| `util.YouTubeUrlParser` | Kiểm tra scheme, host, port, route và trích xuất ID video 11 ký tự. Có hàm tạo URL watch chuẩn. |
| `util.SrtParser` | Kiểm tra dung lượng, giải mã UTF-8 nghiêm ngặt, xử lý BOM/CRLF/dòng trống, tách block và phân tích timestamp. |
| `util.ParsedSegment` | Kết quả bất biến gồm `position`, `startMillis`, `endMillis`, `transcript`; có getter giây dạng `double` để phù hợp Entity hiện tại. |

## Quy tắc SRT

- Encoding: UTF-8; có thể có BOM.
- Hỗ trợ xuống dòng CRLF hoặc LF và transcript nhiều dòng.
- Cho phép block có hoặc không có số thứ tự; thứ tự đầu ra luôn dựa trên thứ tự block trong file.
- Timestamp dạng `HH:MM:SS,mmm --> HH:MM:SS,mmm`.
- `endMillis` phải lớn hơn `startMillis`; transcript không được rỗng.
- Giới hạn phục vụ LESS-02: 2 MiB và 2.000 block.

Ví dụ đầu ra cho đoạn `00:00:01,250 --> 00:00:02,500`:

- `position = 0`
- `startMillis = 1250`
- `endMillis = 2500`
- `startSeconds = 1.25`
- `endSeconds = 2.5`

## Unit test

```bash
mvn -Dtest=YouTubeUrlParserTest,SrtParserTest test
```

Fixture ở `src/test/resources/srt/`: `valid.srt`, `with_bom.srt`, `multiline.srt`, `empty.srt`, `invalid_timestamp.srt`, `reversed_timestamp.srt`, `max_size.srt`, `over_max_size.srt`, `max_segments.srt`, `over_max_segments.srt`.

Các test kiểm tra URL watch/short link, hostname giả, ID sai, UTF-8 lỗi, BOM, CRLF, multiline, timestamp mili giây và biên giới hạn.
