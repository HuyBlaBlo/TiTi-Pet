
package com.titipet.dao;

import com.titipet.bus.BanHangService;
import com.titipet.bus.BanHangKhuyenMaiService;
import com.titipet.bus.BanHangThueService;
import com.titipet.bus.HoaDonLuuTruService;
import com.titipet.bus.BanHangTinhTienService;
import com.titipet.bus.TiepNhanSpaContext;
import com.titipet.bus.TiepNhanService;
import com.titipet.connectDB.ConnectDB;
import com.titipet.entity.KhachHangBanHang;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class BanHangGiaoDichDAO {

    /** Thong tin ma hoa don va thoi diem lap lay tu SQL Server. */
    private record MaHoaDonMoi(String maHoaDon, Timestamp ngayLap) {}

    /**
     * Tao ma HDYYMMDDNNNN theo ngay cua SQL Server.
     * Khoa bang trong transaction hien tai de tranh hai giao dich lay trung ma.
     */
    private MaHoaDonMoi capMaHoaDon(Connection con) throws SQLException {
        String sql = """
            DECLARE @ngayLap DATETIME2(0) = SYSDATETIME();

            SELECT
                @ngayLap AS ngayLap,
                CONVERT(CHAR(6), @ngayLap, 12) AS ngayMa,
                COALESCE(MAX(TRY_CONVERT(INT, RIGHT(maHoaDon, 4))), 0) AS soCuoi
            FROM dbo.HoaDon WITH (TABLOCKX, HOLDLOCK)
            WHERE maHoaDon LIKE
                'HD' + CONVERT(CHAR(6), @ngayLap, 12)
                + '[0-9][0-9][0-9][0-9]'
            """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Không cấp được mã hóa đơn.");
            }

            int next = rs.getInt("soCuoi") + 1;
            if (next > 9999) {
                throw new SQLException(
                    "Đã hết dải mã hóa đơn trong ngày "
                    + rs.getString("ngayMa") + " (HDYYMMDD0001 đến HDYYMMDD9999)."
                );
            }

            String maHoaDon = "HD" + rs.getString("ngayMa")
                    + String.format(Locale.ROOT, "%04d", next);

            return new MaHoaDonMoi(maHoaDon, rs.getTimestamp("ngayLap"));
        }
    }

    public String luuGiaoDich(
            String maKH, String maNV,
            String nguonDon, String phuongThuc,
            int diemSuDung,
            List<BanHangService.DongGioHang> gio,
            BigDecimal tienKhachDua) throws SQLException {

        return luuGiaoDich(maKH, maNV, nguonDon, phuongThuc,
                diemSuDung, gio, List.of(), tienKhachDua, null);
    }

    public String luuGiaoDich(
            String maKH, String maNV,
            String nguonDon, String phuongThuc,
            int diemSuDung,
            List<BanHangService.DongGioHang> gio,
            List<BanHangService.DongSpa> gioSpa,
            BigDecimal tienKhachDua) throws SQLException {
        return luuGiaoDich(maKH, maNV, nguonDon, phuongThuc,
                diemSuDung, gio, gioSpa, tienKhachDua, null);
    }

    /** Mã KM được xác nhận lại khi ghi hóa đơn trong transaction. */
    public String luuGiaoDich(
            String maKH, String maNV,
            String nguonDon, String phuongThuc,
            int diemSuDung,
            List<BanHangService.DongGioHang> gio,
            List<BanHangService.DongSpa> gioSpa,
            BigDecimal tienKhachDua, String maKhuyenMai) throws SQLException {

        return luuGiaoDich(maKH, maNV, nguonDon, phuongThuc, diemSuDung,
                gio, gioSpa, tienKhachDua, maKhuyenMai, null);
    }

    /** Gắn lịch và phân công thợ trong cùng transaction với hóa đơn. */
    public String luuGiaoDich(String maKH, String maNV,
            String nguonDon, String phuongThuc, int diemSuDung,
            List<BanHangService.DongGioHang> gio,
            List<BanHangService.DongSpa> gioSpa,
            BigDecimal tienKhachDua, String maKhuyenMai,
            TiepNhanSpaContext tiepNhan) throws SQLException {

        if (tiepNhan != null) {
            new TiepNhanService().xacNhanDuLieu(tiepNhan);
            if (!tiepNhan.maKH().equals(maKH) || !"TAI_QUAY".equals(nguonDon)
                    || gioSpa.size() != tiepNhan.dichVu().size())
                throw new SQLException("Dữ liệu tiếp nhận không khớp giỏ Spa / nguồn đơn.");
            for (int i = 0; i < gioSpa.size(); i++) {
                var dong = gioSpa.get(i);
                var daChon = tiepNhan.dichVu().get(i);
                if (!dong.maDichVu().equals(daChon.maDichVu())
                        || !dong.maThuCung().equals(tiepNhan.maThuCung())
                        || dong.donGiaDaChot().compareTo(daChon.donGiaChot()) != 0)
                    throw new SQLException("Giỏ Spa đã thay đổi sau tiếp nhận. Vui lòng tiếp nhận lại.");
            }
        }
        Connection con = ConnectDB.getConnection();
        if (con == null || con.isClosed()) {
            ConnectDB.getInstance().connect();
            con = ConnectDB.getConnection();
        }

        if (con == null || con.isClosed()) {
            throw new SQLException("Chưa kết nối SQL Server.");
        }

        // Sử dụng transaction chung. Không đóng kết nối
        // do ConnectDB đang quản lý.
        synchronized (ConnectDB.class) {
            boolean autoCommitCu = con.getAutoCommit();

            try {
                con.setAutoCommit(false);
                con.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

                KhachHangBanHang khach = layKhachHang(con, maKH);
                kiemTraNhanVien(con, maNV);

                BigDecimal tienHang = BigDecimal.ZERO;
                BigDecimal tienSpa = BigDecimal.ZERO;

                // Khóa bản ghi sản phẩm để hạn chế bán vượt tồn.
                for (BanHangService.DongGioHang dong : gio) {
                    String maSP = dong.sanPham().maSanPham();
                    int soLuong = dong.soLuong();

                    if (soLuong <= 0) {
                        throw new SQLException("Số lượng mua không hợp lệ.");
                    }

                    String sql = """
                        SELECT s.giaBan, s.soLuongTonKho,
                               s.dangKinhDoanh, ta.hanSuDung
                        FROM dbo.SanPham s WITH (UPDLOCK, HOLDLOCK)
                        LEFT JOIN dbo.ThucAn ta
                          ON ta.maSanPham = s.maSanPham
                        WHERE s.maSanPham = ?
                        """;

                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, maSP);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException(
                                    "Không tìm thấy sản phẩm: " + maSP);
                            }

                            if (!rs.getBoolean("dangKinhDoanh")) {
                                throw new SQLException(
                                    "Sản phẩm đã ngừng kinh doanh: " + maSP);
                            }

                            if (rs.getInt("soLuongTonKho") < soLuong) {
                                throw new SQLException(
                                    "Không đủ tồn kho: " + maSP);
                            }

                            Date hsd = rs.getDate("hanSuDung");
                            if (hsd != null &&
                                    hsd.toLocalDate().isBefore(LocalDate.now())) {
                                throw new SQLException(
                                    "Sản phẩm đã hết hạn: " + maSP);
                            }

                            BigDecimal giaDB = rs.getBigDecimal("giaBan");

                            if (giaDB.compareTo(dong.sanPham().giaBan()) != 0) {
                                throw new SQLException(
                                    "Giá sản phẩm đã thay đổi. Vui lòng tải lại giỏ hàng.");
                            }

                            tienHang = tienHang.add(
                                giaDB.multiply(BigDecimal.valueOf(soLuong)));
                        }
                    }
                }

                // Kiem tra lai toan bo dich vu va thu cung trong CSDL
                // ngay trong transaction truoc khi lap hoa don.
                String sqlSpa = """
                    SELECT d.dangHoatDong, d.loaiThuCungApDung,
                           d.thueSuat, d.giaDaBaoGomThue,
                           t.loaiThuCung, t.canNang
                    FROM dbo.DichVuSpa d WITH (HOLDLOCK)
                    JOIN dbo.ThuCung t WITH (HOLDLOCK)
                      ON t.maThuCung = ? AND t.maKH = ?
                    WHERE d.maDichVu = ?
                    """;

                for (BanHangService.DongSpa dong : gioSpa) {
                    if (dong == null || dong.donGiaDaChot() == null
                            || dong.donGiaDaChot().signum() < 0)
                        throw new SQLException("Gia dich vu Spa khong hop le.");
                    try (PreparedStatement ps = con.prepareStatement(sqlSpa)) {
                        ps.setString(1, dong.maThuCung());
                        ps.setString(2, maKH);
                        ps.setString(3, dong.maDichVu());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next() || !rs.getBoolean("dangHoatDong"))
                                throw new SQLException("Dich vu Spa/thu cung khong hop le hoac khac chu.");
                            String loai = rs.getString("loaiThuCungApDung");
                            String loaiPet = rs.getString("loaiThuCung");
                            if (!"CA_HAI".equals(loai) && !loai.equals(loaiPet))
                                throw new SQLException("Loai thu cung khong dung voi dich vu Spa.");
                            if (rs.getBigDecimal("canNang").signum() <= 0)
                                throw new SQLException("Can nang thu cung khong hop le.");
                            if (dong.thueSuat().compareTo(rs.getBigDecimal("thueSuat")) != 0
                                    || dong.giaDaBaoGomThue() != rs.getBoolean("giaDaBaoGomThue"))
                                throw new SQLException("Thue dich vu da thay doi, hay chon dich vu lai.");
                        }
                    }
                    tienSpa = tienSpa.add(dong.donGiaDaChot());
                }
                BanHangTinhTienService tinhTien = new BanHangTinhTienService();
                BanHangThueService tinhThue = new BanHangThueService();
                BanHangKhuyenMaiService kmService = new BanHangKhuyenMaiService();
                BanHangKhuyenMaiService.KetQuaKM ketQuaKM = null;
                BigDecimal giamHang, giamDiem, giamKM, phaiThu;
                BigDecimal tongTruocThue, tongThue;
                int diemTich;

                if (maKhuyenMai != null && !maKhuyenMai.isBlank()) {
                    if (diemSuDung != 0)
                        throw new SQLException("Không thể vừa sử dụng điểm vừa áp dụng khuyến mãi.");
                    var km = new BanHangKhuyenMaiDAO().layChoThanhToan(con, maKhuyenMai);
                    ketQuaKM = kmService.tinh(km, gio, gioSpa);
                    giamHang = BigDecimal.ZERO;  // SQL CK_HoaDon_KM_HangTV
                    giamDiem = BigDecimal.ZERO;
                    giamKM = ketQuaKM.tienGiamKM();
                    phaiThu = ketQuaKM.phaiThu();
                    tongTruocThue = ketQuaKM.tienTruocThue();
                    tongThue = ketQuaKM.tienThue();
                    diemTich = 0;
                } else {
                    maKhuyenMai = null;
                    var kq = tinhThue.thanhVien(gio, gioSpa, khach, diemSuDung, true);
                    giamHang = kq.giamHang();
                    giamDiem = kq.giamDiem();
                    giamKM = BigDecimal.ZERO;
                    phaiThu = kq.phaiThu();
                    tongTruocThue = kq.truocThue();
                    tongThue = kq.tienThue();
                    diemTich = tinhTien.tinhDiemDuocTich(
                        phaiThu, khach, diemSuDung, false);
                }

                if ("TIEN_MAT".equals(phuongThuc)) {
                    if (tienKhachDua == null || tienKhachDua.compareTo(phaiThu) < 0) {
                        throw new SQLException("Số tiền khách đưa chưa đủ thanh toán.");
                    }
                }

                String maLichSpa = tiepNhan == null ? null
                        : lienKetLichSauThanhToan(con, tiepNhan);

                MaHoaDonMoi thongTinHD = capMaHoaDon(con);
                String maHD = thongTinHD.maHoaDon();
                Timestamp ngayLap = thongTinHD.ngayLap();

                String maCa = layCaDangMo(con, maNV);

                String sqlHD = """
                    INSERT INTO dbo.HoaDon (
                        maHoaDon, ngayLap, maKH, maNV, maCa, maKhuyenMai,
                        nguonDon, phuongThucThanhToan,
                        trangThai, tongTienHang, tongTienSpa,
                        tienGiamKM, tienGiamHangTV,
                        soDiemSuDung, tienGiamDiem,
                        tienPhaiThu, soDiemDuocTich,
                        tongTienTruocThue, tongTienThue, tongTien
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?,
                            'DA_THANH_TOAN', ?, ?,
                            ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

                try (PreparedStatement ps = con.prepareStatement(sqlHD)) {
                    ps.setString(1, maHD);
                    ps.setTimestamp(2, ngayLap);
                    ps.setString(3, maKH);
                    ps.setString(4, maNV);
                    ps.setString(5, maCa);
                    if (maKhuyenMai == null) ps.setNull(6, Types.VARCHAR);
                    else ps.setString(6, maKhuyenMai);
                    ps.setString(7, nguonDon);
                    ps.setString(8, phuongThuc);
                    ps.setBigDecimal(9, tienHang);
                    ps.setBigDecimal(10, tienSpa);
                    ps.setBigDecimal(11, giamKM);
                    ps.setBigDecimal(12, giamHang);
                    ps.setInt(13, diemSuDung);
                    ps.setBigDecimal(14, giamDiem);
                    ps.setBigDecimal(15, phaiThu);
                    ps.setInt(16, diemTich);
                    ps.setBigDecimal(17, tongTruocThue);
                    ps.setBigDecimal(18, tongThue);
                    ps.setBigDecimal(19, phaiThu);
                    ps.executeUpdate();
                }

                String sqlCT = """
                    INSERT INTO dbo.ChiTietHoaDon_SanPham
                    (maHoaDon, maSanPham, soLuong, donGia,
                     thueSuat, giaDaBaoGomThue,
                     tienGiamPhanBo, tienTruocThue, tienThue)
                    VALUES (?, ?, ?, ?, 8, 0, ?, ?, ?)
                    """;

                String sqlKho = """
                    UPDATE dbo.SanPham
                    SET soLuongTonKho = soLuongTonKho - ?
                    WHERE maSanPham = ? AND soLuongTonKho >= ?
                    """;

                try (PreparedStatement ct = con.prepareStatement(sqlCT);
                     PreparedStatement kho = con.prepareStatement(sqlKho)) {

                    for (BanHangService.DongGioHang dong : gio) {
                        var sp = dong.sanPham();

                        BigDecimal thanhTien = sp.giaBan().multiply(
                            BigDecimal.valueOf(dong.soLuong()));

                        ct.setString(1, maHD);
                        ct.setString(2, sp.maSanPham());
                        ct.setInt(3, dong.soLuong());
                        ct.setBigDecimal(4, sp.giaBan());
                        BigDecimal giamSp = ketQuaKM == null ? BigDecimal.ZERO :
                                ketQuaKM.giamSanPham().getOrDefault(sp.maSanPham(), BigDecimal.ZERO);
                        ct.setBigDecimal(5, giamSp);
                        var tienSanPham = tinhThue.sanPham(thanhTien.subtract(giamSp));
                        ct.setBigDecimal(6, tienSanPham.truocThue());
                        ct.setBigDecimal(7, tienSanPham.tienThue());
                        ct.executeUpdate();

                        kho.setInt(1, dong.soLuong());
                        kho.setString(2, sp.maSanPham());
                        kho.setInt(3, dong.soLuong());

                        if (kho.executeUpdate() != 1) {
                            throw new SQLException(
                                "Không thể cập nhật tồn kho: "
                                + sp.maSanPham());
                        }
                    }
                }

                String sqlCtSpa = """
                    INSERT INTO dbo.ChiTietHoaDon_DichVu
                      (maHoaDon, maDichVu, maThuCung,
                       maLichHen, maNVThoSpa, trangThaiThucHien, soLuong, donGia,
                       thueSuat, giaDaBaoGomThue,
                       tienGiamPhanBo, tienTruocThue, tienThue)
                    VALUES (?, ?, ?, ?, ?, 'CHO_LAM', 1, ?, ?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement ps = con.prepareStatement(sqlCtSpa)) {
                    for (int i = 0; i < gioSpa.size(); i++) {
                        BanHangService.DongSpa dong = gioSpa.get(i);
                        BigDecimal giamSpa = ketQuaKM == null ? BigDecimal.ZERO :
                                ketQuaKM.spaSauGiam().get(i).giamPhanBo();
                        var tienSpaSauGiam = tinhThue.spa(
                                dong.donGiaDaChot().subtract(giamSpa), dong.giaDaBaoGomThue());
                        BigDecimal truoc = tienSpaSauGiam.truocThue();
                        BigDecimal thue = tienSpaSauGiam.tienThue();
                        ps.setString(1, maHD);
                        ps.setString(2, dong.maDichVu());
                        ps.setString(3, dong.maThuCung());
                        if (maLichSpa == null) ps.setNull(4, Types.VARCHAR);
                        else ps.setString(4, maLichSpa);
                        if (tiepNhan == null) ps.setNull(5, Types.VARCHAR);
                        else ps.setString(5, tiepNhan.maNVThoSpa());
                        ps.setBigDecimal(6, dong.donGiaDaChot());
                        ps.setBigDecimal(7, BanHangThueService.THUE_SUAT);
                        ps.setBoolean(8, dong.giaDaBaoGomThue());
                        ps.setBigDecimal(9, giamSpa);
                        ps.setBigDecimal(10, truoc);
                        ps.setBigDecimal(11, thue);
                        ps.executeUpdate();
                    }
                }

                if (diemSuDung > 0 || diemTich > 0) {
                    String sqlDiem = """
                        UPDATE dbo.KhachHang
                        SET diemTichLuy = diemTichLuy - ? + ?
                        WHERE maKH = ? AND diemTichLuy >= ?
                        """;

                    try (PreparedStatement ps = con.prepareStatement(sqlDiem)) {
                        ps.setInt(1, diemSuDung);
                        ps.setInt(2, diemTich);
                        ps.setString(3, maKH);
                        ps.setInt(4, diemSuDung);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                "Không thể cập nhật điểm khách hàng.");
                        }
                    }
                }

                // Lưu snapshot nhỏ gọn, mã hóa, cùng transaction với đơn và tồn kho.
                var hoaDonMoi = new HoaDonDAO().chiTiet(maHD).orElseThrow(
                        () -> new SQLException("Không đọc được hóa đơn vừa tạo."));
                byte[] banLuu = new HoaDonLuuTruService().maHoa(hoaDonMoi);
                new HoaDonLuuTruDAO().luu(con, maHD, banLuu);

                con.commit();
                return maHD;

            } catch (Exception e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException sqlError) {
                    throw sqlError;
                }
                throw new SQLException(
                    "Thanh toán thất bại: " + e.getMessage(), e);
            } finally {
                con.setAutoCommit(autoCommitCu);
            }
        }
    }

    /** Phải gọi bên trong transaction thanh toán, không mở/đóng connection riêng. */
    private String lienKetLichSauThanhToan(Connection con, TiepNhanSpaContext c)
            throws SQLException {
        // Chỉ có thợ đang hoạt động mới được nhận công việc.
        try (PreparedStatement ps = con.prepareStatement("""
                SELECT 1 FROM dbo.NhanVien WITH (HOLDLOCK)
                WHERE maNV = ? AND vaiTro = 'THO_SPA' AND dangHoatDong = 1
                """)) {
            ps.setString(1, c.maNVThoSpa());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Thợ Spa không hợp lệ hoặc đã ngừng làm việc.");
            }
        }
        // Kiểm tra lại khả năng phục vụ ngay trong transaction thanh toán: thợ có thể đã được
        // đặt lịch khác, hoặc dịch vụ/thợ/thời lượng thực tế khác với lịch hẹn ban đầu.
        String maLichBoQua = (c.maLichHen() == null || c.maLichHen().isBlank()) ? null : c.maLichHen();
        if (LichHenDAO.coTrungLich(con, c.maNVThoSpa(), c.thoiGianHen(), c.thoiGianKetThuc(), maLichBoQua, true))
            throw new SQLException("Thợ Spa đã có lịch trùng khung giờ "
                    + c.thoiGianHen().toLocalTime() + " - " + c.thoiGianKetThuc().toLocalTime()
                    + ". Vui lòng chọn thợ hoặc giờ khác.");
        // Cân nặng thực tế bổ sung hồ sơ nếu thú cưng chưa có cân nặng (không ghi đè số đã biết).
        try (PreparedStatement ps = con.prepareStatement("""
                UPDATE dbo.ThuCung SET canNang = ?
                WHERE maThuCung = ? AND maKH = ? AND canNang IS NULL
                """)) {
            ps.setBigDecimal(1, c.canNangThucTe());
            ps.setString(2, c.maThuCung());
            ps.setString(3, c.maKH());
            ps.executeUpdate();
        }
        String ghiChu = "Tiếp nhận: " + c.tinhTrangLong()
                + "; cân nặng " + c.canNangThucTe() + " kg"
                + (c.ghiChu().isBlank() ? "" : "; " + c.ghiChu());
        if (maLichBoQua != null) {
            // Giữ nguyên giờ hẹn (thoiGianHen) và ghi chú đặt lịch; nếu dịch vụ/thợ thực tế khác dự kiến
            // thì ghi lại giá trị đặt trước vào ghiChu để đối chiếu (vế phải UPDATE dùng giá trị cũ).
            String sql = """
                UPDATE dbo.LichHen
                SET trangThai = 'DA_TIEP_NHAN', maDichVu = ?, maNVThoSpa = ?,
                    thoiGianKetThuc = ?,
                    ghiChu = LEFT(CONCAT(COALESCE(ghiChu, N''),
                        CASE WHEN maDichVu <> ? THEN CONCAT(N' | Dịch vụ đặt trước: ', maDichVu) ELSE N'' END,
                        CASE WHEN maNVThoSpa IS NOT NULL AND maNVThoSpa <> ?
                             THEN CONCAT(N' | Thợ đặt trước: ', maNVThoSpa) ELSE N'' END,
                        N' | ', ?), 1000)
                WHERE maLichHen = ? AND maKH = ? AND maThuCung = ?
                  AND trangThai = 'CHO_TIEP_NHAN'
                """;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, c.dichVu().get(0).maDichVu());
                ps.setString(2, c.maNVThoSpa());
                ps.setTimestamp(3, Timestamp.valueOf(c.thoiGianKetThuc()));
                ps.setString(4, c.dichVu().get(0).maDichVu());
                ps.setString(5, c.maNVThoSpa());
                ps.setNString(6, ghiChu);
                ps.setString(7, c.maLichHen());
                ps.setString(8, c.maKH());
                ps.setString(9, c.maThuCung());
                if (ps.executeUpdate() != 1)
                    throw new SQLException("Lịch hẹn đã được tiếp nhận, hủy hoặc không đúng khách hàng.");
            }
            return c.maLichHen();
        }
        // Khách đến trực tiếp (không đặt trước): tạo bản ghi công việc Spa trong cùng transaction,
        // đánh dấu rõ trong ghiChu để phân biệt với lịch đặt trước, không tạo phiếu treo.
        String maLich = "LH" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 18).toUpperCase();
        String sql = """
            INSERT INTO dbo.LichHen
                (maLichHen, thoiGianHen, thoiGianKetThuc, trangThai,
                 maKH, maThuCung, maDichVu, maNVThoSpa, ghiChu)
            VALUES (?, ?, ?, 'DA_TIEP_NHAN', ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maLich);
            ps.setTimestamp(2, Timestamp.valueOf(c.thoiGianHen()));
            ps.setTimestamp(3, Timestamp.valueOf(c.thoiGianKetThuc()));
            ps.setString(4, c.maKH());
            ps.setString(5, c.maThuCung());
            ps.setString(6, c.dichVu().get(0).maDichVu());
            ps.setString(7, c.maNVThoSpa());
            ps.setNString(8, "Khách đến trực tiếp (không đặt trước). " + ghiChu);
            ps.executeUpdate();
        }
        return maLich;
    }

    private KhachHangBanHang layKhachHang(
            Connection con, String maKH) throws SQLException {

        String sql = """
            SELECT maKH, hoTen, soDienThoai,
                   hangTV, diemTichLuy
            FROM dbo.KhachHang WITH (UPDLOCK, HOLDLOCK)
            WHERE maKH = ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maKH);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                        "Không tìm thấy khách hàng: " + maKH);
                }

                return new KhachHangBanHang(
                    rs.getString("maKH"),
                    rs.getString("hoTen"),
                    rs.getString("soDienThoai"),
                    rs.getString("hangTV"),
                    rs.getInt("diemTichLuy")
                );
            }
        }
    }

    private void kiemTraNhanVien(
            Connection con, String maNV) throws SQLException {

        String sql = """
            SELECT 1 FROM dbo.NhanVien
            WHERE maNV = ? AND dangHoatDong = 1
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                        "Nhân viên không tồn tại hoặc đã ngừng hoạt động.");
                }
            }
        }
    }

    private String layCaDangMo(
            Connection con, String maNV) throws SQLException {

        String sql = """
            SELECT TOP 1 maCa
            FROM dbo.CaLamViec
            WHERE maNV = ? AND trangThai = 'DANG_MO'
            ORDER BY thoiGianBatDau DESC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                        "Nhân viên chưa có ca làm việc đang mở.");
                }
                return rs.getString("maCa");
            }
        }
    }
}
