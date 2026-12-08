package com.titipet.dao;

import com.titipet.connectDB.ConnectDB;
import com.titipet.entity.DichVuSpa;
import com.titipet.entity.KhachHang;
import com.titipet.entity.LichHen;
import com.titipet.entity.NhanVien;
import com.titipet.entity.ThuCung;
import com.titipet.entity.enums.HangTV;
import com.titipet.entity.enums.LoaiThuCungApDung;
import com.titipet.entity.enums.TrangThaiLichHen;
import com.titipet.entity.enums.VaiTro;
import com.titipet.gui.panel.LichHenPanel;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * DAO xử lý dữ liệu cho màn hình Đặt lịch hẹn Spa.
 * Khớp với cấu trúc bảng dbo.LichHen trong database/TiTiPet.sql hiện tại.
 */

public class LichHenDAO {
	private Connection getActiveConnection() throws SQLException {
        Connection con = ConnectDB.getConnection();
        if (con == null || con.isClosed()) {
            ConnectDB.getInstance().connect();
            con = ConnectDB.getConnection();
        }
        return con;
    }

    // ========================= 1. LẤY DANH SÁCH LỊCH =========================

    private static final String SQL_SELECT_LICH_HEN = """
        SELECT lh.maLichHen, lh.thoiGianHen, lh.trangThai, lh.ghiChu,
               kh.maKH, kh.hoTen, kh.soDienThoai, kh.hangTV, kh.diemTichLuy,
               tc.maThuCung, tc.tenThuCung, tc.loaiThuCung, tc.canNang,
               tc.tinhTrangLong, tc.ghiChu AS ghiChuThuCung,
               dv.maDichVu, dv.tenDichVu, dv.donGiaCoBan, dv.thueSuat, dv.thoiLuongPhut,
               dv.giaDaBaoGomThue, dv.loaiThuCungApDung, dv.dangHoatDong,
               nv.maNV, nv.hoTen AS tenThoSpa, nv.vaiTro, nv.tenDangNhap
        FROM dbo.LichHen lh
        JOIN dbo.KhachHang kh ON kh.maKH = lh.maKH
        JOIN dbo.ThuCung tc ON tc.maThuCung = lh.maThuCung AND tc.maKH = lh.maKH
        JOIN dbo.DichVuSpa dv ON dv.maDichVu = lh.maDichVu
        LEFT JOIN dbo.NhanVien nv ON nv.maNV = lh.maNVThoSpa
        """;

    /** Lấy lịch hẹn trong một ngày để hiển thị ở khung "Lịch làm việc của thợ". */
    public List<LichHen> layLichHenTheoNgay(LocalDate ngay) throws SQLException {
        if (ngay == null) throw new IllegalArgumentException("Ngày xem lịch không được để trống.");
        String sql = SQL_SELECT_LICH_HEN + """
             WHERE lh.thoiGianHen >= ? AND lh.thoiGianHen < ?
             ORDER BY lh.thoiGianHen ASC
             """;
        List<LichHen> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(ngay.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(ngay.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(mapLichHen(rs));
            }
        }
        return ds;
    }
    
