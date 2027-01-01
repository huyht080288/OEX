# Hướng dẫn sử dụng app

## Đăng nhập

Nhập email và mật khẩu, bấm **Đăng nhập**. App tự mở màn hình học sinh hoặc giáo viên.

| Vai trò | Tài khoản mẫu | Mật khẩu |
| --- | --- | --- |
| Học sinh | `student1@oex.test` | `Password123!` |
| Giáo viên | `teacher@oex.test` | `Password123!` |

Tài khoản quản trị dùng trên web, app không hỗ trợ.

<img src="../demo/hinh/dangnhap.png" width="220" alt="Đăng nhập">

## Học sinh

| Muốn làm | Thao tác |
| --- | --- |
| Làm bài | Bấm vào đề. Bài đang dở sẽ được mở lại |
| Chọn đáp án | Bấm vào đáp án, app tự lưu |
| Chuyển câu | **Câu trước**, **Câu sau** |
| Nộp bài | Bấm **Nộp bài**. Còn câu trống thì app nhắc, bấm lần nữa để nộp |
| Xem lại kết quả gần nhất | Nhấn giữ vào đề |
| Đọc bài giảng | Bấm **Bài giảng**, chọn bài |

<img src="../demo/hinh/danhsach.png" width="220" alt="Danh sách đề"> <img src="../demo/hinh/lambai.png" width="220" alt="Làm bài"> <img src="../demo/hinh/ketqua.png" width="220" alt="Kết quả"> <img src="../demo/hinh/baigiang.png" width="220" alt="Bài giảng">

## Giáo viên

| Muốn làm | Thao tác |
| --- | --- |
| Chuyển môn | Bấm **Đổi môn** |
| Thêm câu hỏi | Nhập nội dung, 4 đáp án, đáp án đúng (A đến D), điểm, rồi bấm **Thêm** |
| Sửa câu hỏi | Bấm vào câu, sửa ở các ô phía trên, bấm **Cập nhật** |
| Xóa câu hỏi | Nhấn giữ hai lần vào câu đó |

- Câu đang nằm trong đề thi thì không xóa được.
- App chỉ sửa được câu có đúng 4 đáp án, các câu khác sửa trên web.
- Nếu đổi đáp án của câu đã có học sinh thi, lựa chọn cũ của học sinh sẽ bị mất. Chỉ sửa nội dung câu hỏi hoặc điểm thì không sao.

<img src="../demo/hinh/giaovien.png" width="220" alt="Giáo viên quản lý câu hỏi">

## Lưu ý

- Phiên đăng nhập kéo dài 1 giờ, hết hạn thì đăng nhập lại.
- App cần kết nối được tới backend.
- Giờ hết hạn hiện ở đầu màn hình làm bài. Hết giờ thì bài được chấm theo các đáp án đã lưu.
