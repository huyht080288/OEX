package com.example.thitracnghiem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

// Kiểm thử phần đọc JSON của server
public class DocJsonTest {

    private DeThi taoDe(String trangThai, int daThi, String dangLam) throws JSONException {
        return new DeThi(new JSONObject("{\"assignmentId\":\"g1\",\"attemptCount\":" + daThi
                + ",\"maxAttempts\":2,\"inProgressAttemptId\":" + dangLam + ",\"lastCompletedAttemptId\":null,"
                + "\"exam\":{\"title\":\"Đề 1\",\"subjectName\":\"Môn 1\",\"status\":\"" + trangThai
                + "\",\"durationMinutes\":60}}"));
    }

    @Test
    public void docCauHoi_cuaGiaoVien() throws JSONException {
        CauHoi cauHoi = new CauHoi(new JSONObject("{\"id\":\"c1\",\"content\":\"2 + 2?\",\"points\":1.5,\"options\":["
                + "{\"id\":\"a\",\"label\":\"A\",\"content\":\"3\",\"isCorrect\":false},"
                + "{\"id\":\"b\",\"label\":\"B\",\"content\":\"4\",\"isCorrect\":true}]}"));
        assertEquals("2 + 2?", cauHoi.getNoiDung());
        assertEquals(2, cauHoi.getDsDapAn().size());
        assertEquals(1, cauHoi.timDapAnDung());
    }

    @Test
    public void docCauHoi_cuaHocSinh_khongBietDapAnDung() throws JSONException {
        CauHoi cauHoi = new CauHoi(new JSONObject("{\"id\":\"c1\",\"content\":\"2 + 2?\",\"points\":1,\"options\":["
                + "{\"id\":\"a\",\"label\":\"A\",\"content\":\"3\"}]}"));
        assertEquals(-1, cauHoi.timDapAnDung());
    }

    @Test
    public void deThi_conLuot() throws JSONException {
        DeThi de = taoDe("PUBLISHED", 1, "null");
        assertTrue(de.conLuotThi());
        assertNull(de.getBaiDangLam());
        assertTrue(de.getThongTin().contains("Có thể làm bài"));
    }

    @Test
    public void deThi_hetLuot_daDong_dangLam() throws JSONException {
        assertFalse(taoDe("PUBLISHED", 2, "null").conLuotThi());
        assertFalse(taoDe("CLOSED", 0, "null").conLuotThi());
        assertEquals("b1", taoDe("PUBLISHED", 0, "\"b1\"").getBaiDangLam());
    }

    @Test
    public void vietDiem_boSoKhongThua() {
        assertEquals("2", CauHoi.vietDiem(2.0));
        assertEquals("1.5", CauHoi.vietDiem(1.5));
    }
}
