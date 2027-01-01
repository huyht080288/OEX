package com.example.thitracnghiem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

// Học sinh xem các đề được giao. Bấm để làm bài, nhấn giữ để xem kết quả
public class DanhSachDeActivity extends AppCompatActivity {
    TextView txtXinChao;
    ListView lvDeThi;
    ArrayList<DeThi> dsDeThi;
    DeThiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_danh_sach_de);

        txtXinChao = findViewById(R.id.txtXinChao);
        lvDeThi = findViewById(R.id.lvDeThi);

        // Nhận tên được gửi từ màn hình đăng nhập
        String ten = getIntent().getStringExtra("ten");
        txtXinChao.setText("Xin chào, " + ten);

        dsDeThi = new ArrayList<>();
        adapter = new DeThiAdapter(this, R.layout.dong_de_thi, dsDeThi);
        lvDeThi.setAdapter(adapter);

        // Bấm vào một đề: làm tiếp bài dở hoặc bắt đầu bài mới
        lvDeThi.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                DeThi deThi = dsDeThi.get(i);
                if (deThi.getBaiDangLam() != null) {
                    moLamBai(deThi.getBaiDangLam());
                } else if (deThi.conLuotThi()) {
                    batDauThi(deThi);
                } else {
                    Toast.makeText(DanhSachDeActivity.this,
                            "Không làm bài được nữa. Nhấn giữ để xem kết quả.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Nhấn giữ một đề: xem kết quả lần thi gần nhất
        lvDeThi.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                String maBai = dsDeThi.get(i).getBaiDaNop();
                if (maBai == null) {
                    Toast.makeText(DanhSachDeActivity.this, "Chưa có kết quả!", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(DanhSachDeActivity.this, KetQuaActivity.class);
                    intent.putExtra("maBai", maBai);
                    startActivity(intent);
                }
                return true;
            }
        });
    }

    // Chạy mỗi khi màn hình hiện ra, kể cả khi quay về từ màn hình khác
    @Override
    protected void onResume() {
        super.onResume();
        taiDanhSach();
    }

    // Lấy danh sách đề từ server
    private void taiDanhSach() {
        GoiApi.goi(this, "GET", "/my-exams", null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                JSONArray data = ketQua.getJSONArray("data");
                dsDeThi.clear();
                for (int i = 0; i < data.length(); i++) {
                    dsDeThi.add(new DeThi(data.getJSONObject(i)));
                }
                adapter.notifyDataSetChanged();
                if (dsDeThi.isEmpty()) {
                    Toast.makeText(DanhSachDeActivity.this, "Bạn chưa được giao đề nào", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                Toast.makeText(DanhSachDeActivity.this, thongBao, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Báo server bắt đầu một lượt thi, server trả về mã bài làm
    private void batDauThi(DeThi deThi) {
        HashMap<String, Object> duLieu = new HashMap<>();
        duLieu.put("assignmentId", deThi.getMaGiaoBai());

        GoiApi.goi(this, "POST", "/attempts/start", new JSONObject(duLieu), new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                moLamBai(ketQua.getJSONObject("data").getString("attemptId"));
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                Toast.makeText(DanhSachDeActivity.this, thongBao, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void moLamBai(String maBai) {
        Intent intent = new Intent(this, LamBaiActivity.class);
        intent.putExtra("maBai", maBai);
        startActivity(intent);
    }

    public void XemBaiGiang(View view) {
        Intent intent = new Intent(this, BaiGiangActivity.class);
        startActivity(intent);
    }

    public void DangXuat(View view) {
        GoiApi.token = "";
        finish();
    }
}
