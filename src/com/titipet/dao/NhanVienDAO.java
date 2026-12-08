package com.titipet.dao;

import com.titipet.connectDB.ConnectDB;
import com.titipet.entity.NhanVien;
import com.titipet.entity.enums.VaiTro;
import com.titipet.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class NhanVienDAO {
    private static final String TIM_THEO_MA_NV = """
            SELECT maNV, tenDangNhap, matKhau, hoTen, vaiTro, email, doiMatKhauLanDau, hetHanMatKhauTam,
                   CASE WHEN hetHanMatKhauTam IS NOT NULL AND hetHanMatKhauTam < SYSDATETIME()
                        THEN 1 ELSE 0 END AS matKhauTamHetHan
            FROM dbo.NhanVien
            WHERE maNV = ? AND dangHoatDong = 1
            """;

    private static final String KHOA_NHAN_VIEN_DE_CAP_TAM = """
            SELECT maNV, hoTen, email,
                   CASE WHEN doiMatKhauLanDau = 1 AND hetHanMatKhauTam > DATEADD(SECOND, ?, SYSDATETIME())
                        THEN 1 ELSE 0 END AS dangBiGioiHan
            FROM dbo.NhanVien WITH (UPDLOCK, ROWLOCK)
            WHERE maNV = ? AND dangHoatDong = 1
            """;

    private static final String GHI_MAT_KHAU_TAM = """
            UPDATE dbo.NhanVien
            SET matKhau = ?, doiMatKhauLanDau = 1,
                hetHanMatKhauTam = DATEADD(MINUTE, ?, SYSDATETIME())
            WHERE maNV = ?
            """;

    private static final String KHOA_MAT_KHAU_HIEN_TAI = """
            SELECT matKhau FROM dbo.NhanVien WITH (UPDLOCK, ROWLOCK)
            WHERE maNV = ? AND dangHoatDong = 1
            """;

    private static final String LAY_LICH_SU_GAN_NHAT = """
            SELECT TOP (?) matKhauBam FROM dbo.LichSuMatKhau
            WHERE maNV = ? ORDER BY ngayTao DESC, id DESC
            """;

    private static final String THEM_LICH_SU = """
            INSERT INTO dbo.LichSuMatKhau(maNV, matKhauBam) VALUES (?, ?)
            """;

    private static final String XOA_LICH_SU_CU = """
            DELETE FROM dbo.LichSuMatKhau
            WHERE maNV = ? AND id NOT IN (
                SELECT TOP (?) id FROM dbo.LichSuMatKhau WHERE maNV = ? ORDER BY ngayTao DESC, id DESC)
            """;

    private static final String GHI_MAT_KHAU_MOI = """
            UPDATE dbo.NhanVien
            SET matKhau = ?, doiMatKhauLanDau = 0, hetHanMatKhauTam = NULL
            WHERE maNV = ?
            """;

    public enum KetQuaCapTam { DA_CAP, KHONG_CO_TAI_KHOAN_HOAC_EMAIL, DANG_BI_GIOI_HAN }

    public enum KetQuaDoiMatKhau { THANH_CONG, SAI_MAT_KHAU_HIEN_TAI, TRUNG_MAT_KHAU_CU, KHONG_TIM_THAY }

    /** Việc gửi thư chạy trong transaction; ném lỗi thì DAO rollback. */
    @FunctionalInterface
    public interface GuiThu {
        void gui(String hoTen, String email) throws Exception;
    }

    /** Tra theo ma nhan su, role duoc doc tu tung tai khoan trong SQL Server. */
    public Optional<NhanVien> timTheoMaNhanVien(String maNV) throws SQLException {
        if (maNV == null || maNV.isBlank()) return Optional.empty();
        try (PreparedStatement statement = getActiveConnection().prepareStatement(TIM_THEO_MA_NV)) {
            statement.setString(1, maNV.strip().toUpperCase(java.util.Locale.ROOT));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapNhanVien(rs)) : Optional.empty();
            }
        }
    }

    /** Alias tuong thich cac doan code cu. */
    public Optional<NhanVien> timTheoTenDangNhap(String maNV) throws SQLException {
        return timTheoMaNhanVien(maNV);
    }

    private Connection getActiveConnection() throws SQLException {
        Connection connection = ConnectDB.getConnection();
        if (connection == null || connection.isClosed()) {
            ConnectDB.getInstance().connect();
            connection = ConnectDB.getConnection();
        }
        return connection;
    }

    private NhanVien mapNhanVien(ResultSet resultSet) throws SQLException {
        NhanVien nhanVien = new NhanVien(
                resultSet.getString("maNV"),
                resultSet.getString("matKhau"),
                resultSet.getString("hoTen"),
                VaiTro.valueOf(resultSet.getString("vaiTro")),
                resultSet.getString("tenDangNhap")
        );
        nhanVien.setEmail(resultSet.getString("email"));
        nhanVien.setDoiMatKhauLanDau(resultSet.getBoolean("doiMatKhauLanDau"));
        Timestamp hetHan = resultSet.getTimestamp("hetHanMatKhauTam");
        nhanVien.setHetHanMatKhauTam(hetHan == null ? null : hetHan.toLocalDateTime());
        nhanVien.setMatKhauTamHetHan(resultSet.getInt("matKhauTamHetHan") == 1);
        return nhanVien;
    }

    /**
     * Cấp mật khẩu tạm trong một transaction riêng: ghi băm -> gửi thư -> commit.
     * Gửi thư lỗi thì rollback, mật khẩu cũ vẫn dùng được.
     *
     * @param giayToiDaTrongHan chỉ chặn nếu mật khẩu tạm trước đó còn hạn quá số giây này
     *                          (tức mới cấp cách đây chưa tới giới hạn yêu cầu lại)
     */
    public KetQuaCapTam capMatKhauTam(String maNV, String matKhauTamDaBam, int hieuLucPhut,
                                      int giayToiDaTrongHan, GuiThu guiThu) throws SQLException {
        try (Connection con = ConnectDB.getInstance().moKetNoiMoi()) {
            con.setAutoCommit(false);
            try {
                String hoTen;
                String email;
                try (PreparedStatement st = con.prepareStatement(KHOA_NHAN_VIEN_DE_CAP_TAM)) {
                    st.setInt(1, giayToiDaTrongHan);
                    st.setString(2, chuanHoaMa(maNV));
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next() || rs.getString("email") == null || rs.getString("email").isBlank()) {
                            con.rollback();
                            return KetQuaCapTam.KHONG_CO_TAI_KHOAN_HOAC_EMAIL;
                        }
                        if (rs.getInt("dangBiGioiHan") == 1) {
                            con.rollback();
                            return KetQuaCapTam.DANG_BI_GIOI_HAN;
                        }
                        hoTen = rs.getString("hoTen");
                        email = rs.getString("email").strip();
                    }
                }
                try (PreparedStatement st = con.prepareStatement(GHI_MAT_KHAU_TAM)) {
                    st.setString(1, matKhauTamDaBam);
                    st.setInt(2, hieuLucPhut);
                    st.setString(3, chuanHoaMa(maNV));
                    st.executeUpdate();
                }
                try {
                    guiThu.gui(hoTen, email);
                } catch (Exception ex) {
                    con.rollback();
                    throw new GuiThuException(ex);
                }
                con.commit();
                return KetQuaCapTam.DA_CAP;
            } catch (SQLException | RuntimeException ex) {
                rollbackQuiet(con);
                throw ex;
            }
        }
    }

    /** Gói lỗi gửi thư để BUS phân biệt với lỗi SQL. */
    public static final class GuiThuException extends RuntimeException {
        public GuiThuException(Throwable cause) {
            super(cause);
        }
    }

    /**
     * Đổi mật khẩu trong một transaction: kiểm tra mật khẩu hiện tại, kiểm tra không trùng
     * hiện tại và N mật khẩu gần nhất, lưu lịch sử, cắt lịch sử, ghi băm mới.
     */
    public KetQuaDoiMatKhau doiMatKhau(String maNV, String matKhauHienTai, String matKhauMoi,
                                       String matKhauMoiDaBam, int soMatKhauCu) throws SQLException {
        String ma = chuanHoaMa(maNV);
        try (Connection con = ConnectDB.getInstance().moKetNoiMoi()) {
            con.setAutoCommit(false);
            try {
                String bamHienTai;
                try (PreparedStatement st = con.prepareStatement(KHOA_MAT_KHAU_HIEN_TAI)) {
                    st.setString(1, ma);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return KetQuaDoiMatKhau.KHONG_TIM_THAY;
                        }
                        bamHienTai = rs.getString("matKhau");
                    }
                }
                if (!PasswordUtil.kiemTraMatKhau(matKhauHienTai, bamHienTai)) {
                    con.rollback();
                    return KetQuaDoiMatKhau.SAI_MAT_KHAU_HIEN_TAI;
                }
                boolean trung = PasswordUtil.kiemTraMatKhau(matKhauMoi, bamHienTai);
                try (PreparedStatement st = con.prepareStatement(LAY_LICH_SU_GAN_NHAT)) {
                    st.setInt(1, soMatKhauCu);
                    st.setString(2, ma);
                    try (ResultSet rs = st.executeQuery()) {
                        while (!trung && rs.next()) {
                            trung = PasswordUtil.kiemTraMatKhau(matKhauMoi, rs.getString(1));
                        }
                    }
                }
                if (trung) {
                    con.rollback();
                    return KetQuaDoiMatKhau.TRUNG_MAT_KHAU_CU;
                }
                try (PreparedStatement st = con.prepareStatement(THEM_LICH_SU)) {
                    st.setString(1, ma);
                    st.setString(2, bamHienTai);
                    st.executeUpdate();
                }
                try (PreparedStatement st = con.prepareStatement(XOA_LICH_SU_CU)) {
                    st.setString(1, ma);
                    st.setInt(2, soMatKhauCu);
                    st.setString(3, ma);
                    st.executeUpdate();
                }
                try (PreparedStatement st = con.prepareStatement(GHI_MAT_KHAU_MOI)) {
                    st.setString(1, matKhauMoiDaBam);
                    st.setString(2, ma);
                    st.executeUpdate();
                }
                con.commit();
                return KetQuaDoiMatKhau.THANH_CONG;
            } catch (SQLException | RuntimeException ex) {
                rollbackQuiet(con);
                throw ex;
            }
        }
    }

    private static String chuanHoaMa(String maNV) {
        return maNV.strip().toUpperCase(java.util.Locale.ROOT);
    }

    private static void rollbackQuiet(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
            // kết nối sẽ được đóng ngay sau đó
        }
    }

}
