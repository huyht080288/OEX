package com.example.thitracnghiem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

// Học sinh làm bài, mỗi lần hiện một câu hỏi
public class LamBaiActivity extends AppCompatActivity implements View.OnClickListener {
    TextView txtTenDe, txtHetGio, txtSoCau, txtCauHoi;

    // Mảng id của các nút đáp án (cách làm giống bài ImageView).
    // Web cho phép tối đa 6 đáp án, câu nào ít hơn thì ẩn nút thừa.
    private int[] dsNutDapAn = {R.id.btnA, R.id.btnB, R.id.btnC, R.id.btnD, R.id.btnE, R.id.btnF};

    String maBai;
    ArrayList<CauHoi> dsCauHoi = new ArrayList<>();
    int cauHienTai = 0;
    String[] daChon;            // id đáp án đã chọn của từng câu, null là chưa chọn
    boolean daCanhBao = false;  // đã nhắc còn câu chưa làm hay chưa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lam_bai);

        txtTenDe = findViewById(R.id.txtTenDe);
        txtHetGio = findViewById(R.id.txtHetGio);
        txtSoCau = findViewById(R.id.txtSoCau);
        txtCauHoi = findViewById(R.id.txtCauHoi);
        for (int id : dsNutDapAn) {
            Button btn = findViewById(id);
            btn.setOnClickListener(this);
        }

        maBai = getIntent().getStringExtra("maBai");
        taiBaiLam();
    }

    // Lấy câu hỏi và các đáp án đã chọn trước đó (nếu đang làm dở)
    private void taiBaiLam() {
        GoiApi.goi(this, "GET", "/attempts/" + maBai, null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                JSONObject data = ketQua.getJSONObject("data");
                txtTenDe.setText(data.getString("examTitle"));

                // Server gửi giờ quốc tế (UTC), đổi sang giờ của điện thoại
                String gio = Instant.parse(data.getString("expiresAt"))
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("HH:mm"));
                txtHetGio.setText("Hết giờ lúc " + gio);

                JSONArray mangCauHoi = data.getJSONArray("questions");
                JSONObject dapAnCu = data.getJSONObject("answers");
                daChon = new String[mangCauHoi.length()];
                for (int i = 0; i < mangCauHoi.length(); i++) {
                    CauHoi cauHoi = new CauHoi(mangCauHoi.getJSONObject(i));
                    dsCauHoi.add(cauHoi);
                    if (!dapAnCu.isNull(cauHoi.getId())) {
                        daChon[i] = dapAnCu.getString(cauHoi.getId());
                    }
                }

                // Có dữ liệu rồi mới hiện phần làm bài
                findViewById(R.id.khungLamBai).setVisibility(View.VISIBLE);
                hienCauHoi();
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                // Bài hết giờ khi đang bỏ dở: server đã tự chấm, chuyển sang xem kết quả
                if (maLoi.equals("VALIDATION_ERROR")) {
                    moKetQua();
                } else {
                    Toast.makeText(LamBaiActivity.this, thongBao, Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }

    // Hiện câu hỏi hiện tại lên màn hình
    private void hienCauHoi() {
        CauHoi cauHoi = dsCauHoi.get(cauHienTai);
        txtSoCau.setText("Câu " + (cauHienTai + 1) + "/" + dsCauHoi.size()
                + " (" + CauHoi.vietDiem(cauHoi.getDiem()) + " điểm)");
        txtCauHoi.setText(cauHoi.getNoiDung());

        for (int i = 0; i < dsNutDapAn.length; i++) {
            Button btn = findViewById(dsNutDapAn[i]);
            if (i < cauHoi.getDsDapAn().size()) {
                DapAn dapAn = cauHoi.getDsDapAn().get(i);
                btn.setVisibility(View.VISIBLE);
                btn.setText(dapAn.getNhan() + ". " + dapAn.getNoiDung());
                if (dapAn.getId().equals(daChon[cauHienTai])) {
                    btn.setBackgroundResource(R.drawable.bg_dap_an_chon);
                } else {
                    btn.setBackgroundResource(R.drawable.bg_dap_an);
                }
            } else {
                btn.setVisibility(View.GONE);
            }
        }
    }

    // Bấm vào một nút đáp án: ghi nhớ, tô màu và lưu lên server
    @Override
    public void onClick(View view) {
        for (int i = 0; i < dsNutDapAn.length; i++) {
            if (view.getId() == dsNutDapAn[i]) {
                daChon[cauHienTai] = dsCauHoi.get(cauHienTai).getDsDapAn().get(i).getId();
            }
        }
        hienCauHoi();
        luuBai(false);
    }

    // Gửi các đáp án lên server. nopLuon = true thì lưu xong sẽ nộp bài
    private void luuBai(boolean nopLuon) {
        JSONArray mang = new JSONArray();
        for (int i = 0; i < daChon.length; i++) {
            HashMap<String, Object> dong = new HashMap<>();
            dong.put("questionId", dsCauHoi.get(i).getId());
            if (daChon[i] == null) {
                dong.put("selectedOptionId", JSONObject.NULL);
            } else {
                dong.put("selectedOptionId", daChon[i]);
            }
            mang.put(new JSONObject(dong));
        }
        HashMap<String, Object> duLieu = new HashMap<>();
        duLieu.put("answers", mang);

        GoiApi.goi(this, "PUT", "/attempts/" + maBai + "/answers", new JSONObject(duLieu), new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) {
                if (nopLuon) {
                    guiNopBai();
                }
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                baoLoi(maLoi, thongBao);
            }
        });
    }

    private void guiNopBai() {
        GoiApi.goi(this, "POST", "/attempts/" + maBai + "/submit", null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) {
                moKetQua();
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                baoLoi(maLoi, thongBao);
            }
        });
    }

    private void baoLoi(String maLoi, String thongBao) {
        Toast.makeText(this, thongBao, Toast.LENGTH_SHORT).show();
        if (maLoi.equals("ATTEMPT_EXPIRED")) {
            moKetQua(); // hết giờ, server đã tự chấm bài
        }
    }

    private void moKetQua() {
        Intent intent = new Intent(this, KetQuaActivity.class);
        intent.putExtra("maBai", maBai);
        startActivity(intent);
        finish(); // đóng màn hình làm bài để không quay lại bài đã nộp
    }

    public void CauTruoc(View view) {
        if (cauHienTai > 0) {
            cauHienTai--;
            hienCauHoi();
        } else {
            Toast.makeText(this, "Đây là câu đầu tiên", Toast.LENGTH_SHORT).show();
        }
    }

    public void CauSau(View view) {
        if (cauHienTai < dsCauHoi.size() - 1) {
            cauHienTai++;
            hienCauHoi();
        } else {
            Toast.makeText(this, "Đây là câu cuối cùng", Toast.LENGTH_SHORT).show();
        }
    }

    public void NopBai(View view) {
        int chuaLam = 0;
        for (String chon : daChon) {
            if (chon == null) {
                chuaLam++;
            }
        }

        // Còn câu chưa làm thì nhắc một lần, bấm lần nữa mới nộp
        if (chuaLam > 0 && !daCanhBao) {
            daCanhBao = true;
            Toast.makeText(this, "Còn " + chuaLam + " câu chưa làm. Bấm lần nữa để nộp.", Toast.LENGTH_LONG).show();
            return;
        }
        luuBai(true);
    }
}
