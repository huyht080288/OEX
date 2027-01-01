# Hệ thống thi trắc nghiệm: ứng dụng Android và backend

Các thư mục dưới đây tính từ thư mục gốc của source.

| Thư mục | Nội dung |
| --- | --- |
| `ThiTracNghiem` | Ứng dụng Android (Java) |
| `backend` | Backend: Node.js, Express, PostgreSQL |
| `frontend` | Trang web (Vue 3), không bắt buộc khi chạy app |

App Android lấy và lưu dữ liệu qua backend, nên phải **chạy backend trước, mở app sau**.

## 1. Cần cài sẵn

- Node.js 20 trở lên (đã chạy thử với bản 24)
- Android Studio, kèm một máy ảo Android 8.1 (API 27) trở lên
- Docker Desktop: không bắt buộc, xem bước 2.2

## 2. Chạy backend

Các lệnh dưới đây gõ trong PowerShell, tại thư mục `backend`.

### 2.1. Cài đặt (chỉ làm lần đầu)

Tạo file `.env` **trước** khi cài thư viện:

```powershell
Copy-Item .env.example .env
```

```powershell
npm install
```

```powershell
npx prisma generate
```

### 2.2. Bật cơ sở dữ liệu (mỗi lần chạy)

Chọn một trong hai cách.

**Cách A, không cần Docker.** Mở một cửa sổ PowerShell riêng và giữ nguyên cửa sổ này:

```powershell
node scripts/chay-csdl.mjs
```

Đợi đến khi hiện dòng `PostgreSQL đang chạy ở cổng 5005`.

**Cách B, dùng Docker.** Mở Docker Desktop, sau đó chạy trong thư mục gốc:

```powershell
docker compose up -d
```

Chỉ dùng một cách, vì cả hai cùng dùng cổng 5005 và lưu dữ liệu ở hai nơi khác nhau.

### 2.3. Chạy backend (mỗi lần chạy)

```powershell
npm run dev
```

Lệnh này tự tạo bảng và nạp dữ liệu demo rồi mới bật backend, mất khoảng 15 giây. Mỗi lần chạy:

- Đề thi mẫu mở lại, hạn là 30 ngày kể từ lúc chạy. Mỗi đề có 10 lượt thi.
- Bài làm của học sinh trên các đề mẫu bị xóa, câu hỏi và bài giảng mẫu trở về ban đầu.
- Câu hỏi, đề thi bạn tự thêm vẫn được giữ.

Muốn làm mới dữ liệu khi backend đang chạy thì gõ `npm run demo`. Muốn thêm câu hỏi hay bài giảng mẫu thì sửa `prisma/du-lieu-demo.ts`.

Kiểm tra: mở <http://localhost:5002/health>, thấy `{"status":"ok"}` là được. Danh sách API có ở <http://localhost:5002/api/docs>.

## 3. Chạy app Android

1. Mở Android Studio, chọn **Open**, chọn thư mục `ThiTracNghiem`.
2. Đợi Gradle đồng bộ xong, chọn máy ảo, bấm **Run**.
3. Đăng nhập bằng tài khoản mẫu, mật khẩu đều là `Password123!`:

| Vai trò | Tài khoản | Ghi chú |
| --- | --- | --- |
| Học sinh | `student1@oex.test` | Có sẵn 8 đề tiếng Việt, 12 bài giảng và vài kết quả thi |
| Học sinh | `student2@oex.test` | Giống `student1` |
| Giáo viên | `teacher@oex.test` | Bấm **Đổi môn** để xem câu hỏi của từng môn |

### Dùng điện thoại thật

Phần này chưa được thử trên máy thật.

1. Bật **Gỡ lỗi USB** trên điện thoại rồi cắm cáp.
2. Trong `GoiApi.java`, sửa `DIA_CHI` thành `http://localhost:5002/api/v1`.
3. Chạy lệnh dưới đây, sau đó bấm **Run**. Mỗi lần cắm lại cáp phải chạy lại lệnh.

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:5002 tcp:5002
```

## 4. Chạy web (không bắt buộc)

Web dùng chung dữ liệu với app. Trong thư mục `frontend`:

```powershell
npm install
```

```powershell
npm run dev
```

Mở <http://localhost:5001>.

## 5. Chạy kiểm thử

Trong thư mục `ThiTracNghiem`:

```powershell
.\gradlew.bat testDebugUnitTest
```

Nếu báo thiếu `JAVA_HOME`, chạy dòng này trước:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

## 6. Lỗi hay gặp

| Hiện tượng | Cách xử lý |
| --- | --- |
| App báo "Không kết nối được máy chủ!" | Backend chưa chạy. Mở `http://localhost:5002/health` để kiểm tra. |
| App báo "Máy chủ chưa kết nối được cơ sở dữ liệu!" | Cơ sở dữ liệu chưa bật (bước 2.2). Nếu đã bật, xem dòng dưới. |
| Backend báo `Environment variable not found: DATABASE_URL` | Thư viện được cài khi chưa có `.env`. Dừng backend, chạy `npx prisma generate`, rồi chạy lại. |
| App báo "Bạn đã hết lượt thi!" hoặc đề hiện "Hết lượt thi" | Chạy `npm run demo`. |
| App báo "Hết phiên làm việc, vui lòng đăng nhập lại!" | Phiên đăng nhập kéo dài 1 giờ. Bấm Đăng xuất rồi đăng nhập lại. |
| Docker Desktop tắt ngay sau khi mở | Dùng cách A ở bước 2.2. |
| Cổng 5005 hoặc 5002 đang bị chiếm | Đóng cửa sổ PowerShell cũ đang chạy cơ sở dữ liệu hoặc backend. |
