package com.titipet.gui;

import com.titipet.bus.AuthService;
import com.titipet.bus.HoaDonService;
import com.titipet.bus.MatKhauService;
import com.titipet.gui.dialog.ChangePasswordDialog;
import com.titipet.bus.PhanQuyenManHinh;
import com.titipet.bus.TiepNhanSpaContext;
import com.titipet.bus.ChuyenLichHenTiepNhanService;
import com.titipet.bus.ThongBaoService;
import com.titipet.bus.TrangThaiCaService;
import com.titipet.entity.NhanVien;
import com.titipet.entity.LichHen;
import com.titipet.entity.enums.VaiTro;
import com.titipet.gui.component.SidebarPanel;
import com.titipet.gui.component.TieuDeManHinhPanel;
import com.titipet.gui.component.TopBarPanel;
import com.titipet.gui.panel.BanHangPanel;
import com.titipet.gui.panel.ChotCaPanel;
import com.titipet.gui.panel.DoiTraPanel;
import com.titipet.gui.panel.HoaDonPanel;
import com.titipet.gui.panel.KhachHangPanel;
import com.titipet.gui.panel.KhoPanel;
import com.titipet.gui.panel.KhuyenMaiPanel;
import com.titipet.gui.panel.LichHenPanel;
import com.titipet.gui.panel.LichThoSpaPanel;
import com.titipet.gui.panel.SanPhamPanel;
import com.titipet.gui.panel.TiepNhanSpaPanel;
import com.titipet.gui.panel.ThuCungPanel;
import com.titipet.gui.panel.ThongKePanel;
import com.titipet.gui.panel.TrangChuPanel;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.sql.SQLException;

public class MainFrame extends JFrame {
    // Mã màn hình dùng chung với các mục trong SidebarPanel.
    public static final String TRANG_CHU = "trang-chu";
    public static final String CHOT_CA = "chot-ca";
    public static final String LICH_HEN = "lich-hen";
    public static final String TIEP_NHAN_SPA = "tiep-nhan-spa";
    public static final String DIEU_PHOI_SPA = "dieu-phoi-spa";
    public static final String BAN_HANG = "ban-hang";
    public static final String DOI_TRA = "doi-tra";
    public static final String HOA_DON = "hoa-don";
    public static final String KHACH_HANG = "khach-hang";
    public static final String THU_CUNG = "thu-cung";
    public static final String KHO = "kho";
    public static final String DICH_VU_SAN_PHAM = "dich-vu-san-pham";
    public static final String KHUYEN_MAI = "khuyen-mai";
    public static final String THONG_KE = "thong-ke";

    /** Các màn hình không hiện nút "Hướng dẫn sử dụng" ở thanh trên cùng. */
    private static final java.util.Set<String> MAN_HINH_AN_HUONG_DAN =
            java.util.Set.of(CHOT_CA, LICH_HEN, BAN_HANG, KHO);

    private static final String PANEL_TRONG = "panel-trong";
    private static final Color CONTENT_BACKGROUND = new Color(245, 248, 254);

    private final AuthService authService;
    private final PhanQuyenManHinh phanQuyenManHinh;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JPanel> panels = new HashMap<>();
    private final SidebarPanel sidebar;
    private final TopBarPanel topBar;
    private String manHinhHienTai = TRANG_CHU;
    private final TrangThaiCaService trangThaiCaService = new TrangThaiCaService();
    private boolean dangTaiCa = false;
    private final ThongBaoService thongBaoService = new ThongBaoService();
    private boolean dangTaiThongBao = false;
    private int nhipThongBao = 0;
    /**
     * Danh sách header đã đăng ký theo mã màn hình. Panel được tạo muộn (lần đầu mở menu)
     * nên MainFrame lập danh sách này lúc đăng ký để cập nhật ca và tên màn hình tập trung,
     * không phải quét cây component hay so khớp chuỗi trên giao diện.
     */
    private final Map<String, List<TieuDeManHinhPanel>> tieuDeTheoManHinh = new HashMap<>();
    /** Trạng thái ca lần đọc gần nhất; áp cho header mới đăng ký trước khi lần đọc kế tiếp xong. */
    private boolean caDangMo = false;

