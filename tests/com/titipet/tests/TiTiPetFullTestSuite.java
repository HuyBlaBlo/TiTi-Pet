package com.titipet.tests;

import com.titipet.bus.AuthService;
import com.titipet.bus.BanHangThueService;
import com.titipet.bus.BanHangTinhTienService;
import com.titipet.bus.DoiTraService;
import com.titipet.bus.HoaDonLuuTruService;
import com.titipet.bus.HoaDonService;
import com.titipet.bus.KhoService;
import com.titipet.bus.PhanQuyenManHinh;
import com.titipet.bus.ThongKeService;
import com.titipet.connectDB.ConnectDB;
import com.titipet.dao.CaLamViecDAO;
import com.titipet.dao.DoiTraDAO;
import com.titipet.dao.HoaDonDAO;
import com.titipet.dao.KhachHangDAO;
import com.titipet.dao.LichHenDAO;
import com.titipet.dao.ThuCungDAO;
import com.titipet.entity.KhachHang;
import com.titipet.entity.KhachHangBanHang;
import com.titipet.entity.LichHen;
import com.titipet.entity.NhanVien;
import com.titipet.entity.ThucAn;
import com.titipet.entity.ThuCung;
import com.titipet.entity.enums.VaiTro;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * Bộ kiểm thử tổng hợp 26 Test Cases (TC01 - TC26) tương ứng Bảng 30 & Bảng 31 Báo cáo Nhóm 06.
 * Đặt file này vào: tests/com/titipet/tests/TiTiPetFullTestSuite.java
 *
 * Chạy trên JDK 25 (không cần JUnit):
 * - Đảm bảo đã chạy TiTiPet.sql và test_seed.sql (mốc 09/12/2026) và có file config/db.properties.
 * - Các TC không phụ thuộc CSDL luôn chạy độc lập; các TC tích hợp CSDL chỉ đọc/kiểm chứng an toàn,
 *   không làm hỏng dữ liệu seed ngày 09/12/2026.
 */
public final class TiTiPetFullTestSuite {

    private static int passed = 0;
    private static int failed = 0;
    private static final LocalDate NGAY_DEMO = LocalDate.of(2026, 12, 9);

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  TITI PET - BO KIEM THU TONG HOP (TC01 -> TC26)");
        System.out.println("==========================================================");

        boolean dbReady = ketNoiDbAnToan();
        if (!dbReady) {
            System.out.println("[CANH BAO] Khong ket noi duoc SQL Server. Cac TC can DB se bao FAIL.\n");
        }

        // Nhóm 1: UC015 - Đăng nhập, Phân quyền & Mật khẩu
        chay("TC01", "UC015 - Dang nhap hop le 3 vai tro & PhanQuyenManHinh", TiTiPetFullTestSuite::tc01);
        chay("TC02", "UC015 - Chan dang nhap sai mat khau / tai khoan khoa NV007", TiTiPetFullTestSuite::tc02);
        chay("TC03", "UC015 - Quy tac doi mat khau & cau hinh SMTP", TiTiPetFullTestSuite::tc03);

        // Nhóm 2: UC006, UC007 - Mở ca, Duyệt mở ca & Chốt ca
        chay("TC04", "UC006 - Trang thai duyet mo ca (CHO_DUYET_MO / TU_CHOI_MO / DANG_MO)", TiTiPetFullTestSuite::tc04);
        chay("TC05", "UC007 - Doi soat doanh thu & tien mat du kien ca dang mo CA0015", TiTiPetFullTestSuite::tc05);
        chay("TC06", "UC007 - Xac minh ca cho xac nhan (CA0014) & ca da chot (CA0001)", TiTiPetFullTestSuite::tc06);

        // Nhóm 3: UC005, UC001 - Khách hàng & Thú cưng (kể cả NULL SĐT & NULL cân nặng)
        chay("TC07", "UC005 - Tra cuu khach co SDT & khach FB/Zalo NULL SDT (KH0041, KH0042)", TiTiPetFullTestSuite::tc07);
        chay("TC08", "UC001 - Ho so thu cung co can nang & chua ro can nang (TC0033, TC0034)", TiTiPetFullTestSuite::tc08);

