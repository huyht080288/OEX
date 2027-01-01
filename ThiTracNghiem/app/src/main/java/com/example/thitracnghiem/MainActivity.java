package com.example.thitracnghiem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

// Màn hình đăng nhập
public class MainActivity extends AppCompatActivity {
    EditText edTaiKhoan, edMatKhau;
    Button btnDangNhap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edTaiKhoan = findViewById(R.id.edTaiKhoan);
        edMatKhau = findViewById(R.id.edMatKhau);
        btnDangNhap = findViewById(R.id.btnDangNhap);
    }

    // Được gọi khi bấm nút Đăng nhập (android:onClick trong file layout)
    public void DangNhap(View view) {
        String taiKhoan = edTaiKhoan.getText().toString().trim();
        String matKhau = edMatKhau.getText().toString();

        if (taiKhoan.isEmpty() || matKhau.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Dữ liệu gửi lên: {"email": "...", "password": "..."}
        HashMap<String, Object> duLieu = new HashMap<>();
        duLieu.put("email", taiKhoan);
        duLieu.put("password", matKhau);

        GoiApi.token = "";
        btnDangNhap.setEnabled(false); // tránh bấm 2 lần khi đang chờ
        GoiApi.goi(this, "POST", "/auth/login", new JSONObject(duLieu), new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                btnDangNhap.setEnabled(true);
                edMatKhau.setText("");
                JSONObject data = ketQua.getJSONObject("data");
                GoiApi.token = data.getString("accessToken");
                moManHinh(data.getJSONObject("user"));
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                btnDangNhap.setEnabled(true);
                if (maLoi.equals("VALIDATION_ERROR")) {
                    thongBao = "Tài khoản phải là email!";
                }
                Toast.makeText(MainActivity.this, thongBao, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Mở màn hình theo vai trò
    private void moManHinh(JSONObject user) throws JSONException {
        String vaiTro = user.getString("role");
        if (vaiTro.equals("STUDENT")) {
            Intent intent = new Intent(this, DanhSachDeActivity.class);
            intent.putExtra("ten", user.getString("fullName"));
            startActivity(intent);
        } else if (vaiTro.equals("TEACHER")) {
            Intent intent = new Intent(this, QuanLyCauHoiActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Quản trị viên vui lòng dùng bản web!", Toast.LENGTH_SHORT).show();
        }
    }
}
