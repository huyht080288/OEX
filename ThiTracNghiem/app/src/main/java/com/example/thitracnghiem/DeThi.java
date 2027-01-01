package com.example.thitracnghiem;

import org.json.JSONException;
import org.json.JSONObject;

// Một đề thi được giao cho học sinh
public class DeThi {
    private String maGiaoBai;     // mã của lần giao đề cho học sinh này
    private String tenDe;
    private String monHoc;
    private String trangThai;     // PUBLISHED là đang mở
    private int soPhut;
    private int soLuotDaThi;
    private int soLuotToiDa;
    private String baiDangLam;    // mã bài đang làm dở, null là không có
    private String baiDaNop;      // mã bài đã nộp gần nhất, null là không có

    // Tạo đề thi từ JSON của server
    public DeThi(JSONObject json) throws JSONException {
        JSONObject exam = json.getJSONObject("exam");
        maGiaoBai = json.getString("assignmentId");
        tenDe = exam.getString("title");
        monHoc = exam.getString("subjectName");
        trangThai = exam.getString("status");
        soPhut = exam.getInt("durationMinutes");
        soLuotDaThi = json.getInt("attemptCount");
        soLuotToiDa = json.getInt("maxAttempts");
        if (!json.isNull("inProgressAttemptId")) {
            baiDangLam = json.getString("inProgressAttemptId");
        }
        if (!json.isNull("lastCompletedAttemptId")) {
            baiDaNop = json.getString("lastCompletedAttemptId");
        }
    }

    public String getMaGiaoBai() {
        return maGiaoBai;
    }

    public String getTenDe() {
        return tenDe;
    }

    public String getBaiDangLam() {
        return baiDangLam;
    }

    public String getBaiDaNop() {
        return baiDaNop;
    }

    // Còn được bắt đầu lượt thi mới hay không
    public boolean conLuotThi() {
        return trangThai.equals("PUBLISHED") && soLuotDaThi < soLuotToiDa;
    }

    // Dòng chữ nhỏ dưới tên đề trong ListView
    public String getThongTin() {
        String tinhTrang;
        if (baiDangLam != null) {
            tinhTrang = "Đang làm dở";
        } else if (!trangThai.equals("PUBLISHED")) {
            tinhTrang = "Đã đóng";
        } else if (conLuotThi()) {
            tinhTrang = "Có thể làm bài";
        } else {
            tinhTrang = "Hết lượt thi";
        }
        return monHoc + "\n" + soPhut + " phút, đã thi " + soLuotDaThi + "/" + soLuotToiDa
                + " lượt\n" + tinhTrang;
    }
}