    public MainFrame(AuthService authService) {
        super("TiTiPet - Quản lý cửa hàng");
        this.authService = Objects.requireNonNull(authService);
        if (!authService.daDangNhap()) {
            throw new IllegalStateException("Cần đăng nhập trước khi mở cửa sổ chính.");
        }
        phanQuyenManHinh = new PhanQuyenManHinh(authService);
        String tenNhanVien = authService.getNhanVienDangNhap()
                .map(nhanVien -> nhanVien.getHoTen())
                .orElse("TiTi Pet");
        String vaiTro = layTenVaiTro();

        sidebar = new SidebarPanel(tenNhanVien, vaiTro, this::hienThiManHinh, this::dangXuat,
                phanQuyenManHinh::duocTruyCap);
        topBar = new TopBarPanel(tenNhanVien, vaiTro, this::dangXuat, () -> moDoiMatKhau(false));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        taoGiaoDien();
        hienThiManHinh(TRANG_CHU);
        cauHinhCuaSo();
        // Dong bo badge ca tren tat ca man hinh khi thu ngan mo/chot ca.
        javax.swing.Timer capNhatCa = new javax.swing.Timer(5000, e -> {
            taiTrangThaiCa();
            // Dùng chung timer này, đếm thông báo thưa hơn (mỗi 30 giây) cho nhẹ DB.
            if (++nhipThongBao % 6 == 0) taiThongBao();
        });
        capNhatCa.start();
        topBar.setKhiChonThongBao(this::hienThiManHinh);
        SwingUtilities.invokeLater(this::taiTrangThaiCa);
        SwingUtilities.invokeLater(this::taiThongBao);
        // Đăng nhập bằng mật khẩu tạm: bắt buộc đổi ngay (dialog modal khóa mọi chức năng khác).
        boolean canDoiMatKhau = authService.getNhanVienDangNhap()
                .map(NhanVien::isDoiMatKhauLanDau).orElse(false);
        if (canDoiMatKhau) {
            SwingUtilities.invokeLater(() -> moDoiMatKhau(true));
        }
    }

    /** Đổi mật khẩu xong thì đăng xuất; dialog bắt buộc bị đóng/hủy cũng đăng xuất. */
    private void moDoiMatKhau(boolean batBuoc) {
        String maNV = authService.getNhanVienDangNhap().map(NhanVien::getMaNV).orElse(null);
        if (maNV == null) return;
        ChangePasswordDialog dialog = new ChangePasswordDialog(this, new MatKhauService(), maNV, batBuoc);
        dialog.setVisible(true);
        if (dialog.daDoiThanhCong()) {
            dangXuat("Đổi mật khẩu thành công, vui lòng đăng nhập lại");
        } else if (batBuoc) {
            dangXuat();
        }
    }

    /** Trang chủ dùng cùng phiên đăng nhập để tải đúng dữ liệu theo vai trò. */
    private void dangKyTrangChu(String tenNhanVien) {
        dangKyPanel(TRANG_CHU, new TrangChuPanel(authService, tenNhanVien, this::hienThiManHinh));
    }

    /** Mở/chốt ca cần mã nhân viên và vai trò để hiện đúng chức năng. */
    private void dangKyChotCa(String maNV, VaiTro vaiTro) {
        dangKyPanel(CHOT_CA, new ChotCaPanel(maNV, vaiTro));
    }

    /** Mục Đặt lịch hẹn Spa; nối nút Tiếp nhận đến màn hình thú cưng. */
    private void dangKyLichHen() {
        LichHenPanel panel = new LichHenPanel();
        panel.setOnTiepNhan(this::moTiepNhanTuLichHen);
        dangKyPanel(LICH_HEN, panel);
    }