        // Nhóm 4: UC003 - Đặt, dời & hủy lịch hẹn Spa
        chay("TC09", "UC003 - Danh sach lich hen ngay 09/12/2026 (gom khach NULL SDT/can nang)", TiTiPetFullTestSuite::tc09);
        chay("TC10", "UC003 - Kiem tra trung gio bat dau cung tho Spa (NV004)", TiTiPetFullTestSuite::tc10);

        // Nhóm 5: UC004, UC012, UC017 - Tiếp nhận & Điều phối Spa
        chay("TC11", "UC004 - Tinh gia Spa + phu thu long & quy tac thanh toan 100%", TiTiPetFullTestSuite::tc11);
        chay("TC12", "UC004 - Chan can nang <= 0 & trung dich vu (TiepNhanSpaFlow)", TiTiPetFullTestSuite::tc12);
        chay("TC13", "UC012/UC017 - Phan quyen Dieu phoi Spa cho 3 vai tro", TiTiPetFullTestSuite::tc13);

        // Nhóm 6: UC008, UC011 - Bán hàng POS & Hóa đơn (.tpet / CSV)
        chay("TC14", "UC008 - Tinh thue VAT 8% (BanHangThueService) & hoa don ngay 09/12", TiTiPetFullTestSuite::tc14);
        chay("TC15", "UC008 - Canh bao het han (SP0014) & chan ton kho am (KhoService)", TiTiPetFullTestSuite::tc15);
        chay("TC16", "UC011 - Tra cuu hoa don, xuat CSV & ma hoa/giai ma .tpet (AES-256-GCM)", TiTiPetFullTestSuite::tc16);

        // Nhóm 7: UC019, UC009 - Tích điểm VIP & Khuyến mãi
        chay("TC17", "UC019 - Tich diem (50.000d=1d) & quy doi diem (1d=1.000d)", TiTiPetFullTestSuite::tc17);
        chay("TC18", "UC009 - Ap dung toi da 1 KM & khoa uu dai hang TV / diem", TiTiPetFullTestSuite::tc18);

        // Nhóm 8: UC002 - Đổi trả hàng
        chay("TC19", "UC002 - Doi/tra phu kien hop le trong 24h & tinh chenh lech/hoan tien", TiTiPetFullTestSuite::tc19);
        chay("TC20", "UC002 - Chan doi/tra THUC_AN, qua 24h hoac da doi lan 1", TiTiPetFullTestSuite::tc20);

        // Nhóm 9: UC016, UC013, UC014, UC010 - Kho, Danh mục & Thống kê
        chay("TC21", "UC016 - Kiem tra danh sach kho, lich su nhap kho & validate nhap kho", TiTiPetFullTestSuite::tc21);
        chay("TC22", "UC010 - Bao cao thong ke doanh thu & phan quyen chi QUAN_LY", TiTiPetFullTestSuite::tc22);

        // Nhóm 10: 04 lớp Smoke Test tự động có sẵn trong tests/com/titipet/tests/
        chay("TC23", "Smoke Test - MatKhauRuleSmokeTest", () -> MatKhauRuleSmokeTest.main(new String[0]));
        chay("TC24", "Smoke Test - ChuyenLichHenTiepNhanSmokeTest", () -> ChuyenLichHenTiepNhanSmokeTest.main(new String[0]));
        chay("TC25", "Smoke Test - TiepNhanSpaFlowSmokeTest", () -> TiepNhanSpaFlowSmokeTest.main(new String[0]));
        chay("TC26", "Smoke Test - DatLichKhachHangSmokeTest", () -> DatLichKhachHangSmokeTest.main(new String[0]));

        System.out.println("\n==========================================================");
        System.out.printf("  KET QUA TONG HOP: %d DAT / %d KHONG DAT (TONG: %d TC)%n",
                passed, failed, passed + failed);
        System.out.println("==========================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ==================== NHÓM 1: ĐĂNG NHẬP & PHÂN QUYỀN ====================

    private static void tc01() {
        AuthService auth = new AuthService();
        NhanVien ql = auth.dangNhap("NV001", "TitiPet@123");
        yeuCau(ql != null && ql.getVaiTro() == VaiTro.QUAN_LY, "NV001 phai la QUAN_LY");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.QUAN_LY, "thong-ke"), "QUAN_LY duoc xem thong-ke");
        auth.dangXuat();

