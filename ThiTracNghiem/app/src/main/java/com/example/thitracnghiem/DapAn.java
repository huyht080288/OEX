package com.example.thitracnghiem;

import org.json.JSONException;
import org.json.JSONObject;

// Một đáp án của câu hỏi
public class DapAn {
    private String id;
    private String nhan;      // A, B, C, D...
    private String noiDung;
    private boolean dung;     // chỉ giáo viên nhận được, học sinh luôn là false

    // Tạo đáp án từ JSON của server
    public DapAn(JSONObject json) throws JSONException {
        id = json.getString("id");
        nhan = json.getString("label");
        noiDung = json.getString("content");
        dung = json.optBoolean("isCorrect", false);
    }

    public String getId() {
        return id;
    }

    public String getNhan() {
        return nhan;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public boolean isDung() {
        return dung;
    }
}