    /** Lấy một lịch hẹn theo mã, dùng khi mở chi tiết hoặc chỉnh sửa lịch. */
    public LichHen timTheoMa(String maLichHen) throws SQLException {
        String sql = SQL_SELECT_LICH_HEN + " WHERE lh.maLichHen = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, maLichHen);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLichHen(rs) : null;
            }
        }
    }
    
    /**
     * Tìm lịch theo mã lịch, mã khách hàng, tên/SĐT khách hàng hoặc tên thú cưng
     * (tối đa 200 dòng). Có thể giới hạn thêm theo ngày.
     */
    public List<LichHen> timKiemLichHen(String tuKhoa, LocalDate ngay) throws SQLException {
        String sql = SQL_SELECT_LICH_HEN.replaceFirst("SELECT ", "SELECT TOP (200) ") + """
             WHERE (? IS NULL OR ? = '' OR kh.hoTen LIKE ? OR kh.soDienThoai LIKE ?
                    OR tc.tenThuCung LIKE ? OR lh.maLichHen LIKE ? OR kh.maKH = ?)
               AND (? IS NULL OR (lh.thoiGianHen >= ? AND lh.thoiGianHen < ?))
             ORDER BY lh.thoiGianHen DESC
             """;
        String kw = tuKhoa == null ? "" : tuKhoa.trim();
        String pattern = "%" + kw + "%";
        List<LichHen> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setNString(3, pattern); ps.setString(4, pattern);
            ps.setNString(5, pattern); ps.setString(6, pattern);
            ps.setString(7, kw);
            if (ngay == null) {
                ps.setNull(8, Types.DATE); ps.setNull(9, Types.TIMESTAMP); ps.setNull(10, Types.TIMESTAMP);
            } else {
                ps.setDate(8, Date.valueOf(ngay));
                ps.setTimestamp(9, Timestamp.valueOf(ngay.atStartOfDay()));
                ps.setTimestamp(10, Timestamp.valueOf(ngay.plusDays(1).atStartOfDay()));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(mapLichHen(rs));
            }
        }
        return ds;
    }

    /** Lịch đang chờ tiếp nhận của đúng một khách trong ngày (kiểm tra khách đến trực tiếp có lịch hay chưa). */
    public List<LichHen> layLichChoTiepNhanCuaKhach(String maKH, LocalDate ngay) throws SQLException {
        if (maKH == null || maKH.isBlank() || ngay == null) return new ArrayList<>();
        String sql = SQL_SELECT_LICH_HEN + """
             WHERE lh.maKH = ? AND lh.trangThai = 'CHO_TIEP_NHAN'
               AND lh.thoiGianHen >= ? AND lh.thoiGianHen < ?
             ORDER BY lh.thoiGianHen ASC
             """;
        List<LichHen> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, maKH);
            ps.setTimestamp(2, Timestamp.valueOf(ngay.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(ngay.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(mapLichHen(rs));
            }
        }
        return ds;
    }

    /** Tim lich theo so dien thoai, khong tu y load lich cua khach khac. */
    public List<LichHen> timLichTheoSoDienThoai(String soDienThoai) throws SQLException {
        String phone = soDienThoai == null ? "" : soDienThoai.strip();
        if (!phone.matches("0[0-9]{9}")) {
            throw new IllegalArgumentException("Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0.");
        }
        String sql = SQL_SELECT_LICH_HEN + """
             WHERE kh.soDienThoai = ?
             ORDER BY lh.thoiGianHen DESC
             """;
        List<LichHen> list = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapLichHen(rs));
            }
        }
        return list;
    }

    // ========================= 2. THÊM / ĐỔI LỊCH =========================

    /**
     * Thêm lịch mới. Tự sinh mã LH nếu Entity chưa có mã.
     * Trong một transaction: kiểm tra thú cưng thuộc đúng khách, dịch vụ/thợ đang hoạt động,
     * rồi chặn trùng khoảng thời gian phục vụ của thợ (existingStart &lt; newEnd AND existingEnd &gt; newStart).
     * Trả false nếu thợ bị trùng lịch.
     */
    public boolean themLichHen(LichHen lichHen) throws SQLException {
        validateLichHen(lichHen);
        Connection con = getActiveConnection();
        boolean oldAutoCommit = con.getAutoCommit();
        try {
            con.setAutoCommit(false);
            if (lichHen.getMaLichHen() == null || lichHen.getMaLichHen().isBlank()) {
                lichHen.setMaLichHen("LH" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
            }
            kiemTraThuCungThuocKhach(con, lichHen.getThuCung().getMaThuCung(), lichHen.getKhachHang().getMaKH());
            int phut = layThoiLuongDichVuDangBan(con, lichHen.getDichVu().getMaDichVu());
            kiemTraThoSpaHoatDong(con, lichHen.getThoSpa().getMaNV());
            LocalDateTime batDau = lichHen.getThoiGianHen();
            LocalDateTime ketThuc = batDau.plusMinutes(phut);
            kiemTraTrongNgay(batDau, ketThuc);
            if (coTrungLich(con, lichHen.getThoSpa().getMaNV(), batDau, ketThuc, null, true)) {
                con.rollback();
                return false;
            }
            String sql = """
                INSERT INTO dbo.LichHen
                    (maLichHen, thoiGianHen, thoiGianKetThuc, trangThai, maKH, maThuCung,
                     maDichVu, maNVThoSpa, ghiChu, soLanDoiLich)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0)
                """;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, lichHen.getMaLichHen());
                ps.setTimestamp(2, Timestamp.valueOf(batDau));
                ps.setTimestamp(3, Timestamp.valueOf(ketThuc));
                ps.setString(4, "CHO_TIEP_NHAN");
                ps.setString(5, lichHen.getKhachHang().getMaKH());
                ps.setString(6, lichHen.getThuCung().getMaThuCung());
                ps.setString(7, lichHen.getDichVu().getMaDichVu());
                ps.setString(8, lichHen.getThoSpa().getMaNV());
                ps.setNString(9, lichHen.getGhiChu());
                boolean ok = ps.executeUpdate() == 1;
                if (ok) con.commit(); else con.rollback();
                return ok;
            }
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(oldAutoCommit);
        }
    }

    /** Đổi ngày/giờ hoặc thợ phụ trách của lịch đã tồn tại. */
    public boolean doiLichHen(String maLichHen, LocalDateTime thoiGianMoi,
            String maThoMoi, String ghiChu) throws SQLException {
    	if (maLichHen == null || maLichHen.isBlank()
                || thoiGianMoi == null
                || maThoMoi == null || maThoMoi.isBlank()) {
            throw new IllegalArgumentException(
                    "Thiếu mã lịch, thời gian hoặc thợ Spa."
            );
        }
    	
    	if (thoiGianMoi.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Ngày giờ hẹn mới không được nằm trong quá khứ."
            );
        }

        Connection con = getActiveConnection();
        boolean oldAutoCommit = con.getAutoCommit();
        
        try {
            con.setAutoCommit(false);

            // Lấy giờ hẹn cũ và số lần đã dời
            String sqlKiemTra = """
                SELECT lh.thoiGianHen, lh.soLanDoiLich, dv.thoiLuongPhut
                FROM dbo.LichHen lh WITH (UPDLOCK, HOLDLOCK)
                JOIN dbo.DichVuSpa dv ON dv.maDichVu = lh.maDichVu
                WHERE lh.maLichHen = ? AND lh.trangThai = 'CHO_TIEP_NHAN'
                """;

            LocalDateTime thoiGianHenCu;
            int soLanDoi;
            int phutDichVu;

            try (PreparedStatement ps = con.prepareStatement(sqlKiemTra)) {
                ps.setString(1, maLichHen);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    thoiGianHenCu = rs.getTimestamp(
                            "thoiGianHen"
                    ).toLocalDateTime();

                    soLanDoi = rs.getInt("soLanDoiLich");
                    phutDichVu = rs.getInt("thoiLuongPhut");
                }
            }

            // Chỉ được dời lịch một lần
            if (soLanDoi >= 1) {
                throw new IllegalArgumentException(
                        "Lịch hẹn này đã được dời trước đó. "
                        + "Không thể dời lần thứ hai."
                );
            }

            // Không được dời khi còn 2 tiếng hoặc ít hơn
            if (!LocalDateTime.now().isBefore(
                    thoiGianHenCu.minusHours(2))) {

                throw new IllegalArgumentException(
                        "Không thể dời lịch khi còn 2 tiếng "
                        + "hoặc ít hơn trước giờ hẹn."
                );
            }

            // Kiểm tra thợ hợp lệ và trùng khoảng thời gian (bỏ qua chính lịch đang sửa)
            kiemTraThoSpaHoatDong(con, maThoMoi);
            LocalDateTime thoiGianKetThucMoi = thoiGianMoi.plusMinutes(phutDichVu);
            kiemTraTrongNgay(thoiGianMoi, thoiGianKetThucMoi);
            if (coTrungLich(con, maThoMoi, thoiGianMoi, thoiGianKetThucMoi, maLichHen, true)) {
                con.rollback();
                return false;
            }

         // Cập nhật lịch và tăng số lần dời
            String sql = """
                UPDATE dbo.LichHen
                SET thoiGianHen = ?,
                    thoiGianKetThuc = ?,
                    maNVThoSpa = ?,
                    ghiChu = ?,
                    soLanDoiLich = soLanDoiLich + 1
                WHERE maLichHen = ?
                  AND trangThai = 'CHO_TIEP_NHAN'
                  AND soLanDoiLich = 0
                """;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setTimestamp(1, Timestamp.valueOf(thoiGianMoi));
                ps.setTimestamp(2, Timestamp.valueOf(thoiGianKetThucMoi));
                ps.setString(3, maThoMoi);
                ps.setNString(4, ghiChu);
                ps.setString(5, maLichHen);

                boolean ok = ps.executeUpdate() == 1;

                if (ok) {
                    con.commit();
                } else {
                    con.rollback();
                }

                return ok;
            }

        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(oldAutoCommit);
        }
    }
    // ========================= 3. TRẠNG THÁI: HỦY / TỪ CHỐI =========================
    // Không có hàm tiếp nhận riêng: DA_TIEP_NHAN chỉ được ghi cùng hóa đơn đã thanh toán
    // trong BanHangGiaoDichDAO.lienKetLichSauThanhToan().

    /**
     * Từ chối cung cấp dịch vụ ngay tại bước tiếp nhận (trước thanh toán): hủy lịch
     * và lưu lý do vào ghiChu. Chỉ áp dụng cho lịch còn CHO_TIEP_NHAN.
     */
    public boolean tuChoiTiepNhan(String maLichHen, String lyDo) throws SQLException {
        if (maLichHen == null || maLichHen.isBlank())
            throw new IllegalArgumentException("Vui lòng chọn lịch cần từ chối.");
        if (lyDo == null || lyDo.isBlank())
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối.");
        String sql = """
            UPDATE dbo.LichHen
            SET trangThai = 'HUY',
                ghiChu = LEFT(CONCAT(COALESCE(ghiChu, N''), N' | Từ chối dịch vụ: ', ?), 1000)
            WHERE maLichHen = ? AND trangThai = 'CHO_TIEP_NHAN'
            """;
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setNString(1, lyDo.strip());
            ps.setString(2, maLichHen);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean huyLichHen(String maLichHen) throws SQLException {
        return huyLichHen(maLichHen, null);
    }

    /**
     * Hủy lịch chưa tiếp nhận kèm lý do (khách hủy, vắng hẹn, ...). Lý do được nối vào ghiChu.
     * Lịch đã thanh toán/chuyển cho thợ không được hủy tại đây.
     */
    public boolean huyLichHen(String maLichHen, String lyDo) throws SQLException {
        if (maLichHen == null || maLichHen.isBlank())
            throw new IllegalArgumentException("Vui lòng chọn mã lịch cần hủy.");
        String sql = """
            UPDATE dbo.LichHen
            SET trangThai = 'HUY',
                ghiChu = CASE WHEN ? IS NULL THEN ghiChu
                              ELSE LEFT(CONCAT(COALESCE(ghiChu, N''), N' | Lý do hủy: ', ?), 1000) END
            WHERE maLichHen = ? AND trangThai = 'CHO_TIEP_NHAN'
            """;
        String ly = (lyDo == null || lyDo.isBlank()) ? null : lyDo.strip();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setNString(1, ly);
            ps.setNString(2, ly);
            ps.setString(3, maLichHen);
            return ps.executeUpdate() == 1;
        }
    }

    // ========================= 4. DỮ LIỆU ĐỔ COMBOBOX =========================

    /** Danh sách thú cưng của khách đang chọn trên form. */
    public List<ThuCung> layThuCungTheoKhachHang(String maKH) throws SQLException {
        String sql = """
            SELECT tc.maThuCung, tc.tenThuCung, tc.loaiThuCung, tc.canNang,
                   tc.tinhTrangLong, tc.ghiChu,
                   kh.maKH, kh.hoTen, kh.soDienThoai, kh.hangTV, kh.diemTichLuy
            FROM dbo.ThuCung tc JOIN dbo.KhachHang kh ON kh.maKH = tc.maKH
            WHERE tc.maKH = ? ORDER BY tc.tenThuCung
            """;
        List<ThuCung> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KhachHang kh = mapKhachHang(rs);
                    ds.add(new ThuCung(rs.getString("maThuCung"), rs.getString("tenThuCung"),
                            LoaiThuCungApDung.valueOf(rs.getString("loaiThuCung")), rs.getDouble("canNang"),
                            rs.getString("tinhTrangLong"), rs.getString("ghiChu"), kh));
                }
            }
        }
        return ds;
    }

    /** Danh sách thợ Spa đang hoạt động để đổ vào combo "Thợ Spa phụ trách". */
    public List<NhanVien> layDanhSachThoSpa() throws SQLException {
        String sql = """
            SELECT maNV, tenDangNhap, hoTen, vaiTro
            FROM dbo.NhanVien
            WHERE dangHoatDong = 1 AND vaiTro = 'THO_SPA'
            ORDER BY hoTen
            """;
        List<NhanVien> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new NhanVien(rs.getString("maNV"), null, rs.getString("hoTen"),
                        VaiTro.valueOf(rs.getString("vaiTro")), rs.getString("tenDangNhap")));
            }
        }
        return ds;
    }

    /** Danh sách dịch vụ Spa đang hoạt động để đổ vào combo dịch vụ. */
    public List<DichVuSpa> layDanhSachDichVuSpa() throws SQLException {
        String sql = """
            SELECT maDichVu, tenDichVu, donGiaCoBan, thueSuat, thoiLuongPhut,
                   giaDaBaoGomThue, loaiThuCungApDung, dangHoatDong
            FROM dbo.DichVuSpa WHERE dangHoatDong = 1 ORDER BY tenDichVu
            """;
        List<DichVuSpa> ds = new ArrayList<>();
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String loai = rs.getString("loaiThuCungApDung");
                LoaiThuCungApDung loaiEnum = null;
                // Enum hiện tại của project chưa có CA_HAI; tránh làm hỏng lúc đọc dữ liệu.
                try { loaiEnum = LoaiThuCungApDung.valueOf(loai); }
                catch (IllegalArgumentException ignored) { /* bổ sung CA_HAI vào enum nếu cần */ }
                DichVuSpa dv = new DichVuSpa(
                	    rs.getString("maDichVu"),
                	    rs.getString("tenDichVu"),
                	    rs.getBigDecimal("donGiaCoBan"),
                	    rs.getBigDecimal("thueSuat"),
                	    rs.getBoolean("giaDaBaoGomThue"),
                	    loaiEnum,
                	    rs.getBoolean("dangHoatDong")
                	);

                	dv.setThoiLuongPhut(rs.getInt("thoiLuongPhut"));

                	ds.add(dv);
            }
        }
        return ds;
    }

    
 // ========================= 5. HÀM HỖ TRỢ =========================

    /**
     * Hai khoảng thời gian trùng khi: existingStart &lt; newEnd AND existingEnd &gt; newStart.
     * Lịch chưa có giờ kết thúc được tính theo thời lượng dịch vụ. Bỏ qua lịch đã hủy
     * và lịch có mã {@code maLichBoQua} (chính lịch đang đổi/tiếp nhận).
     * {@code khoa = true} dùng khóa UPDLOCK/HOLDLOCK, phải gọi trong transaction ghi dữ liệu.
     */
    static boolean coTrungLich(Connection con, String maTho, LocalDateTime batDau, LocalDateTime ketThuc,
                               String maLichBoQua, boolean khoa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.LichHen lh " + (khoa ? "WITH (UPDLOCK, HOLDLOCK) " : "") + """
            JOIN dbo.DichVuSpa dv ON dv.maDichVu = lh.maDichVu
            WHERE lh.maNVThoSpa = ? AND lh.trangThai <> 'HUY'
              AND lh.thoiGianHen >= DATEADD(DAY, -1, ?) AND lh.thoiGianHen < ?
              AND COALESCE(lh.thoiGianKetThuc, DATEADD(MINUTE, dv.thoiLuongPhut, lh.thoiGianHen)) > ?
              AND (? IS NULL OR lh.maLichHen <> ?)
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maTho);
            ps.setTimestamp(2, Timestamp.valueOf(batDau));
            ps.setTimestamp(3, Timestamp.valueOf(ketThuc));
            ps.setTimestamp(4, Timestamp.valueOf(batDau));
            ps.setString(5, maLichBoQua);
            ps.setString(6, maLichBoQua);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Kiểm tra không khóa dữ liệu, dùng để báo sớm trên giao diện (lần kiểm tra cuối vẫn nằm trong transaction ghi). */
    public boolean thoSpaBiTrungLich(String maTho, LocalDateTime batDau, LocalDateTime ketThuc,
                                     String maLichBoQua) throws SQLException {
        return coTrungLich(getActiveConnection(), maTho, batDau, ketThuc, maLichBoQua, false);
    }

    /** Thời lượng dịch vụ đang bán; ném lỗi nghiệp vụ nếu dịch vụ không tồn tại hoặc ngừng hoạt động. */
    private int layThoiLuongDichVuDangBan(Connection con, String maDichVu) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT thoiLuongPhut FROM dbo.DichVuSpa WHERE maDichVu = ? AND dangHoatDong = 1")) {
            ps.setString(1, maDichVu);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Dịch vụ không tồn tại hoặc đã ngừng hoạt động.");
                int phut = rs.getInt(1);
                if (phut <= 0) throw new IllegalArgumentException("Thời lượng dịch vụ không hợp lệ.");
                return phut;
            }
        }
    }

    private void kiemTraThoSpaHoatDong(Connection con, String maTho) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM dbo.NhanVien WHERE maNV = ? AND vaiTro = 'THO_SPA' AND dangHoatDong = 1")) {
            ps.setString(1, maTho);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Thợ Spa không hợp lệ hoặc đã ngừng làm việc.");
            }
        }
    }

    private void kiemTraThuCungThuocKhach(Connection con, String maThuCung, String maKH) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM dbo.ThuCung WHERE maThuCung = ? AND maKH = ?")) {
            ps.setString(1, maThuCung);
            ps.setString(2, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Thú cưng không thuộc khách hàng đã chọn.");
            }
        }
    }

    private static void kiemTraTrongNgay(LocalDateTime batDau, LocalDateTime ketThuc) {
        if (!ketThuc.toLocalDate().equals(batDau.toLocalDate()))
            throw new IllegalArgumentException(
                    "Dịch vụ kết thúc sang ngày hôm sau. Vui lòng chọn khung giờ sớm hơn.");
    }

    private void validateLichHen(LichHen lh) {
        if (lh == null || lh.getThoiGianHen() == null || lh.getKhachHang() == null
                || lh.getThuCung() == null || lh.getDichVu() == null || lh.getThoSpa() == null
                || lh.getKhachHang().getMaKH() == null || lh.getThuCung().getMaThuCung() == null
                || lh.getDichVu().getMaDichVu() == null || lh.getThoSpa().getMaNV() == null) {
            throw new IllegalArgumentException("Vui lòng nhập đủ khách hàng, thú cưng, dịch vụ, ngày giờ và thợ Spa.");
        }
    }

    private LichHen mapLichHen(ResultSet rs) throws SQLException {
        KhachHang kh = new KhachHang(rs.getString("maKH"), rs.getString("hoTen"),
                rs.getString("soDienThoai"), HangTV.valueOf(rs.getString("hangTV")),
                rs.getInt("diemTichLuy"));
        ThuCung tc = new ThuCung(rs.getString("maThuCung"), rs.getString("tenThuCung"),
                LoaiThuCungApDung.valueOf(rs.getString("loaiThuCung")), rs.getDouble("canNang"),
                rs.getString("tinhTrangLong"), rs.getString("ghiChuThuCung"), kh);
        String loai = rs.getString("loaiThuCungApDung");
        LoaiThuCungApDung loaiEnum = null;
        try { loaiEnum = LoaiThuCungApDung.valueOf(loai); }
        catch (IllegalArgumentException ignored) { /* CA_HAI chưa có trong enum hiện tại */ }
        DichVuSpa dv = new DichVuSpa(rs.getString("maDichVu"), rs.getString("tenDichVu"),
                rs.getBigDecimal("donGiaCoBan"), rs.getBigDecimal("thueSuat"),
                rs.getBoolean("giaDaBaoGomThue"), loaiEnum, rs.getBoolean("dangHoatDong"));
        dv.setThoiLuongPhut(rs.getInt("thoiLuongPhut"));
        NhanVien tho = null;
        String maNV = rs.getString("maNV");
        if (maNV != null) {
            tho = new NhanVien(maNV, null, rs.getString("tenThoSpa"),
                    VaiTro.valueOf(rs.getString("vaiTro")), rs.getString("tenDangNhap"));
        }
        String trangThaiDB = rs.getString("trangThai");
        TrangThaiLichHen trangThai = switch (trangThaiDB) {
            case "HUY" -> TrangThaiLichHen.DA_HUY;
            case "DA_TIEP_NHAN" -> TrangThaiLichHen.DA_TIEP_NHAN;
            default -> TrangThaiLichHen.CHO_TIEP_NHAN;
        };
        Timestamp timestamp = rs.getTimestamp("thoiGianHen");
        return new LichHen(rs.getString("maLichHen"), timestamp.toLocalDateTime(),
                trangThai, kh, dv, rs.getString("ghiChu"), tc, tho);
    }

    private KhachHang mapKhachHang(ResultSet rs) throws SQLException {
        return new KhachHang(rs.getString("maKH"), rs.getString("hoTen"),
                rs.getString("soDienThoai"), HangTV.valueOf(rs.getString("hangTV")),
                rs.getInt("diemTichLuy"));
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            JFrame frame = new JFrame("TiTiPet - Đặt lịch hẹn Spa");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new LichHenPanel());
            frame.setSize(1280, 760);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
