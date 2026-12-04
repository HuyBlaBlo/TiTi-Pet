package com.titipet.dao;

import com.titipet.connectDB.ConnectDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Truy vấn chỉ đọc để đếm số thông báo hiển thị trên chuông của thanh trên cùng.
 * Điều kiện lọc giữ giống các màn hình nguồn (Chốt ca, Trang chủ) để số đếm khớp với danh sách.
 */
public class ThongBaoDAO {

    /** Phiếu kết ca đang chờ quản lý duyệt (cùng điều kiện với PhieuKetCaDAO.layPhieuChoDuyet). */
    public int demPhieuKetCaChoDuyet() throws SQLException {
        return demMotSo("""
                SELECT COUNT(*)
                FROM dbo.PhieuKetCa p
                JOIN dbo.CaLamViec c ON c.maCa = p.maCa
                WHERE p.trangThaiDuyet = 'CHO_DUYET'
                  AND c.trangThai = 'CHO_XAC_NHAN'
                """, null, 0);
    }

    /**
     * Sản phẩm đang kinh doanh có tồn kho chạm ngưỡng cảnh báo, hoặc thức ăn sắp/đã hết hạn
     * (cùng điều kiện với TrangChuDAO.layCanhBaoKho nhưng không giới hạn số dòng).
     */
    public int demSanPhamCanhBaoKho(LocalDate ngay, int soNgayCanhBaoHan) throws SQLException {
        return demMotSo("""
                SELECT COUNT(*)
                FROM dbo.SanPham sp
                LEFT JOIN dbo.ThucAn ta ON ta.maSanPham = sp.maSanPham
                WHERE sp.dangKinhDoanh = 1
                  AND (sp.soLuongTonKho <= sp.nguongCanhBaoTon OR ta.hanSuDung <= ?)
                """, Date.valueOf(ngay.plusDays(soNgayCanhBaoHan)), 1);
    }

    /** Lịch hẹn trong ngày còn ở trạng thái chờ tiếp nhận (như số "lịch chờ" ở Trang chủ). */
    public int demLichHenChoTiepNhan(LocalDate ngay) throws SQLException {
        try (Connection con = ConnectDB.getInstance().moKetNoiMoi();
             PreparedStatement ps = con.prepareStatement("""
                     SELECT COUNT(*) FROM dbo.LichHen
                     WHERE thoiGianHen >= ? AND thoiGianHen < ?
                       AND trangThai = 'CHO_TIEP_NHAN'
                     """)) {
            ps.setTimestamp(1, Timestamp.valueOf(ngay.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(ngay.plusDays(1).atStartOfDay()));
            return docSo(ps);
        }
    }

    private int demMotSo(String sql, Date thamSoNgay, int viTri) throws SQLException {
        try (Connection con = ConnectDB.getInstance().moKetNoiMoi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (thamSoNgay != null) ps.setDate(viTri, thamSoNgay);
            return docSo(ps);
        }
    }

    private static int docSo(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
