
package com.titipet.dao;

import com.titipet.connectDB.ConnectDB;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;
import java.util.UUID;

/**
 * DAO quản lý ca làm việc.
 * Tổng hợp doanh thu từ UC008 và tiền hoàn từ UC002.
 * Không xử lý giao diện hoặc nghiệp vụ tại đây.
 */
public class CaLamViecDAO {

    /** Doc trang thai ca hien tai. Quan ly thay ca dang mo cua cua hang;
     * thu ngan thay ca cua chinh minh. */
    public boolean coCaDangMo(String maNV, boolean quanLy) throws SQLException {
        String sql = """
            SELECT TOP 1 1 FROM dbo.CaLamViec
            WHERE trangThai = 'DANG_MO' AND (? = 1 OR maNV = ?)
            """;
        synchronized (ConnectDB.class) {
            Connection con = ketNoi();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, quanLy ? 1 : 0);
                ps.setString(2, maNV);
                try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
            }
        }
    }
    public String moCa(
        String maNV,
        BigDecimal tienDauCa
) throws SQLException {

    if (maNV == null || maNV.isBlank()) {
        throw new IllegalArgumentException(
            "Không xác định được nhân viên."
        );
    }

    if (tienDauCa == null || tienDauCa.signum() < 0) {
        throw new IllegalArgumentException(
            "Tiền đầu ca không hợp lệ."
        );
    }

    String maCa = "CA" +
        UUID.randomUUID().toString()
            .replace("-", "")
            .substring(0, 18);

    String sql = """
        INSERT INTO dbo.CaLamViec
        (
            maCa,
            maNV,
            thoiGianBatDau,
            tienDauCa,
            trangThai
        )
        VALUES (?, ?, SYSDATETIME(), ?, 'CHO_DUYET_MO')
        """;

    synchronized (ConnectDB.class) {
        Connection con = ketNoi();
        boolean autoCommit = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            // Không cho một nhân viên có hai ca cùng lúc (chờ duyệt, đang mở, chờ xác nhận kết ca).
            String check = """
                SELECT TOP 1 maCa, trangThai
                FROM dbo.CaLamViec WITH (UPDLOCK, HOLDLOCK)
                WHERE maNV = ?
                  AND trangThai IN ('CHO_DUYET_MO','DANG_MO','CHO_XAC_NHAN')
                """;

            try (PreparedStatement ps =
                    con.prepareStatement(check)) {

                ps.setString(1, maNV);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException(
                            "Nhân viên đã có ca chưa kết thúc ("
                            + rs.getString("trangThai") + "): "
                            + rs.getString("maCa")
                        );
                    }
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(sql)) {

                ps.setString(1, maCa);
                ps.setString(2, maNV);
                ps.setBigDecimal(3, tienDauCa);

                ps.executeUpdate();
            }

            con.commit();
            return maCa;

        } catch (SQLException e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(autoCommit);
        }
    }
}
    /** Trạng thái ca gần nhất của nhân viên (null nếu chưa từng có ca). */
    public record TrangThaiCaMoiNhat(String maCa, String trangThai, String lyDoTuChoi) {}

    public TrangThaiCaMoiNhat layTrangThaiMoiNhat(String maNV) throws SQLException {
        String sql = """
            SELECT TOP 1 maCa, trangThai, lyDoTuChoiMo
            FROM dbo.CaLamViec
            WHERE maNV = ?
            ORDER BY thoiGianBatDau DESC, maCa DESC
            """;
        synchronized (ConnectDB.class) {
            Connection con = ketNoi();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next()
                        ? new TrangThaiCaMoiNhat(rs.getString(1), rs.getString(2), rs.getString(3))
                        : null;
                }
            }
        }
    }

    /** Yêu cầu mở ca đang chờ quản lý duyệt. */
    public record YeuCauMoCa(String maCa, String maNV, String tenNV,
                             BigDecimal tienDauCa, java.time.LocalDateTime thoiGianYeuCau) {
        @Override public String toString() {
            return maCa + " - " + tenNV + " (" + maNV + ")";
        }
    }

    public java.util.List<YeuCauMoCa> layYeuCauMoCaChoDuyet() throws SQLException {
        String sql = """
            SELECT c.maCa, c.maNV, n.hoTen, c.tienDauCa, c.thoiGianBatDau
            FROM dbo.CaLamViec c
            JOIN dbo.NhanVien n ON n.maNV = c.maNV
            WHERE c.trangThai = 'CHO_DUYET_MO'
            ORDER BY c.thoiGianBatDau
            """;
        java.util.List<YeuCauMoCa> ds = new java.util.ArrayList<>();
        synchronized (ConnectDB.class) {
            Connection con = ketNoi();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new YeuCauMoCa(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getBigDecimal(4), rs.getTimestamp(5).toLocalDateTime()));
                }
            }
        }
        return ds;
    }

    /**
     * Duyệt / từ chối mở ca. Người duyệt phải là Quản lý đang hoạt động và khác người mở ca.
     * Ghi người duyệt + thời điểm duyệt; duyệt xong ca mới sang DANG_MO.
     */
    public void duyetMoCa(String maCa, String maNguoiDuyet, boolean dongY, String lyDo)
            throws SQLException {
        synchronized (ConnectDB.class) {
            Connection con = ketNoi();
            boolean autoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement("""
                        SELECT 1 FROM dbo.NhanVien
                        WHERE maNV = ? AND vaiTro = 'QUAN_LY' AND dangHoatDong = 1
                        """)) {
                    ps.setString(1, maNguoiDuyet);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Chỉ Quản lý đang hoạt động được duyệt mở ca.");
                    }
                }
                String maNVMoCa;
                try (PreparedStatement ps = con.prepareStatement("""
                        SELECT maNV FROM dbo.CaLamViec WITH (UPDLOCK, HOLDLOCK)
                        WHERE maCa = ? AND trangThai = 'CHO_DUYET_MO'
                        """)) {
                    ps.setString(1, maCa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Yêu cầu mở ca không còn chờ duyệt.");
                        maNVMoCa = rs.getString(1);
                    }
                }
                if (maNVMoCa.equals(maNguoiDuyet))
                    throw new SQLException("Không được tự duyệt ca do chính mình mở.");
                try (PreparedStatement ps = con.prepareStatement("""
                        UPDATE dbo.CaLamViec SET
                          trangThai = ?, maNVDuyetMo = ?, thoiGianDuyetMo = SYSDATETIME(),
                          thoiGianBatDau = CASE WHEN ? = 1 THEN SYSDATETIME() ELSE thoiGianBatDau END,
                          lyDoTuChoiMo = ?
                        WHERE maCa = ? AND trangThai = 'CHO_DUYET_MO'
                        """)) {
                    ps.setString(1, dongY ? "DANG_MO" : "TU_CHOI_MO");
                    ps.setString(2, maNguoiDuyet);
                    ps.setInt(3, dongY ? 1 : 0);
                    ps.setString(4, dongY ? null : lyDo);
                    ps.setString(5, maCa);
                    if (ps.executeUpdate() != 1) throw new SQLException("Không cập nhật được ca.");
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    public record TongHopCa(
            String maCa,
            String maNV,
            String trangThai,
            BigDecimal tienDauCa,
            BigDecimal doanhThuTienMat,
            BigDecimal doanhThuCK,
            BigDecimal doanhThuQuaSan,
            long soHoaDon,
            long hoaDonChuaPhanLoai,
            BigDecimal hoanTienMat,
            BigDecimal hoanTienCK) {

        // Tiền mặt dự kiến sau khi trừ tiền hoàn UC002
        public BigDecimal tienMatDuKien() {
            return tienDauCa
                    .add(doanhThuTienMat)
                    .subtract(hoanTienMat);
        }

        // Doanh thu chuyển khoản sau hoàn tiền
        public BigDecimal doanhThuCKThuan() {
            return doanhThuCK.subtract(hoanTienCK);
        }
    }

    public Optional<TongHopCa> timCaHienTai(String maNV)
            throws SQLException {

        Connection con = ketNoi();

        synchronized (ConnectDB.class) {

            String sql = """
                SELECT TOP 1 c.maCa
                FROM dbo.CaLamViec c
                WHERE c.maNV = ?
                  AND (c.trangThai IN ('CHO_DUYET_MO','DANG_MO','CHO_XAC_NHAN')
                       OR (c.trangThai = 'TU_CHOI_MO' AND NOT EXISTS (
                            SELECT 1 FROM dbo.CaLamViec x
                            WHERE x.maNV = c.maNV
                              AND x.thoiGianBatDau > c.thoiGianBatDau)))
                ORDER BY c.thoiGianBatDau DESC
                """;

            try (PreparedStatement ps =
                         con.prepareStatement(sql)) {

                ps.setString(1, maNV);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return Optional.empty();
                    }

                    return Optional.ofNullable(
                            docTongHop(con, rs.getString(1))
                    );
                }
            }
        }
    }

    static TongHopCa docTongHop(
            Connection con,
            String maCa) throws SQLException {

        String sql = """
            SELECT
                c.maCa,
                c.maNV,
                c.trangThai,
                c.tienDauCa,

                COUNT_BIG(h.maHoaDon) AS soHoaDon,

                COALESCE(SUM(
                    CASE
                        WHEN h.phuongThucThanhToan = 'TIEN_MAT'
                        THEN h.tienPhaiThu
                        ELSE 0
                    END
                ), 0) AS tienMat,

                COALESCE(SUM(
                    CASE
                        WHEN h.phuongThucThanhToan = 'CHUYEN_KHOAN'
                        THEN h.tienPhaiThu
                        ELSE 0
                    END
                ), 0) AS tienCK,

                COALESCE(SUM(
                    CASE
                        WHEN h.phuongThucThanhToan = 'QUA_SAN'
                        THEN h.tienPhaiThu
                        ELSE 0
                    END
                ), 0) AS tienQuaSan,

                COALESCE(SUM(
                    CASE
                        WHEN h.maHoaDon IS NOT NULL
                         AND (
                             h.phuongThucThanhToan IS NULL
                             OR h.phuongThucThanhToan NOT IN
                                 ('TIEN_MAT',
                                  'CHUYEN_KHOAN',
                                  'QUA_SAN')
                         )
                        THEN 1
                        ELSE 0
                    END
                ), 0) AS chuaPhanLoai,

                COALESCE((
                    SELECT SUM(d.tienHoan)
                    FROM dbo.DoiTra d WITH (HOLDLOCK)
                    WHERE d.maCa = c.maCa
                      AND d.loaiXuLy = 'TRA'
                      AND d.phuongThucXuLy = 'TIEN_MAT'
                ), 0) AS hoanTienMat,

                COALESCE((
                    SELECT SUM(d.tienHoan)
                    FROM dbo.DoiTra d WITH (HOLDLOCK)
                    WHERE d.maCa = c.maCa
                      AND d.loaiXuLy = 'TRA'
                      AND d.phuongThucXuLy = 'CHUYEN_KHOAN'
                ), 0) AS hoanTienCK

            FROM dbo.CaLamViec c

            LEFT JOIN dbo.HoaDon h WITH (HOLDLOCK)
                ON h.maCa = c.maCa
               AND h.trangThai = 'DA_THANH_TOAN'

            WHERE c.maCa = ?

            GROUP BY
                c.maCa,
                c.maNV,
                c.trangThai,
                c.tienDauCa
            """;

        try (PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, maCa);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new TongHopCa(
                        rs.getString("maCa"),
                        rs.getString("maNV"),
                        rs.getString("trangThai"),
                        rs.getBigDecimal("tienDauCa"),
                        rs.getBigDecimal("tienMat"),
                        rs.getBigDecimal("tienCK"),
                        rs.getBigDecimal("tienQuaSan"),
                        rs.getLong("soHoaDon"),
                        rs.getLong("chuaPhanLoai"),
                        rs.getBigDecimal("hoanTienMat"),
                        rs.getBigDecimal("hoanTienCK")
                );
            }
        }
    }

    static Connection ketNoi() throws SQLException {

        Connection con = ConnectDB.getConnection();

        if (con == null || con.isClosed()) {
            ConnectDB.getInstance().connect();
            con = ConnectDB.getConnection();
        }

        if (con == null || con.isClosed()) {
            throw new SQLException(
                    "Chưa kết nối SQL Server."
            );
        }

        return con;
    }
}