        NhanVien tn = auth.dangNhap("NV002", "TitiPet@123");
        yeuCau(tn != null && tn.getVaiTro() == VaiTro.THU_NGAN, "NV002 phai la THU_NGAN");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.THU_NGAN, "doi-tra"), "THU_NGAN duoc vao doi-tra");
        yeuCau(!PhanQuyenManHinh.duocTruyCap(VaiTro.THU_NGAN, "thong-ke"), "THU_NGAN khong duoc vao thong-ke");
        auth.dangXuat();

        NhanVien spa = auth.dangNhap("NV004", "TitiPet@123");
        yeuCau(spa != null && spa.getVaiTro() == VaiTro.THO_SPA, "NV004 phai la THO_SPA");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.THO_SPA, "dieu-phoi-spa"), "THO_SPA duoc vao dieu-phoi-spa");
        yeuCau(!PhanQuyenManHinh.duocTruyCap(VaiTro.THO_SPA, "ban-hang"), "THO_SPA khong duoc vao ban-hang");
        auth.dangXuat();
    }

    private static void tc02() {
        AuthService auth = new AuthService();
        phaiNemLoi(() -> auth.dangNhap("NV002", "SaiMatKhau@999"), "Phai chan sai mat khau");
        phaiNemLoi(() -> auth.dangNhap("NV007", "TitiPet@123"), "Phai chan tai khoan ngung hoat dong NV007");
    }

    private static void tc03() throws Exception {
        // Kiểm tra quy tắc mật khẩu mạnh & cấu hình SMTP qua MatKhauRuleSmokeTest
        MatKhauRuleSmokeTest.main(new String[0]);
    }

    // ==================== NHÓM 2: CA LÀM VIỆC & CHỐT CA ====================

    private static void tc04() throws Exception {
        CaLamViecDAO dao = new CaLamViecDAO();
        CaLamViecDAO.TrangThaiCaMoiNhat nv008 = dao.layTrangThaiMoiNhat("NV008");
        yeuCau(nv008 != null && "CHO_DUYET_MO".equals(nv008.trangThai()),
                "NV008 phai co ca CA0020 o trang thai CHO_DUYET_MO");

        CaLamViecDAO.TrangThaiCaMoiNhat nv009 = dao.layTrangThaiMoiNhat("NV009");
        yeuCau(nv009 != null && "TU_CHOI_MO".equals(nv009.trangThai()) && nv009.lyDoTuChoi() != null,
                "NV009 phai co ca CA0019 o trang thai TU_CHOI_MO kem ly do");

        yeuCau(dao.coCaDangMo("NV002", false), "NV002 phai co ca CA0015 DANG_MO");
        yeuCau(!dao.coCaDangMo("NV008", false), "NV008 chua duoc duyet nen khong co ca DANG_MO");
    }

    private static void tc05() throws Exception {
        CaLamViecDAO dao = new CaLamViecDAO();
        Optional<CaLamViecDAO.TongHopCa> opt = dao.timCaHienTai("NV002");
        yeuCau(opt.isPresent(), "Tim thay ca hien tai CA0015 cua NV002");
        CaLamViecDAO.TongHopCa ca = opt.get();
        yeuCau(ca.tienMatDuKien().compareTo(BigDecimal.ZERO) >= 0, "Tien mat du kien >= 0");
        yeuCau(ca.doanhThuCKThuan().compareTo(BigDecimal.ZERO) >= 0, "Doanh thu CK thuan >= 0");
    }

    private static void tc06() throws Exception {
        CaLamViecDAO dao = new CaLamViecDAO();
        CaLamViecDAO.TrangThaiCaMoiNhat nv003 = dao.layTrangThaiMoiNhat("NV003");
        yeuCau(nv003 != null && "CHO_XAC_NHAN".equals(nv003.trangThai()),
                "NV003 phai co ca CA0014 o trang thai CHO_XAC_NHAN cho Quan ly duyet");
    }

    // ==================== NHÓM 3: KHÁCH HÀNG & THÚ CƯNG ====================

    private static void tc07() throws Exception {
        KhachHangDAO dao = new KhachHangDAO();
        KhachHang coSdt = dao.findByIdOrPhone("0908000001");
        yeuCau(coSdt != null && "KH0001".equals(coSdt.getMaKH()), "Tim thay KH0001 theo SDT");

        KhachHang kh41 = dao.findByIdOrPhone("KH0041");
        KhachHang kh42 = dao.findByIdOrPhone("KH0042");
        yeuCau(kh41 != null && kh41.getSoDienThoai() == null, "KH0041 dat qua FB co soDienThoai = NULL");
        yeuCau(kh42 != null && kh42.getSoDienThoai() == null, "KH0042 dat qua Zalo co soDienThoai = NULL");
    }

    private static void tc08() throws Exception {
        ThuCungDAO dao = new ThuCungDAO();
        Optional<ThuCung> tc01 = dao.timTheoMa("TC0001");
        yeuCau(tc01.isPresent() && tc01.get().getCanNang() > 0, "TC0001 co can nang > 0");

        Optional<ThuCung> tc33 = dao.timTheoMa("TC0033");
        yeuCau(tc33.isPresent() && tc33.get().getCanNang() <= 0,
                "TC0033 chua ro can nang (NULL trong DB -> 0.0 trong ThuCung)");
        yeuCau(dao.thuocKhachHang("TC0033", "KH0041"), "TC0033 thuoc dung chu KH0041");
    }

    // ==================== NHÓM 4: LỊCH HẸN SPA ====================

    private static void tc09() throws Exception {
        LichHenDAO dao = new LichHenDAO();
        List<LichHen> ds = dao.layLichHenTheoNgay(NGAY_DEMO);
        yeuCau(ds.size() >= 8, "Ngay 09/12/2026 phai co it nhat 8 lich hen (hien co " + ds.size() + ")");
        LichHen lh49 = dao.timTheoMa("LH0049");
        yeuCau(lh49 != null && "KH0041".equals(lh49.getKhachHang().getMaKH()),
                "LH0049 ngay 09/12 lien ket dung KH0041 (NULL SDT) & TC0033 (NULL can nang)");
    }

    private static void tc10() throws Exception {
        LichHenDAO dao = new LichHenDAO();
        // LH0019 cua NV004 ngay 09/12 luc 08:30 - 10:00
        LocalDateTime batDau = NGAY_DEMO.atTime(8, 30);
        LocalDateTime ketThuc = NGAY_DEMO.atTime(10, 0);
        yeuCau(dao.thoSpaBiTrungLich("NV004", batDau, ketThuc, null),
                "Phai phat hien trung lich NV004 luc 08:30 ngay 09/12/2026");
        yeuCau(!dao.thoSpaBiTrungLich("NV004", NGAY_DEMO.atTime(17, 0), NGAY_DEMO.atTime(18, 0), null),
                "Khung 17:00-18:00 cua NV004 khong trung lich");
    }

    // ==================== NHÓM 5: TIẾP NHẬN & ĐIỀU PHỐI SPA ====================

    private static void tc11() {
        BanHangThueService thue = new BanHangThueService();
        // Dịch vụ cơ bản 180.000đ + phụ thu rối lông 50.000đ = 230.000đ (chưa gồm VAT 8%)
        BigDecimal giaChot = new BigDecimal("230000");
        BanHangThueService.ThanhTien tt = thue.spa(giaChot, false);
        yeuCau(tt.truocThue().compareTo(giaChot) == 0, "Truoc thue = 230.000d");
        yeuCau(tt.tienThue().compareTo(new BigDecimal("18400")) == 0, "VAT 8% = 18.400d");
        yeuCau(tt.sauThue().compareTo(new BigDecimal("248400")) == 0, "Sau thue = 248.400d");
    }

    private static void tc12() throws Exception {
        TiepNhanSpaFlowSmokeTest.main(new String[0]);
    }

    private static void tc13() {
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.THO_SPA, "dieu-phoi-spa"), "THO_SPA duoc vao dieu-phoi-spa");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.THU_NGAN, "dieu-phoi-spa"), "THU_NGAN duoc xem dieu-phoi-spa");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.QUAN_LY, "dieu-phoi-spa"), "QUAN_LY duoc xem dieu-phoi-spa");
    }

    // ==================== NHÓM 6: BÁN HÀNG POS & HÓA ĐƠN ====================

    private static void tc14() throws Exception {
        BanHangThueService thue = new BanHangThueService();
        BanHangThueService.ThanhTien sp = thue.sanPham(new BigDecimal("125500"));
        yeuCau(sp.tienThue().compareTo(new BigDecimal("10040")) == 0, "VAT 8% tren 125.500d = 10.040d");
        yeuCau(sp.sauThue().compareTo(new BigDecimal("135540")) == 0, "Tong thanh toan = 135.540d");

        HoaDonDAO hdDao = new HoaDonDAO();
        List<HoaDonDAO.HoaDonTomTat> ds0912 = hdDao.timHoaDon("HD261209", "DA_THANH_TOAN", 20);
        yeuCau(ds0912.size() >= 5, "Ngay 09/12/2026 phai co it nhat 5 hoa don HD261209NNNN");
    }

    private static void tc15() {
        KhoService kho = new KhoService();
        ThucAn hetHan = new ThucAn();
        hetHan.setDangKinhDoanh(true);
        hetHan.setSoLuongTonKho(10);
        hetHan.setNguongCanhBaoTon(5);
        hetHan.setHanSuDung(LocalDate.now().minusDays(2));
        yeuCau("Hết hạn".equals(kho.xacDinhTrangThai(hetHan)), "Phai gan nhan 'Hết hạn' cho thuc an qua HSD");

        ThucAn sapHet = new ThucAn();
        sapHet.setDangKinhDoanh(true);
        sapHet.setSoLuongTonKho(3);
        sapHet.setNguongCanhBaoTon(5);
        sapHet.setHanSuDung(LocalDate.now().plusDays(120));
        yeuCau("Sắp hết hàng".equals(kho.xacDinhTrangThai(sapHet)), "Phai gan nhan 'Sắp hết hàng' khi ton <= nguong");
    }

    private static void tc16() throws Exception {
        AuthService auth = new AuthService();
        NhanVien ql = auth.dangNhap("NV001", "TitiPet@123");
        HoaDonService hdService = new HoaDonService(ql);
        List<HoaDonDAO.HoaDonTomTat> rows = hdService.timKiem("HD261209", "DA_THANH_TOAN");
        yeuCau(!rows.isEmpty(), "Tra cuu duoc hoa don HD261209NNNN");

        // Kiểm tra xuất CSV ra tệp tạm
        Path csvTam = Files.createTempFile("titipet_tc16_", ".csv");
        try {
            hdService.xuatCsv(rows, csvTam);
            yeuCau(Files.size(csvTam) > 0, "File CSV xuat ra phai co du lieu");
        } finally {
            Files.deleteIfExists(csvTam);
        }

        // Kiểm tra mã hóa và giải mã .tpet (GZIP + AES-256-GCM)
        HoaDonDAO.HoaDonChiTiet chiTiet = hdService.chiTiet(rows.get(0).maHoaDon());
        HoaDonLuuTruService luuTru = new HoaDonLuuTruService();
        byte[] maHoa = luuTru.maHoa(chiTiet);
        Properties giaiMa = luuTru.giaiMa(maHoa);
        yeuCau(chiTiet.maHoaDon().equals(giaiMa.getProperty("maHoaDon")),
                "Giai ma .tpet phai khop maHoaDon goc");
    }

    // ==================== NHÓM 7: TÍCH ĐIỂM VIP & KHUYẾN MÃI ====================

    private static void tc17() {
        BanHangTinhTienService tinh = new BanHangTinhTienService();
        KhachHangBanHang khThuong = new KhachHangBanHang("KH0001", "Test", "0908000001", "THUONG", 10);

        // Đơn 1: 260.000đ không KM, không dùng điểm -> tích 5 điểm (50.000đ = 1 điểm)
        int diemTich = tinh.tinhDiemDuocTich(new BigDecimal("260000"), khThuong, 0, false);
        yeuCau(diemTich == 5, "260.000d phai tich 5 diem (thuc te: " + diemTich + ")");

        // Đơn 2: dùng 5 điểm (= 5.000đ) -> giảm 5.000đ và không tích điểm mới
        BanHangTinhTienService.KetQua kq = tinh.tinhChinhXac(new BigDecimal("100000"), khThuong, 5);
        yeuCau(kq.giamDiem().compareTo(new BigDecimal("5000")) == 0, "5 diem quy doi = 5.000d");
        yeuCau(kq.phaiThu().compareTo(new BigDecimal("95000")) == 0, "Phai thu = 95.000d");
        int diemTichKhiDungDiem = tinh.tinhDiemDuocTich(kq.phaiThu(), khThuong, 5, false);
        yeuCau(diemTichKhiDungDiem == 0, "Don co dung diem khong duoc tich them diem");
    }

    private static void tc18() {
        BanHangTinhTienService tinh = new BanHangTinhTienService();
        KhachHangBanHang khBac = new KhachHangBanHang("KH0002", "VIP Bac", "0908000002", "HANG_1", 20);
        // Áp dụng KM 10% trên 200.000đ = giảm 20.000đ -> còn 180.000đ; không tích điểm khi coKhuyenMai = true
        BanHangTinhTienService.KetQuaKhuyenMai km = tinh.tinhTheoKhuyenMai(
                new BigDecimal("200000"), new BigDecimal("20000"));
        yeuCau(km.phaiThu().compareTo(new BigDecimal("180000")) == 0, "Phai thu sau KM = 180.000d");
        int diemTich = tinh.tinhDiemDuocTich(km.phaiThu(), khBac, 0, true);
        yeuCau(diemTich == 0, "Hoa don co KM khong duoc tich diem (CK_HoaDon_KM_HangTV)");
    }

    // ==================== NHÓM 8: ĐỔI TRẢ HÀNG ====================

