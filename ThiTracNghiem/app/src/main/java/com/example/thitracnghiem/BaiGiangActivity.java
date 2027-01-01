package com.example.thitracnghiem;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

// Học sinh xem bài giảng của các môn có đề được giao
public class BaiGiangActivity extends AppCompatActivity {
    ListView lvBaiGiang;
    ArrayList<String> dsTieuDe = new ArrayList<>();
    ArrayList<String> dsNoiDung = new ArrayList<>();
    ArrayList<String> dsHienThi = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bai_giang);

        lvBaiGiang = findViewById(R.id.lvBaiGiang);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dsHienThi);
        lvBaiGiang.setAdapter(adapter);

        // Bấm vào một bài: mở hộp thoại để đọc nội dung
        lvBaiGiang.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                new AlertDialog.Builder(BaiGiangActivity.this)
                        .setTitle(dsTieuDe.get(i))
                        .setMessage(dsNoiDung.get(i))
                        .setPositiveButton("Đóng", null)
                        .show();
            }
        });

        taiBaiGiang();
    }

    // Lấy bài giảng từ server
    private void taiBaiGiang() {
        GoiApi.goi(this, "GET", "/my-lectures", null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                JSONArray data = ketQua.getJSONArray("data");
                for (int i = 0; i < data.length(); i++) {
                    JSONObject bai = data.getJSONObject(i);
                    dsTieuDe.add(bai.getString("title"));
                    dsNoiDung.add(bai.getString("content"));
                    dsHienThi.add(bai.getString("title") + "\n" + bai.getString("subjectName"));
                }
                adapter.notifyDataSetChanged();
                if (dsHienThi.isEmpty()) {
                    Toast.makeText(BaiGiangActivity.this, "Chưa có bài giảng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                Toast.makeText(BaiGiangActivity.this, thongBao, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void VeDanhSach(View view) {
        finish();
    }
}
