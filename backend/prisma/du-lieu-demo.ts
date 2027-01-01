import { SEED_SUBJECT_ID, SEED_EXTRA_SUBJECT_IDS } from './seed-data.js';

// Dữ liệu demo tiếng Việt. Muốn thêm câu hỏi hay bài giảng thì thêm dòng vào đây.
// Mỗi câu hỏi: [nội dung, [4 đáp án], vị trí đáp án đúng (0 là A), điểm]
type CauHoi = [string, [string, string, string, string], number, number];

interface MonDemo {
  id: string;
  ten: string;
  baiGiang: { tieuDe: string; noiDung: string }[];
  cauHoi: CauHoi[];
}

export const DS_MON_DEMO: MonDemo[] = [
  {
    id: SEED_SUBJECT_ID,
    ten: 'Nhập môn CNTT',
    baiGiang: [
      {
        tieuDe: 'Các thành phần của máy tính',
        noiDung:
          'Máy tính gồm phần cứng và phần mềm.\n\n- CPU: thực hiện các lệnh và tính toán.\n- RAM: lưu tạm dữ liệu đang dùng, mất khi tắt máy.\n- Ổ cứng (HDD, SSD): lưu dữ liệu lâu dài.\n- Thiết bị vào: bàn phím, chuột.\n- Thiết bị ra: màn hình, máy in.\n\nHệ điều hành quản lý phần cứng và cho các ứng dụng chạy.',
      },
      {
        tieuDe: 'Hệ nhị phân',
        noiDung:
          'Máy tính lưu mọi dữ liệu bằng hai chữ số 0 và 1.\n\n- 1 bit là một chữ số nhị phân.\n- 1 byte = 8 bit.\n\nĐổi từ nhị phân sang thập phân: nhân mỗi chữ số với lũy thừa của 2 rồi cộng lại.\nVí dụ: 1010 = 8 + 0 + 2 + 0 = 10.',
      },
      {
        tieuDe: 'Mạng máy tính và Internet',
        noiDung:
          'Mạng máy tính nối nhiều thiết bị để trao đổi dữ liệu.\n\n- Địa chỉ IP: xác định thiết bị trên mạng.\n- DNS: đổi tên miền thành địa chỉ IP.\n- HTTP/HTTPS: giao thức tải trang web. HTTPS có mã hóa nên an toàn hơn.',
      },
    ],
    cauHoi: [
      ['Bộ phận nào của máy tính thực hiện các phép tính?', ['RAM', 'CPU', 'Ổ cứng', 'Màn hình'], 1, 1],
      ['Một byte bằng bao nhiêu bit?', ['8', '4', '16', '10'], 0, 1],
      ['Số nhị phân 1010 bằng bao nhiêu trong hệ thập phân?', ['8', '12', '10', '5'], 2, 1],
      ['Bộ nhớ nào mất dữ liệu khi tắt máy?', ['SSD', 'HDD', 'USB', 'RAM'], 3, 1],
      ['Phần mềm nào sau đây là hệ điều hành?', ['Microsoft Word', 'Linux', 'Google Chrome', 'Photoshop'], 1, 1],
      ['DNS dùng để làm gì?', ['Đổi tên miền thành địa chỉ IP', 'Mã hóa dữ liệu', 'Gửi email', 'Chống virus'], 0, 1],
      ['Giao thức nào tải trang web có mã hóa?', ['HTTP', 'FTP', 'HTTPS', 'Telnet'], 2, 1],
      ['Thiết bị nào là thiết bị vào?', ['Máy in', 'Loa', 'Máy chiếu', 'Bàn phím'], 3, 1],
      ['Ngôn ngữ nào thường dùng để viết ứng dụng Android?', ['Java', 'SQL', 'HTML', 'CSS'], 0, 1],
      ['Đuôi file nào là file cài đặt ứng dụng Android?', ['.exe', '.apk', '.docx', '.mp3'], 1, 1],
    ],
  },
  {
    id: SEED_EXTRA_SUBJECT_IDS[0],
    ten: 'Cấu trúc dữ liệu',
    baiGiang: [
      {
        tieuDe: 'Mảng và danh sách liên kết',
        noiDung:
          'Mảng lưu các phần tử liền nhau trong bộ nhớ, nên lấy phần tử theo chỉ số rất nhanh: O(1). Chèn hoặc xóa ở giữa phải dời các phần tử khác: O(n).\n\nDanh sách liên kết gồm các nút, mỗi nút giữ dữ liệu và địa chỉ nút kế tiếp. Chèn vào đầu nhanh: O(1), nhưng tìm phần tử thứ i phải đi từ đầu: O(n).',
      },
      {
        tieuDe: 'Ngăn xếp và hàng đợi',
        noiDung:
          'Ngăn xếp (Stack): vào sau ra trước (LIFO), giống chồng đĩa. Hai thao tác chính là push và pop. Ví dụ: nút Back trên Android.\n\nHàng đợi (Queue): vào trước ra trước (FIFO), giống xếp hàng mua vé. Ví dụ: danh sách chờ in.',
      },
      {
        tieuDe: 'Cây nhị phân tìm kiếm',
        noiDung:
          'Mỗi nút có tối đa 2 nút con. Với mọi nút:\n\n- Các giá trị bên trái nhỏ hơn nút đó.\n- Các giá trị bên phải lớn hơn nút đó.\n\nNếu cây cân bằng, tìm kiếm mất O(log n). Duyệt giữa (trái, gốc, phải) cho dãy tăng dần.',
      },
    ],
    cauHoi: [
      ['Ngăn xếp (Stack) hoạt động theo nguyên tắc nào?', ['FIFO', 'LIFO', 'Ngẫu nhiên', 'Theo độ ưu tiên'], 1, 1],
      ['Hàng đợi (Queue) hoạt động theo nguyên tắc nào?', ['FIFO', 'LIFO', 'Ngẫu nhiên', 'Theo bảng chữ cái'], 0, 1],
      ['Lấy phần tử mảng theo chỉ số có độ phức tạp nào?', ['O(n)', 'O(log n)', 'O(1)', 'O(n²)'], 2, 1],
      ['Mỗi nút của cây nhị phân có tối đa bao nhiêu nút con?', ['1', '3', '4', '2'], 3, 1],
      ['Mỗi nút của danh sách liên kết đơn chứa gì?', ['Chỉ dữ liệu', 'Dữ liệu và địa chỉ nút kế tiếp', 'Chỉ địa chỉ', 'Chỉ số của nút'], 1, 1],
      ['Duyệt giữa cây nhị phân tìm kiếm cho kết quả gì?', ['Dãy tăng dần', 'Dãy giảm dần', 'Dãy ngẫu nhiên', 'Chỉ các nút lá'], 0, 1],
      ['Thao tác thêm phần tử vào ngăn xếp tên là gì?', ['pop', 'peek', 'push', 'dequeue'], 2, 1],
      ['Chèn vào đầu danh sách liên kết đơn có độ phức tạp nào?', ['O(n)', 'O(log n)', 'O(n²)', 'O(1)'], 3, 1],
      ['Nút không có nút con gọi là gì?', ['Nút lá', 'Nút gốc', 'Nút cha', 'Nút trong'], 0, 1],
      ['Lớp nào của Java lưu các cặp khóa và giá trị?', ['ArrayList', 'HashMap', 'String', 'Scanner'], 1, 1],
    ],
  },
  {
    id: SEED_EXTRA_SUBJECT_IDS[1],
    ten: 'Thuật toán',
    baiGiang: [
      {
        tieuDe: 'Độ phức tạp thuật toán',
        noiDung:
          'Ký hiệu O lớn cho biết số bước tăng thế nào khi dữ liệu lớn lên.\n\nTừ nhanh đến chậm: O(1), O(log n), O(n), O(n log n), O(n²), O(2^n).\n\nVí dụ: một vòng lặp n lần là O(n), hai vòng lặp lồng nhau là O(n²).',
      },
      {
        tieuDe: 'Tìm kiếm tuần tự và nhị phân',
        noiDung:
          'Tìm tuần tự: xem từng phần tử từ đầu đến cuối, O(n).\n\nTìm nhị phân: dãy phải được sắp xếp. Mỗi bước so sánh với phần tử giữa rồi bỏ đi một nửa, O(log n).\n\nVí dụ: 1000 phần tử chỉ cần khoảng 10 lần so sánh.',
      },
      {
        tieuDe: 'Các thuật toán sắp xếp',
        noiDung:
          '- Nổi bọt: đổi chỗ hai phần tử cạnh nhau nếu sai thứ tự, O(n²).\n- Chọn: tìm phần tử nhỏ nhất đưa lên đầu, O(n²).\n- Trộn: chia đôi, sắp xếp từng nửa rồi trộn lại, O(n log n).\n- Nhanh: chia dãy theo phần tử chốt, trung bình O(n log n).',
      },
    ],
    cauHoi: [
      ['Tìm kiếm nhị phân yêu cầu dãy như thế nào?', ['Có số chẵn phần tử', 'Đã sắp xếp', 'Không có số âm', 'Không trùng nhau'], 1, 1],
      ['Độ phức tạp của tìm kiếm tuần tự là gì?', ['O(n)', 'O(1)', 'O(log n)', 'O(n²)'], 0, 1],
      ['Sắp xếp nổi bọt có độ phức tạp trung bình nào?', ['O(n)', 'O(log n)', 'O(n²)', 'O(1)'], 2, 1],
      ['Sắp xếp trộn có độ phức tạp nào?', ['O(n²)', 'O(n)', 'O(2^n)', 'O(n log n)'], 3, 1],
      ['Hàm tự gọi lại chính nó gọi là gì?', ['Vòng lặp', 'Đệ quy', 'Nạp chồng', 'Kế thừa'], 1, 1],
      ['Hàm đệ quy cần có gì để không chạy mãi?', ['Điều kiện dừng', 'Mảng', 'Biến toàn cục', 'Hai tham số'], 0, 1],
      ['Hai vòng lặp n lần lồng nhau có độ phức tạp nào?', ['O(n)', 'O(2n)', 'O(n²)', 'O(log n)'], 2, 1],
      ['Độ phức tạp nào nhanh nhất khi n lớn?', ['O(n)', 'O(n²)', 'O(n log n)', 'O(log n)'], 3, 1],
      ['Thuật toán nào tìm đường đi ngắn nhất khi trọng số không âm?', ['Dijkstra', 'Nổi bọt', 'Tìm nhị phân', 'Sắp xếp chọn'], 0, 1],
      ['Giai thừa của 5 bằng bao nhiêu?', ['60', '120', '25', '24'], 1, 1],
    ],
  },
  {
    id: SEED_EXTRA_SUBJECT_IDS[2],
    ten: 'Vật lý đại cương',
    baiGiang: [
      {
        tieuDe: 'Chuyển động thẳng đều',
        noiDung:
          'Vật đi những quãng đường bằng nhau trong những khoảng thời gian bằng nhau.\n\nCông thức: s = v × t\n- s: quãng đường (m)\n- v: vận tốc (m/s)\n- t: thời gian (s)\n\nVí dụ: v = 10 m/s, t = 5 s thì s = 50 m.',
      },
      {
        tieuDe: 'Ba định luật Newton',
        noiDung:
          '1. Quán tính: không có lực tác dụng thì vật đứng yên hoặc chuyển động thẳng đều.\n2. F = m × a: lực bằng khối lượng nhân gia tốc.\n3. Hai vật tác dụng lên nhau hai lực bằng độ lớn và ngược chiều.',
      },
      {
        tieuDe: 'Định luật Ohm',
        noiDung:
          'Cường độ dòng điện tỉ lệ thuận với hiệu điện thế và tỉ lệ nghịch với điện trở.\n\nCông thức: I = U / R\n- I: ampe (A)\n- U: vôn (V)\n- R: ôm (Ω)\n\nVí dụ: U = 12 V, R = 4 Ω thì I = 3 A.',
      },
    ],
    cauHoi: [
      ['Đơn vị đo lực là gì?', ['Jun', 'Niutơn', 'Oát', 'Vôn'], 1, 1],
      ['Công thức của định luật II Newton là gì?', ['F = m × a', 'F = m / a', 'F = m + a', 'F = a / m'], 0, 1],
      ['Xe chạy đều 10 m/s trong 5 giây đi được bao xa?', ['2 m', '15 m', '50 m', '100 m'], 2, 1],
      ['Đơn vị đo điện trở là gì?', ['Ampe', 'Vôn', 'Oát', 'Ôm'], 3, 1],
      ['U = 12 V, R = 4 Ω thì cường độ dòng điện là bao nhiêu?', ['48 A', '3 A', '8 A', '16 A'], 1, 1],
      ['Gia tốc rơi tự do trên Trái Đất gần bằng bao nhiêu?', ['9,8 m/s²', '1,6 m/s²', '20 m/s²', '5 m/s²'], 0, 1],
      ['Ở áp suất thường, nước sôi ở bao nhiêu độ C?', ['50', '80', '100', '120'], 2, 1],
      ['Đơn vị đo công suất là gì?', ['Niutơn', 'Jun', 'Ampe', 'Oát'], 3, 1],
      ['Vận tốc ánh sáng trong chân không khoảng bao nhiêu?', ['300.000 km/s', '340 m/s', '3.000 km/s', '30.000 km/s'], 0, 1],
      ['Âm thanh không truyền được trong môi trường nào?', ['Nước', 'Chân không', 'Không khí', 'Thép'], 1, 1],
    ],
  },
];