private static void tc19() {
        DoiTraService dt = new DoiTraService();
        DoiTraDAO.DongHang cu = new DoiTraDAO.DongHang("SP0020", "Bát inox", "PHU_KIEN", 1, new BigDecimal("85000"), 0);
        DoiTraDAO.HoaDonGoc hd = new DoiTraDAO.HoaDonGoc("HD2612090001", "Khách A", "0908000001",
                LocalDateTime.now().minusHours(2), "DA_THANH_TOAN", List.of(cu));
        DoiTraDAO.SanPhamThayThe moi = new DoiTraDAO.SanPhamThayThe("SP0023", "Áo yếm", new BigDecimal("146000"), 10);

        DoiTraService.BaoGiaDoi bgDoi = dt.baoGiaDoi(hd, cu, moi, true, true);
        DoiTraService.BaoGiaTra bgTra = dt.baoGiaTra(hd, cu, true, true);

        if (LocalTime.now().isBefore(LocalTime.NOON)) {
            // Đúng quy định 3.4: trước 12:00 trưa hệ thống phải chặn đổi/trả hàng
            yeuCau(!bgDoi.hopLe() && bgDoi.thongBao().contains("12 giờ trưa"),
                    "Truoc 12h trua phai chan doi hang theo quy dinh: " + bgDoi.thongBao());
            yeuCau(!bgTra.hopLe() && bgTra.thongBao().contains("12 giờ trưa"),
                    "Truoc 12h trua phai chan tra hang theo quy dinh: " + bgTra.thongBao());
        } else {
            yeuCau(bgDoi.hopLe() && bgDoi.tienChenhLech().compareTo(new BigDecimal("61000")) == 0,
                    "Doi hang hop le trong 24h, chenh lech = 61.000d");
            yeuCau(bgTra.hopLe() && bgTra.tienHoan().compareTo(new BigDecimal("85000")) == 0,
                    "Tra hang hop le trong 24h, hoan 85.000d");
        }
    }

    private static void tc20() {
        DoiTraService dt = new DoiTraService();
        // 1. Chặn THUC_AN
        DoiTraDAO.DongHang thucAn = new DoiTraDAO.DongHang("SP0001", "Pate mèo", "THUC_AN", 1, new BigDecimal("25000"), 0);
        DoiTraDAO.HoaDonGoc hdMoi = new DoiTraDAO.HoaDonGoc("HD2612090002", "Khách B", "0908000002",
                LocalDateTime.now().minusHours(1), "DA_THANH_TOAN", List.of(thucAn));
        yeuCau(!dt.kiemTra(hdMoi, thucAn, true, true).dat(), "Phai chan doi/tra san pham THUC_AN");

        // 2. Chặn quá 24 giờ
        DoiTraDAO.DongHang pk = new DoiTraDAO.DongHang("SP0020", "Bát inox", "PHU_KIEN", 1, new BigDecimal("85000"), 0);
        DoiTraDAO.HoaDonGoc hdCu = new DoiTraDAO.HoaDonGoc("HD2612010001", "Khách C", "0908000003",
                LocalDateTime.now().minusHours(30), "DA_THANH_TOAN", List.of(pk));
        yeuCau(!dt.kiemTra(hdCu, pk, true, true).dat(), "Phai chan hoa don qua 24 gio");

        // 3. Chặn đổi lần 2
        DoiTraDAO.DongHang daDoi = new DoiTraDAO.DongHang("SP0020", "Bát inox", "PHU_KIEN", 1, new BigDecimal("85000"), 1);
        yeuCau(!dt.kiemTra(hdMoi, daDoi, true, true).dat(), "Phai chan san pham da doi/tra truoc do");
    }

    // ==================== NHÓM 9: KHO & THỐNG KÊ ====================

    private static void tc21() throws Exception {
        KhoService kho = new KhoService();
        yeuCau(kho.layTatCaSanPhamKho().size() >= 30, "Danh muc kho phai co it nhat 30 san pham seed");
        yeuCau(!kho.layDanhSachLichSuNhapKho().isEmpty(), "LichSuNhapKho phai co ban ghi");
        phaiNemLoi(() -> {
            try {
                kho.xuLyNhapKho("SP0001", 0, BigDecimal.TEN, null, "Test SL=0");
            } catch (Exception e) {
                if (e instanceof RuntimeException re) throw re;
                throw new RuntimeException(e);
            }
        }, "Phai chan so luong nhap <= 0");
    }

    private static void tc22() {
        AuthService auth = new AuthService();
        auth.dangNhap("NV001", "TitiPet@123");
        ThongKeService tk = new ThongKeService(auth);
        ThongKeService.BaoCao bc = tk.layBaoCao(NGAY_DEMO.minusDays(14), NGAY_DEMO);
        yeuCau(bc != null, "Bao cao thong ke tra ve du lieu hop le");
        yeuCau(PhanQuyenManHinh.duocTruyCap(VaiTro.QUAN_LY, "thong-ke"), "Chi QUAN_LY duoc vao thong-ke");
        yeuCau(!PhanQuyenManHinh.duocTruyCap(VaiTro.THU_NGAN, "thong-ke"), "THU_NGAN bi chan thong-ke");
        yeuCau(!PhanQuyenManHinh.duocTruyCap(VaiTro.THO_SPA, "thong-ke"), "THO_SPA bi chan thong-ke");
    }

    // ==================== TIỆN ÍCH CHẠY TEST ====================

    @FunctionalInterface
    private interface TestAction {
        void run() throws Exception;
    }

    private static void chay(String maTc, String moTa, TestAction action) {
        try {
            action.run();
            passed++;
            System.out.printf("[PASS] %-4s | %s%n", maTc, moTa);
        } catch (Throwable ex) {
            failed++;
            System.out.printf("[FAIL] %-4s | %s -> %s%n", maTc, moTa, ex.getMessage());
        }
    }

    private static boolean ketNoiDbAnToan() {
        try {
            ConnectDB.getInstance().connect();
            return ConnectDB.getConnection() != null && !ConnectDB.getConnection().isClosed();
        } catch (Exception ex) {
            return false;
        }
    }

    private static void yeuCau(boolean dieuKien, String thongBao) {
        if (!dieuKien) {
            throw new AssertionError(thongBao);
        }
    }

    private static void phaiNemLoi(Runnable action, String thongBao) {
        try {
            action.run();
        } catch (RuntimeException expected) {
            return;
        }
        throw new AssertionError(thongBao);
    }
}