    /**
     * Lịch đã đặt -> Tiếp nhận. Không cập nhật trạng thái ở đây;
     * trạng thái DA_TIEP_NHAN chỉ được ghi cùng hóa đơn đã thanh toán.
     */
    public void moTiepNhanTuLichHen(LichHen lichDuocChon) {
        if (!phanQuyenManHinh.duocTruyCap(TIEP_NHAN_SPA)) {
            JOptionPane.showMessageDialog(this, "Tài khoản không có quyền tiếp nhận thú cưng.");
            return;
        }
        try {
            if (lichDuocChon == null)
                throw new IllegalArgumentException("Chưa chọn lịch hẹn.");
            LichHen lichMoiNhat = new ChuyenLichHenTiepNhanService()
                    .layLichChoTiepNhan(lichDuocChon.getMaLichHen());
            hienThiManHinh(TIEP_NHAN_SPA); // hàm này tải lại panel, nên nạp lịch SAU KHI mở
            ((TiepNhanSpaPanel) panels.get(TIEP_NHAN_SPA)).napLichHenDaDat(lichMoiNhat);
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể tiếp nhận lịch hẹn", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** POS cần mã nhân viên đăng nhập khi tạo giao dịch. */
    private void dangKyBanHang(String maNV) {
        BanHangPanel panel = new BanHangPanel();
        panel.setMaNhanVienDangNhap(maNV);
        dangKyPanel(BAN_HANG, panel);
    }

    /** Điều hướng từ Tiếp nhận Spa sang POS, giữ các dòng Spa đã chốt giá. */
    public void moBanHangTuTiepNhan(TiepNhanSpaContext yeuCau) {
        if (!phanQuyenManHinh.duocTruyCap(BAN_HANG)) {
            JOptionPane.showMessageDialog(this, "Tài khoản không có quyền lập hóa đơn.");
            return;
        }
        try {
            dangKyPanelKhiMoLanDau(BAN_HANG);
            ((BanHangPanel) panels.get(BAN_HANG)).napTuTiepNhan(yeuCau);
            hienThiManHinh(BAN_HANG);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể mở POS",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Đổi trả cần mã nhân viên để xác nhận giao dịch. */
    private void dangKyDoiTra(String maNV) {
        dangKyPanel(DOI_TRA, new DoiTraPanel(maNV));
    }

    /** Khách hàng & VIP dùng AuthService để kiểm tra quyền trên màn hình. */
    private void dangKyKhachHang() {
        dangKyPanel(KHACH_HANG, new KhachHangPanel(authService));
    }

    /** Mục Hồ sơ thú cưng nhận nhân viên đăng nhập để kiểm tra quyền thao tác. */
    private void dangKyThuCung(NhanVien nhanVien) {
        dangKyPanel(THU_CUNG, new ThuCungPanel(nhanVien));
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout());
        JPanel workspace = new JPanel(new BorderLayout());
        JPanel emptyPanel = new JPanel();
        emptyPanel.setBackground(CONTENT_BACKGROUND);
        contentPanel.setBackground(CONTENT_BACKGROUND);
        contentPanel.add(emptyPanel, PANEL_TRONG);

        workspace.add(topBar, BorderLayout.NORTH);
        workspace.add(contentPanel, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.WEST);
        root.add(workspace, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void cauHinhCuaSo() {
        GraphicsConfiguration configuration = getGraphicsConfiguration();
        Rectangle screen = configuration.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        Rectangle workArea = new Rectangle(
                screen.x + insets.left, screen.y + insets.top,
                screen.width - insets.left - insets.right,
                screen.height - insets.top - insets.bottom
        );
        setPreferredSize(workArea.getSize());
        setMinimumSize(new Dimension(Math.min(900, workArea.width), Math.min(600, workArea.height)));
        setMaximizedBounds(workArea);
        pack();
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    /**
     * gọi các panel sau
     * frame.dangKyPanel(MainFrame.BAN_HANG,new BangHangPanel())
     */
    public void dangKyPanel(String maManHinh, JPanel panel) {
        kiemTraMaManHinh(maManHinh);
        if (!phanQuyenManHinh.duocTruyCap(maManHinh)) {
            throw new SecurityException("Không có quyền đăng ký màn hình: " + maManHinh);
        }
        Objects.requireNonNull(panel, "Panel không được null.");
        JPanel oldPanel = panels.get(maManHinh);
        if (oldPanel == panel) {
            return;
        }
        if (panels.containsValue(panel)) {
            throw new IllegalArgumentException("Mỗi màn hình cần một đối tượng panel riêng.");
        }
        if (oldPanel != null) {
            contentPanel.remove(oldPanel);
        }
        panels.put(maManHinh, panel);
        dangKyTieuDe(maManHinh, panel);
        contentPanel.add(panel, maManHinh);
        if (maManHinh.equals(manHinhHienTai)) {
            cardLayout.show(contentPanel, maManHinh);
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /** Chuyển menu, cập nhật tiêu đề và hiển thị panel tương ứng. */
    public void hienThiManHinh(String maManHinh) {
        kiemTraMaManHinh(maManHinh);
        if (!phanQuyenManHinh.duocTruyCap(maManHinh)) {
            // Nút menu đã được Swing chọn trước khi gọi callback; chọn lại màn hình cũ.
            sidebar.chonManHinh(manHinhHienTai);
            JOptionPane.showMessageDialog(this, "Màn hình này chưa cho phép tài khoản hiện tại truy cập.");
            return;
        }
        dangKyPanelKhiMoLanDau(maManHinh);
        manHinhHienTai = maManHinh;
        sidebar.chonManHinh(maManHinh);
        topBar.setTieuDe(sidebar.layTieuDe(maManHinh));
        // Một số màn hình không cần nút hướng dẫn; các màn khác giữ nguyên.
        topBar.setHienHuongDan(!MAN_HINH_AN_HUONG_DAN.contains(maManHinh));
        cardLayout.show(contentPanel, panels.containsKey(maManHinh) ? maManHinh : PANEL_TRONG);
        if (CHOT_CA.equals(maManHinh) && panels.get(CHOT_CA) instanceof ChotCaPanel chotCa) {
            chotCa.taiDuLieu();
        }
        if (HOA_DON.equals(maManHinh)) {
            ((HoaDonPanel) panels.get(HOA_DON)).taiDuLieu();
        }
        if (TRANG_CHU.equals(maManHinh)) {
            ((TrangChuPanel) panels.get(TRANG_CHU)).taiDuLieu();
        }
        if (THONG_KE.equals(maManHinh)) {
            ((ThongKePanel) panels.get(THONG_KE)).taiDuLieu();
        }
        if (DIEU_PHOI_SPA.equals(maManHinh)) {
            ((LichThoSpaPanel) panels.get(DIEU_PHOI_SPA)).taiDuLieu();
        }
        if (TIEP_NHAN_SPA.equals(maManHinh)) {
            ((TiepNhanSpaPanel) panels.get(TIEP_NHAN_SPA)).taiDuLieu();
        }
        if (LICH_HEN.equals(maManHinh)) {
            ((LichHenPanel) panels.get(LICH_HEN)).taiDuLieu();
        }
        taiTrangThaiCa();
        taiThongBao();
    }

    /**
     * Đếm thông báo ở luồng nền (SQL không được chạy trên EDT, sẽ làm đơ giao diện).
     * Lỗi truy vấn thì giữ số cũ trên chuông; cờ dangTaiThongBao chặn các lần đếm chồng nhau.
     */
    private void taiThongBao() {
        if (dangTaiThongBao || !isDisplayable()) return;
        NhanVien nv = authService.getNhanVienDangNhap().orElse(null);
        if (nv == null) return;
        dangTaiThongBao = true;
        new SwingWorker<List<ThongBaoService.MucThongBao>, Void>() {
            @Override protected List<ThongBaoService.MucThongBao> doInBackground() throws Exception {
                return thongBaoService.layThongBao(nv);
            }
            @Override protected void done() {
                dangTaiThongBao = false;
                try {
                    topBar.capNhatThongBao(get());
                } catch (Exception ignored) {
                    // giữ số cũ, không làm hỏng giao diện
                }
            }
        }.execute();
    }

    /** Khong truy van SQL tren EDT, chi cap nhat mau/nhan tren giao dien. */
    private void taiTrangThaiCa() {
        if (dangTaiCa || !isDisplayable()) return;
        NhanVien nv = authService.getNhanVienDangNhap().orElse(null);
        if (nv == null) return;
        dangTaiCa = true;
        new SwingWorker<Object[], Void>() {
            @Override protected Object[] doInBackground() throws Exception {
                boolean mo = trangThaiCaService.daMoCa(nv);
                // Thu ngân chưa có ca được duyệt: lấy lý do để chặn các màn hình cần ca.
                String chan = nv.getVaiTro() == VaiTro.THU_NGAN && !mo
                        ? trangThaiCaService.lyDoChanCa(nv.getMaNV()).orElse(null) : null;
                return new Object[] {mo, chan};
            }
            @Override protected void done() {
                dangTaiCa = false;
                try {
                    Object[] kq = get();
                    caDangMo = (Boolean) kq[0];
                    capNhatTatCaTieuDe();
                    String chan = (String) kq[1];
                    if (chan != null && (BAN_HANG.equals(manHinhHienTai) || DOI_TRA.equals(manHinhHienTai))) {
                        JOptionPane.showMessageDialog(MainFrame.this, chan,
                                "Chưa thể thao tác", JOptionPane.WARNING_MESSAGE);
                        hienThiManHinh(CHOT_CA);
                    }
                } catch (Exception ignored) {
                    // UI giu trang thai cu; Trang chu/Chot ca se hien loi truy van rieng.
                }
            }
        }.execute();
    }

    /**
     * Lập danh sách header của panel vừa đăng ký, gắn tên màn hình lấy từ menu
     * (nguồn duy nhất là SidebarPanel) và áp trạng thái ca đã biết.
     */
    private void dangKyTieuDe(String maManHinh, JPanel panel) {
        List<TieuDeManHinhPanel> cacTieuDe = TieuDeManHinhPanel.timTrong(panel);
        for (TieuDeManHinhPanel tieuDe : cacTieuDe) {
            tieuDe.setTieuDeTheoMenu(sidebar.layTieuDe(maManHinh));
            tieuDe.setCaDangMo(caDangMo);
        }
        tieuDeTheoManHinh.put(maManHinh, cacTieuDe);
    }

    /** Đẩy trạng thái ca (và ngày hiện tại) xuống mọi header đã đăng ký. */
    private void capNhatTatCaTieuDe() {
        for (List<TieuDeManHinhPanel> cacTieuDe : tieuDeTheoManHinh.values()) {
            for (TieuDeManHinhPanel tieuDe : cacTieuDe) {
                tieuDe.setCaDangMo(caDangMo);
                tieuDe.capNhatNgay();
            }
        }
    }

    /**
     * Các panel này đọc CSDL ngay trong constructor, nên chỉ tạo khi người dùng mở menu.
     * Truyền AuthService cho các module đã có kiểm tra vai trò riêng; không dùng
     * constructor mặc định của chúng vì constructor đó mặc định là quản lý.
     */
    private void dangKyPanelKhiMoLanDau(String maManHinh) {
        if (panels.containsKey(maManHinh)) {
            return;
        }

        NhanVien nhanVien = authService.getNhanVienDangNhap().orElseThrow();
        String maNV = nhanVien.getMaNV();
        switch (maManHinh) {
            case TRANG_CHU -> dangKyTrangChu(nhanVien.getHoTen());
            case CHOT_CA -> dangKyChotCa(maNV, nhanVien.getVaiTro());
            case LICH_HEN -> dangKyLichHen();
            case BAN_HANG -> dangKyBanHang(maNV);
            case DOI_TRA -> dangKyDoiTra(maNV);
            // Giữ màn hình hóa đơn đã có khi chuyển sang đăng ký panel theo quyền.
            case HOA_DON -> dangKyPanel(HOA_DON, new HoaDonPanel(new HoaDonService(nhanVien)));
            case KHACH_HANG -> dangKyKhachHang();
            case THU_CUNG -> dangKyThuCung(nhanVien);
            case TIEP_NHAN_SPA -> {
                TiepNhanSpaPanel tiepNhan = new TiepNhanSpaPanel();
                tiepNhan.setOnLapHoaDon(this::moBanHangTuTiepNhan);
                dangKyPanel(TIEP_NHAN_SPA, tiepNhan);
            }
            case DIEU_PHOI_SPA -> dangKyPanel(DIEU_PHOI_SPA,
                new LichThoSpaPanel(nhanVien.getVaiTro() == VaiTro.THO_SPA ? maNV : null));
            case KHO -> dangKyPanel(KHO, new KhoPanel(authService));
            case DICH_VU_SAN_PHAM -> dangKyPanel(DICH_VU_SAN_PHAM, new SanPhamPanel(authService));
            case KHUYEN_MAI -> dangKyPanel(KHUYEN_MAI, new KhuyenMaiPanel(authService));
            case THONG_KE -> dangKyPanel(THONG_KE, new ThongKePanel(authService));
            default -> {
            }
        }
    }

    private void kiemTraMaManHinh(String maManHinh) {
        if (sidebar.layTieuDe(maManHinh) == null) {
            throw new IllegalArgumentException("Mã màn hình không hợp lệ: " + maManHinh);
        }
    }

    private String layTenVaiTro() {
        return TopBarPanel.tenVaiTro(authService.getNhanVienDangNhap()
                .map(nhanVien -> nhanVien.getVaiTro()).orElse(null));
    }

    private void dangXuat() {
        dangXuat(null);
    }

    private void dangXuat(String thongBao) {
        authService.dangXuat();
        new LoginFrame(authService, thongBao).setVisible(true);
        dispose();
    }

}
