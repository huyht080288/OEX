package com.example.thitracnghiem;

import android.app.Activity;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Lớp duy nhất làm việc với mạng. Các màn hình chỉ cần gọi GoiApi.goi(...)
public class GoiApi {

    // 10.0.2.2 là địa chỉ của máy tính khi nhìn từ máy ảo Android.
    // Dùng điện thoại thật thì xem hướng dẫn trong README.
    public static final String DIA_CHI = "http://10.0.2.2:5002/api/v1";

    // Mã đăng nhập do server cấp, gửi kèm trong các lần gọi sau
    public static String token = "";

    // Android không cho gọi mạng ở luồng giao diện, nên phải có một luồng riêng.
    // Chỉ dùng một luồng để các lần gọi chạy lần lượt, đúng thứ tự.
    private static ExecutorService luongMang = Executors.newSingleThreadExecutor();

    // Màn hình viết 2 hàm này để nhận kết quả (tương tự OnClickListener)
    public interface TraLoi {
        void thanhCong(JSONObject ketQua) throws JSONException;

        void thatBai(String maLoi, String thongBao);
    }

    // phuongThuc: GET (lấy), POST (thêm), PUT (sửa), DELETE (xóa)
    // duLieu: dữ liệu gửi lên, không có thì để null
    public static void goi(Activity manHinh, String phuongThuc, String duongDan,
                           JSONObject duLieu, TraLoi traLoi) {
        luongMang.execute(new Runnable() {
            @Override
            public void run() {
                JSONObject ketQua = guiYeuCau(phuongThuc, duongDan, duLieu);

                // Có kết quả thì quay về luồng giao diện để cập nhật màn hình
                manHinh.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!manHinh.isFinishing()) {
                            xuLyKetQua(manHinh, ketQua, traLoi);
                        }
                    }
                });
            }
        });
    }

    // Gửi yêu cầu lên server và đọc JSON trả về. Lỗi mạng thì trả về null
    private static JSONObject guiYeuCau(String phuongThuc, String duongDan, JSONObject duLieu) {
        try {
            URL url = new URL(DIA_CHI + duongDan);
            HttpURLConnection ketNoi = (HttpURLConnection) url.openConnection();
            ketNoi.setRequestMethod(phuongThuc);
            ketNoi.setConnectTimeout(8000);
            ketNoi.setReadTimeout(8000);
            ketNoi.setRequestProperty("Content-Type", "application/json");
            if (!token.isEmpty()) {
                ketNoi.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (duLieu != null) {
                ketNoi.setDoOutput(true);
                ketNoi.getOutputStream().write(duLieu.toString().getBytes("UTF-8"));
            }

            // Mã từ 400 trở lên là lỗi, nội dung lỗi nằm ở getErrorStream
            InputStream dongVao;
            if (ketNoi.getResponseCode() < 400) {
                dongVao = ketNoi.getInputStream();
            } else {
                dongVao = ketNoi.getErrorStream();
            }
            Scanner scanner = new Scanner(dongVao, "UTF-8").useDelimiter("\\A"); // đọc hết một lần
            String noiDung = scanner.hasNext() ? scanner.next() : "";
            ketNoi.disconnect();

            if (noiDung.isEmpty()) {
                return new JSONObject("{\"success\":true}"); // lệnh xóa không trả về nội dung
            }
            return new JSONObject(noiDung);
        } catch (Exception e) {
            return null;
        }
    }

    private static void xuLyKetQua(Activity manHinh, JSONObject ketQua, TraLoi traLoi) {
        try {
            if (ketQua == null) {
                traLoi.thatBai("LOI_MANG", "Không kết nối được máy chủ!");
            } else if (ketQua.getBoolean("success")) {
                traLoi.thanhCong(ketQua);
            } else {
                JSONObject loi = ketQua.getJSONObject("error");
                String maLoi = loi.getString("code");
                traLoi.thatBai(maLoi, dichLoi(maLoi, loi.getString("message")));
            }
        } catch (JSONException e) {
            Toast.makeText(manHinh, "Dữ liệu trả về không đúng!", Toast.LENGTH_SHORT).show();
        }
    }

    // Server báo lỗi bằng tiếng Anh, đổi các lỗi hay gặp sang tiếng Việt
    private static String dichLoi(String maLoi, String thongBao) {
        switch (maLoi) {
            case "INVALID_CREDENTIALS":
                return "Sai tài khoản hoặc mật khẩu!";
            case "ACCOUNT_INACTIVE":
                return "Tài khoản đã bị khóa!";
            case "UNAUTHORIZED":
                return "Hết phiên làm việc, vui lòng đăng nhập lại!";
            case "EXAM_NOT_AVAILABLE":
                return "Đề thi chưa mở hoặc đã đóng!";
            case "MAX_ATTEMPTS_REACHED":
                return "Bạn đã hết lượt thi!";
            case "ATTEMPT_EXPIRED":
                return "Đã hết giờ làm bài!";
            case "SERVICE_UNAVAILABLE":
                return "Máy chủ chưa kết nối được cơ sở dữ liệu!";
            case "INTERNAL_ERROR":
                return "Máy chủ gặp lỗi, vui lòng thử lại!";
            default:
                return thongBao;
        }
    }
}
