package com.example.thitracnghiem;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

// Giáo viên thêm, sửa, xóa câu hỏi của từng môn (mở rộng từ bài ListView cơ bản)
public class QuanLyCauHoiActivity extends AppCompatActivity {
    TextView txtTenMon;
    EditText edNoiDung, edDapAnDung, edDiem;
    EditText[] edDapAn = new EditText[4];   // 4 ô đáp án A, B, C, D
    Button btnThem, btnCapNhat;
    ListView lvCauHoi;

    String[] chuCai = {"A", "B", "C", "D"};
    ArrayList<String> dsIdMon = new ArrayList<>();
    ArrayList<String> dsTenMon = new ArrayList<>();
    ArrayList<CauHoi> dsCauHoi = new ArrayList<>();
    ArrayList<String> dsHienThi = new ArrayList<>();
    ArrayAdapter<String> adapter;
    int viTriMon = 0;  // môn đang quản lý
    int pos = -1;      // câu hỏi đang chọn để sửa, -1 là chưa chọn
    String idSapXoa = "";  // câu đã nhấn giữ một lần, nhấn giữ lần nữa mới xóa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_cau_hoi);

        txtTenMon = findViewById(R.id.txtTenMon);
        edNoiDung = findViewById(R.id.edNoiDung);
        edDapAn[0] = findViewById(R.id.edA);
        edDapAn[1] = findViewById(R.id.edB);
        edDapAn[2] = findViewById(R.id.edC);
        edDapAn[3] = findViewById(R.id.edD);
        edDapAnDung = findViewById(R.id.edDapAnDung);
        edDiem = findViewById(R.id.edDiem);
        btnThem = findViewById(R.id.btnThem);
        btnCapNhat = findViewById(R.id.btnCapNhat);
        lvCauHoi = findViewById(R.id.lvCauHoi);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dsHienThi);
        lvCauHoi.setAdapter(adapter);

        // Bấm vào một câu: đưa nội dung lên các ô nhập để sửa
        lvCauHoi.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                CauHoi cauHoi = dsCauHoi.get(i);
                if (cauHoi.getDsDapAn().size() != 4) {
                    Toast.makeText(QuanLyCauHoiActivity.this,
                            "Ứng dụng chỉ sửa câu có 4 đáp án, hãy sửa trên web!", Toast.LENGTH_SHORT).show();
                    return;
                }
                pos = i;
                edNoiDung.setText(cauHoi.getNoiDung());
                for (int j = 0; j < 4; j++) {
                    edDapAn[j].setText(cauHoi.getDsDapAn().get(j).getNoiDung());
                }
                edDapAnDung.setText(chuCai[cauHoi.timDapAnDung()]);
                edDiem.setText(CauHoi.vietDiem(cauHoi.getDiem()));
            }
        });

        // Nhấn giữ một câu: lần đầu nhắc, lần hai mới xóa (vì xóa trên server là mất hẳn)
        lvCauHoi.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                CauHoi cauHoi = dsCauHoi.get(i);
                if (cauHoi.getId().equals(idSapXoa)) {
                    xoaCauHoi(cauHoi);
                } else {
                    idSapXoa = cauHoi.getId();
                    baoTin("Nhấn giữ lần nữa để xóa câu " + (i + 1));
                }
                return true;
            }
        });

        taiMonHoc();
    }

    private void baoTin(String noiDung) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show();
    }

    // Lấy các môn học của giáo viên
    private void taiMonHoc() {
        GoiApi.goi(this, "GET", "/subjects", null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                JSONArray data = ketQua.getJSONArray("data");
                for (int i = 0; i < data.length(); i++) {
                    JSONObject mon = data.getJSONObject(i);
                    dsIdMon.add(mon.getString("id"));
                    dsTenMon.add(mon.getString("code") + " - " + mon.getString("name"));
                }
                if (dsIdMon.isEmpty()) {
                    txtTenMon.setText("Chưa có môn học");
                } else {
                    taiCauHoi();
                }
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                baoTin(thongBao);
            }
        });
    }

    // Lấy các câu hỏi của môn đang chọn
    private void taiCauHoi() {
        txtTenMon.setText(dsTenMon.get(viTriMon));
        GoiApi.goi(this, "GET", "/questions?subjectId=" + dsIdMon.get(viTriMon), null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) throws JSONException {
                JSONArray data = ketQua.getJSONArray("data");
                dsCauHoi.clear();
                dsHienThi.clear();
                for (int i = 0; i < data.length(); i++) {
                    CauHoi cauHoi = new CauHoi(data.getJSONObject(i));
                    dsCauHoi.add(cauHoi);
                    dsHienThi.add("Câu " + (i + 1) + ": " + cauHoi.getNoiDung()
                            + "\nĐáp án: " + cauHoi.getDsDapAn().get(cauHoi.timDapAnDung()).getNhan()
                            + ", " + CauHoi.vietDiem(cauHoi.getDiem()) + " điểm");
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                baoTin(thongBao);
            }
        });
    }

    private void xoaONhap() {
        edNoiDung.setText("");
        for (EditText ed : edDapAn) {
            ed.setText("");
        }
        edDapAnDung.setText("");
        edDiem.setText("");
        pos = -1;
        idSapXoa = "";
    }

    // Đọc các ô nhập thành dữ liệu gửi server. Nhập sai thì báo lỗi và trả về null
    private HashMap<String, Object> docONhap() {
        String noiDung = edNoiDung.getText().toString().trim();
        String dung = edDapAnDung.getText().toString().trim().toUpperCase();

        // Tạo mảng đáp án và đếm xem có đáp án nào được đánh dấu đúng không
        JSONArray mangDapAn = new JSONArray();
        boolean thieu = noiDung.isEmpty();
        boolean coDapAnDung = false;
        for (int i = 0; i < 4; i++) {
            String dapAn = edDapAn[i].getText().toString().trim();
            if (dapAn.isEmpty()) {
                thieu = true;
            }
            if (chuCai[i].equals(dung)) {
                coDapAnDung = true;
            }
            HashMap<String, Object> dong = new HashMap<>();
            dong.put("label", chuCai[i]);
            dong.put("content", dapAn);
            dong.put("isCorrect", chuCai[i].equals(dung));
            mangDapAn.put(new JSONObject(dong));
        }

        if (thieu) {
            baoTin("Vui lòng nhập câu hỏi và đủ 4 đáp án!");
            return null;
        }
        if (!coDapAnDung) {
            baoTin("Đáp án đúng phải là A, B, C hoặc D!");
            return null;
        }

        double diem;
        try {
            diem = Double.parseDouble(edDiem.getText().toString());
        } catch (NumberFormatException e) {
            diem = 0; // bỏ trống hoặc không phải số
        }
        if (diem <= 0) {
            baoTin("Điểm phải lớn hơn 0!");
            return null;
        }

        HashMap<String, Object> duLieu = new HashMap<>();
        duLieu.put("content", noiDung);
        duLieu.put("points", diem);
        duLieu.put("options", mangDapAn);
        return duLieu;
    }

    public void Them(View view) {
        if (dsIdMon.isEmpty()) {
            baoTin("Chưa có môn học để thêm câu hỏi!");
            return;
        }
        HashMap<String, Object> duLieu = docONhap();
        if (duLieu != null) {
            duLieu.put("subjectId", dsIdMon.get(viTriMon));
            duLieu.put("difficulty", "MEDIUM"); // web bắt buộc có độ khó, ứng dụng dùng mức trung bình
            guiCauHoi("POST", "/questions", duLieu, "Đã thêm câu hỏi");
        }
    }

    public void CapNhat(View view) {
        if (pos == -1) {
            baoTin("Chọn 1 câu để sửa!");
            return;
        }
        HashMap<String, Object> duLieu = docONhap();
        if (duLieu != null) {
            // Gửi "options" thì server xóa đáp án cũ rồi tạo lại, làm mất lựa chọn
            // của học sinh đã thi. Vì vậy không đổi đáp án thì không gửi.
            if (!dapAnCoDoi(dsCauHoi.get(pos))) {
                duLieu.remove("options");
            }
            guiCauHoi("PUT", "/questions/" + dsCauHoi.get(pos).getId(), duLieu, "Đã cập nhật câu hỏi");
        }
    }

    // So sánh 4 ô đáp án và ô đáp án đúng với câu hỏi cũ
    private boolean dapAnCoDoi(CauHoi cauHoi) {
        for (int i = 0; i < 4; i++) {
            String dapAnMoi = edDapAn[i].getText().toString().trim();
            if (!dapAnMoi.equals(cauHoi.getDsDapAn().get(i).getNoiDung())) {
                return true;
            }
        }
        String dungMoi = edDapAnDung.getText().toString().trim().toUpperCase();
        return !dungMoi.equals(chuCai[cauHoi.timDapAnDung()]);
    }

    // Dùng chung cho thêm (POST) và sửa (PUT)
    private void guiCauHoi(String phuongThuc, String duongDan, HashMap<String, Object> duLieu, String thongBaoXong) {
        choPhepBam(false); // tránh bấm 2 lần làm thêm trùng câu
        GoiApi.goi(this, phuongThuc, duongDan, new JSONObject(duLieu), new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) {
                choPhepBam(true);
                baoTin(thongBaoXong);
                xoaONhap();
                taiCauHoi();
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                choPhepBam(true);
                baoTin(thongBao);
            }
        });
    }

    private void choPhepBam(boolean choPhep) {
        btnThem.setEnabled(choPhep);
        btnCapNhat.setEnabled(choPhep);
    }

    private void xoaCauHoi(CauHoi cauHoi) {
        GoiApi.goi(this, "DELETE", "/questions/" + cauHoi.getId(), null, new GoiApi.TraLoi() {
            @Override
            public void thanhCong(JSONObject ketQua) {
                baoTin("Đã xóa câu hỏi");
                xoaONhap();
                taiCauHoi();
            }

            @Override
            public void thatBai(String maLoi, String thongBao) {
                // Server không cho xóa câu hỏi đang nằm trong đề thi
                if (maLoi.equals("INTERNAL_ERROR")) {
                    thongBao = "Không xóa được, câu hỏi có thể đang dùng trong đề thi!";
                }
                baoTin(thongBao);
            }
        });
    }

    // Chuyển sang môn kế tiếp, hết thì quay về môn đầu
    public void DoiMon(View view) {
        if (dsIdMon.isEmpty()) {
            return;
        }
        viTriMon++;
        if (viTriMon == dsIdMon.size()) {
            viTriMon = 0;
        }
        xoaONhap();
        taiCauHoi();
    }

    public void DangXuat(View view) {
        GoiApi.token = "";
        finish();
    }
}
