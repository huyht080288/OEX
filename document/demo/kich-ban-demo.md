# Kịch bản demo (khoảng 5 phút)

Video dự phòng: [demo-app.mp4](demo-app.mp4), dài 2 phút 11 giây, không có tiếng. Video đi qua phần học sinh và giáo viên, không có bước nhập sai mật khẩu (bước 1), nhắc câu trống (bước 5) và sửa câu hỏi (bước 8).

## Chuẩn bị

1. Bật cơ sở dữ liệu, rồi chạy `npm run dev` trong `backend`. Xem [cài đặt và chạy](../huong-dan/cai-dat-va-chay.md).
2. Mở <http://localhost:5002/health>, thấy `{"status":"ok"}`.
3. Mở máy ảo. Nếu hiện app cũ thì chọn **Cold Boot** trong Device Manager.
4. Mở app, để sẵn ở màn hình đăng nhập.

Mật khẩu các tài khoản mẫu là `Password123!`.

## Các bước

| Bước | Thao tác | Điều cần nói |
| --- | --- | --- |
| 1 | Đăng nhập sai mật khẩu một lần | App báo lỗi bằng tiếng Việt |
| 2 | Đăng nhập `student1@oex.test` | App tự mở màn hình theo vai trò |
| 3 | Bấm **Bài giảng**, mở một bài, bấm **Đóng** | Chỉ hiện bài giảng của môn có đề được giao |
| 4 | Mở đề **Kiểm tra 15 phút - Nhập môn CNTT**, chọn vài đáp án | Mỗi lần chọn, đáp án được lưu lên server |
| 5 | Bấm **Nộp bài** khi còn câu trống | App nhắc một lần trước khi nộp |
| 6 | Làm hết, nộp bài, xem điểm | Server chấm điểm, không phải app |
| 7 | Đăng xuất, đăng nhập `teacher@oex.test` | Cùng một app, màn hình khác |
| 8 | Thêm một câu hỏi, bấm vào câu đó để sửa | Dữ liệu dùng chung với trang web |
| 9 | Nhấn giữ hai lần để xóa câu vừa thêm | Lần đầu app chỉ nhắc |

Đáp án đề ở bước 4 là B, A, C, D, B.

## Nếu có sự cố

| Hiện tượng | Cách xử lý |
| --- | --- |
| Không kết nối được máy chủ | Kiểm tra cửa sổ đang chạy backend |
| Muốn dữ liệu về như ban đầu | Chạy `npm run demo` trong `backend` |
| Máy ảo bị treo | Mở video dự phòng |
