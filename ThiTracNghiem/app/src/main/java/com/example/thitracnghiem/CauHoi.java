package com.example.thitracnghiem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

// Một câu hỏi trắc nghiệm (giống lớp City trong bài ListView nâng cao)
public class CauHoi {
    private String id;
    private String noiDung;
    private double diem;
    private ArrayList<DapAn> dsDapAn;

    // Tạo câu hỏi từ JSON của server
    public CauHoi(JSONObject json) throws JSONException {
        id = json.getString("id");
        noiDung = json.getString("content");
        diem = json.getDouble("points");
        dsDapAn = new ArrayList<>();
        JSONArray mang = json.getJSONArray("options");
        for (int i = 0; i < mang.length(); i++) {
            dsDapAn.add(new DapAn(mang.getJSONObject(i)));
        }
    }

    public String getId() {
        return id;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public double getDiem() {
        return diem;
    }

    public ArrayList<DapAn> getDsDapAn() {
        return dsDapAn;
    }

    // Vị trí đáp án đúng, -1 là không có
    public int timDapAnDung() {
        for (int i = 0; i < dsDapAn.size(); i++) {
            if (dsDapAn.get(i).isDung()) {
                return i;
            }
        }
        return -1;
    }

    // Đổi điểm sang chữ: 2.0 thành "2", 1.5 vẫn là "1.5"
    public static String vietDiem(double diem) {
        if (diem == (int) diem) {
            return String.valueOf((int) diem);
        }
        return String.valueOf(diem);
    }
}
