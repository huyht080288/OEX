package com.example.thitracnghiem;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

// Hiện điểm do server chấm và xem lại từng câu
public class KetQuaActivity extends AppCompatActivity {
    TextView txtTenDe, txtDiem, txtSoCauDung;
    ListView lvXemLai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ket_qua);

        txtTenDe = findViewById(R.id.txtTenDe);
        txtDiem = findViewById(R.id.txtDiem);
        txtSoCauDung = findViewById(R.id.txtSoCauDung);
        lvXemLai = findViewById(R.id.lvXemLai);

        // Nhận mã bài làm được gửi từ màn hình trước
        String maBai = getIntent().getStringExtra("maBai");
        GoiApi.goi(this, "GET", "/attempts/" + maBai + "/result", null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                hienKetQua(ketQua.getJSONObject("data"));
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                Toast.makeText(KetQuaActivity.this, thongBao, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void hienKetQua(JSONObject data) throws JSONException {
        txtTenDe.setText(data.getString("examTitle"));
        txtDiem.setText(CauHoi.vietDiem(data.getDouble("score")) + "/"
                + CauHoi.vietDiem(data.getDouble("maxScore")) + " điểm");

        String soCauDung = "Đúng " + data.getInt("correctCount") + "/" + data.getInt("totalQuestions") + " câu";
        if (data.getString("status").equals("EXPIRED")) {
            soCauDung = soCauDung + " (hết giờ, tự nộp)";
        }
        txtSoCauDung.setText(soCauDung);

        ArrayList<String> dsXemLai = new ArrayList<>();
        JSONArray review = data.getJSONArray("review");
        for (int i = 0; i < review.length(); i++) {
            JSONObject cau = review.getJSONObject(i);
            String dong = "Câu " + (i + 1) + ": " + cau.getString("content");
            if (cau.isNull("selectedOption")) {
                dong = dong + "\nBạn chưa trả lời";
            } else {
                dong = dong + "\nBạn chọn: " + vietDapAn(cau.getJSONObject("selectedOption"));
            }
            if (cau.getBoolean("isCorrect")) {
                dong = dong + "\n✔ Đúng";
            } else {
                dong = dong + "\n✘ Sai. Đáp án đúng: " + vietDapAn(cau.getJSONObject("correctOption"));
            }
            dsXemLai.add(dong);
        }
        if (dsXemLai.isEmpty()) {
            dsXemLai.add("Giáo viên không cho xem đáp án của đề này.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dsXemLai);
        lvXemLai.setAdapter(adapter);
    }

    // Ví dụ: "B. Paris"
    private String vietDapAn(JSONObject dapAn) throws JSONException {
        return dapAn.getString("label") + ". " + dapAn.getString("content");
    }

    public void VeDanhSach(View view) {
        finish();
    }
}
