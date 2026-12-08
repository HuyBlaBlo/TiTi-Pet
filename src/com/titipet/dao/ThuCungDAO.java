package com.titipet.dao;

import com.titipet.connectDB.ConnectDB;
import com.titipet.entity.KhachHang;
import com.titipet.entity.ThuCung;
import com.titipet.entity.enums.LoaiThuCungApDung;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ThuCungDAO {
	/**
     * Lấy danh sách thú cưng hiển thị Card Grid kèm tìm kiếm Live Search
     * Lọc theo: Tên pet, tình trạng lông, tên chủ nuôi, số điện thoại
     */
    public List<ThuCung> layDanhSachCard(String tuKhoa) throws SQLException {
        List<ThuCung> list = new ArrayList<>();
        String kw = tuKhoa == null ? "" : tuKhoa.strip();
        // Chỉ lấy tối đa 20 thú cưng (mới nhất trước); từ khóa rỗng = danh sách mặc định
        String sql = """
            SELECT TOP (20) tc.maThuCung, tc.tenThuCung, tc.loaiThuCung, tc.canNang, 
                   tc.tinhTrangLong, tc.ghiChu,
                   kh.maKH, kh.hoTen, kh.soDienThoai
            FROM dbo.ThuCung tc
            LEFT JOIN dbo.KhachHang kh ON tc.maKH = kh.maKH
            WHERE (? = '' OR kh.soDienThoai LIKE ? OR kh.hoTen LIKE ? OR tc.tenThuCung LIKE ?)
            ORDER BY tc.maThuCung DESC
        """;

        Connection con = getActiveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            String pattern = "%" + kw + "%";
            stmt.setString(1, kw);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapThuCung(rs));
                }
            }
        }
        return list;
    }
    
    /**
     * Tìm kiếm thú cưng theo mã
     */
    public Optional<ThuCung> timTheoMa(String maThuCung) throws SQLException {
        String sql = """
            SELECT tc.maThuCung, tc.tenThuCung, tc.loaiThuCung, tc.canNang, 
                   tc.tinhTrangLong, tc.ghiChu,
                   kh.maKH, kh.hoTen, kh.soDienThoai
            FROM dbo.ThuCung tc
            LEFT JOIN dbo.KhachHang kh ON tc.maKH = kh.maKH
            WHERE tc.maThuCung = ?
        """;

        Connection con = getActiveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maThuCung);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapThuCung(rs));
                }
            }
        }
        return Optional.empty();
    }
    
    /**
     * Thêm mới thú cưng vào cơ sở dữ liệu
     */
    public boolean themThuCung(ThuCung tc) throws SQLException {
        String sql = """
            INSERT INTO dbo.ThuCung (maThuCung, maKH, tenThuCung, loaiThuCung, canNang, tinhTrangLong, ghiChu)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        Connection con = getActiveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tc.getMaThuCung());
            stmt.setString(2, tc.getChuNuoi() != null ? tc.getChuNuoi().getMaKH() : null);
            stmt.setString(3, tc.getTenThuCung());
            stmt.setString(4, tc.getLoaiThuCung() != null ? tc.getLoaiThuCung().name() : LoaiThuCungApDung.CHO.name());
            setCanNang(stmt, 5, tc.getCanNang());
            stmt.setString(6, tc.getTinhTrangLong());
            stmt.setString(7, tc.getGhiChu());

            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Cập nhật hồ sơ thông tin thú cưng
     */
    public boolean capNhatThuCung(ThuCung tc) throws SQLException {
        String sql = """
            UPDATE dbo.ThuCung
            SET maKH = ?, tenThuCung = ?, loaiThuCung = ?, canNang = ?, tinhTrangLong = ?, ghiChu = ?
            WHERE maThuCung = ?
        """;

        Connection con = getActiveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, tc.getChuNuoi() != null ? tc.getChuNuoi().getMaKH() : null);
            stmt.setString(2, tc.getTenThuCung());
            stmt.setString(3, tc.getLoaiThuCung() != null ? tc.getLoaiThuCung().name() : LoaiThuCungApDung.CHO.name());
            setCanNang(stmt, 4, tc.getCanNang());
            stmt.setString(5, tc.getTinhTrangLong());
            stmt.setString(6, tc.getGhiChu());
            stmt.setString(7, tc.getMaThuCung());

            return stmt.executeUpdate() > 0;
        }
    }
    
    /** Danh sách thú cưng thuộc một khách hàng (chỉ thú cưng của đúng chủ nuôi này). */
    public List<ThuCung> layTheoKhachHang(String maKH) throws SQLException {
        List<ThuCung> list = new ArrayList<>();
        String sql = """
            SELECT tc.maThuCung, tc.tenThuCung, tc.loaiThuCung, tc.canNang,
                   tc.tinhTrangLong, tc.ghiChu,
                   kh.maKH, kh.hoTen, kh.soDienThoai
            FROM dbo.ThuCung tc
            JOIN dbo.KhachHang kh ON tc.maKH = kh.maKH
            WHERE tc.maKH = ?
            ORDER BY tc.tenThuCung, tc.maThuCung
        """;
        try (PreparedStatement stmt = getActiveConnection().prepareStatement(sql)) {
            stmt.setString(1, maKH);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapThuCung(rs));
            }
        }
        return list;
    }

    /** Kiểm tra thú cưng có thuộc đúng khách hàng hay không (kiểm tra tại tầng dữ liệu). */
    public boolean thuocKhachHang(String maThuCung, String maKH) throws SQLException {
        if (maThuCung == null || maKH == null) return false;
        String sql = "SELECT 1 FROM dbo.ThuCung WHERE maThuCung = ? AND maKH = ?";
        try (PreparedStatement stmt = getActiveConnection().prepareStatement(sql)) {
            stmt.setString(1, maThuCung);
            stmt.setString(2, maKH);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Tự động sinh mã kế tiếp: PET001, PET002...
     */
    public String phatSinhMaThuCungTuDong() throws SQLException {
        // Lấy số lớn nhất theo GIÁ TRỊ SỐ (không sắp theo chuỗi: "PET99" > "PET100" khi so chuỗi)
        String sql = """
            SELECT MAX(TRY_CAST(SUBSTRING(maThuCung, 4, 20) AS INT))
            FROM dbo.ThuCung WHERE maThuCung LIKE 'PET%'
            """;
        Connection con = getActiveConnection();
        try (Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int max = rs.getInt(1); // NULL -> 0
                return String.format("PET%03d", max + 1);
            }
        }
        return "PET001";
    }
    
 // --- HÀM TRỢ GIÚP ÁNH XẠ VÀ KẾT NỐI ---
    /** Cân nặng chưa biết (<= 0 trong entity) được lưu NULL, không lưu số giả. */
    private static void setCanNang(PreparedStatement stmt, int index, double canNang) throws SQLException {
        if (canNang > 0) stmt.setBigDecimal(index, java.math.BigDecimal.valueOf(canNang));
        else stmt.setNull(index, Types.DECIMAL);
    }

    private ThuCung mapThuCung(ResultSet rs) throws SQLException {
        KhachHang chuNuoi = new KhachHang();
        chuNuoi.setMaKH(rs.getString("maKH"));
        chuNuoi.setHoTen(rs.getString("hoTen"));
        chuNuoi.setSoDienThoai(rs.getString("soDienThoai"));

        String rawLoai = rs.getString("loaiThuCung");
        LoaiThuCungApDung loai = "MEO".equalsIgnoreCase(rawLoai) ? LoaiThuCungApDung.MEO : LoaiThuCungApDung.CHO;

        return new ThuCung(
                rs.getString("maThuCung"),
                rs.getString("tenThuCung"),
                loai,
                rs.getDouble("canNang"),
                rs.getString("tinhTrangLong"),
                rs.getString("ghiChu"),
                chuNuoi
        );
    }
    
    private Connection getActiveConnection() throws SQLException {
        Connection con = ConnectDB.getConnection();
        if (con == null || con.isClosed()) {
            ConnectDB.getInstance().connect();
            con = ConnectDB.getConnection();
        }
        return con;
    }
}
