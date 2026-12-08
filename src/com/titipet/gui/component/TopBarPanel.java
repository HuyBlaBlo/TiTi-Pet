package com.titipet.gui.component;

import com.titipet.bus.ThongBaoService.MucThongBao;
import com.titipet.entity.enums.VaiTro;
import com.titipet.gui.HuongDanSuDung;
import com.titipet.gui.PosUI;
import com.titipet.util.RoundedPannel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Thanh trên cùng của cửa sổ chính: đường dẫn màn hình, ô tìm kiếm, nút hướng dẫn,
 * chuông thông báo, nhãn vai trò và menu tài khoản. Mọi phần tử canh giữa theo chiều dọc.
 */
public class TopBarPanel extends JPanel {
    // Màu/chữ lấy từ PosUI (cùng nguồn với TieuDeManHinhPanel); chỉ khai báo thêm những màu chưa có.
    private static final Color NAVY = PosUI.NAVY;
    private static final Color BLUE = PosUI.BLUE;
    private static final Color VIEN = PosUI.BORDER;
    /** Chữ phụ: đậm hơn PosUI.MUTED để đủ tương phản (>= 4.5:1) trên nền trắng. */
    private static final Color CHU_PHU = new Color(88, 108, 136);
    /** Nhãn vai trò: nền cam nhạt, chữ cam đậm (tương phản khoảng 4.6:1, đạt WCAG AA). */
    private static final Color NEN_VAI_TRO = new Color(255, 244, 229);
    private static final Color CHU_VAI_TRO = new Color(180, 83, 9);
    /** Chấm đỏ chuông: chữ trắng trên nền này đạt tương phản khoảng 4.8:1. */
    private static final Color NEN_CHAM_DO = new Color(220, 38, 38);
    private static final String FONT = "Segoe UI";
    private static final int CO_CHINH = 13;
    private static final int CO_PHU = 12;
    private static final int KHOANG_CACH = 12;
    private static final int CO_MUI_TEN = 14;

    private final JLabel currentPage = new JLabel();
    private final JTextField searchField = new JTextField();
    private final JButton nutHuongDan = new JButton("Hướng dẫn sử dụng");
    private final ChuongThongBao chuong = new ChuongThongBao();
    private List<MucThongBao> cacMucThongBao = List.of();
    private Consumer<String> khiChonThongBao = ma -> { };

    public TopBarPanel(String tenNhanVien, String vaiTro, Runnable onLogout) {
        this(tenNhanVien, vaiTro, onLogout, null);
    }

    public TopBarPanel(String tenNhanVien, String vaiTro, Runnable onLogout, Runnable onDoiMatKhau) {
        super(new BorderLayout(24, 0));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, 76));
        // Không đệm dọc: chiều cao cố định 76, từng cụm tự canh giữa bằng GridBagLayout.
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN),
                new EmptyBorder(0, 30, 0, 30)));
        add(taoDuongDan(), BorderLayout.WEST);
        add(taoTimKiem(), BorderLayout.CENTER);
        add(taoTaiKhoan(tenNhanVien, vaiTro, onLogout, onDoiMatKhau), BorderLayout.EAST);

        // cửa sổ hẹp ưu tiên tiêu đề và tài khoản thay vì bóp nhỏ ô tìm kiếm
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                searchField.setVisible(getWidth() >= 1050);
            }
        });
    }

    /**
     * Ánh xạ vai trò sang tên tiếng Việt hiển thị (nhãn vai trò, menu, sidebar).
     *
     * @param vaiTro vai trò của nhân viên, có thể null khi chưa đăng nhập
     * @return "Quản lý", "Thu ngân", "Thợ Spa" hoặc "Chưa đăng nhập"
     */
    public static String tenVaiTro(VaiTro vaiTro) {
        if (vaiTro == null) return "Chưa đăng nhập";
        return switch (vaiTro) {
            case QUAN_LY -> "Quản lý";
            case THU_NGAN -> "Thu ngân";
            case THO_SPA -> "Thợ Spa";
        };
    }

    /**
     * Ẩn/hiện nút "Hướng dẫn sử dụng" theo màn hình đang mở.
     * Nút vẫn nằm trong thanh trên cùng (dùng chung); MainFrame gọi hàm này mỗi lần chuyển màn hình.
     *
     * @param hien true để hiện nút, false để ẩn
     */
    public void setHienHuongDan(boolean hien) {
        nutHuongDan.setVisible(hien);
    }

    /**
     * Cập nhật số thông báo trên chuông. Gọi trên EDT sau khi MainFrame đã đếm xong ở luồng nền.
     * Tổng = tổng số lượng các mục; bằng 0 thì ẩn chấm đỏ (không báo gì thì không gây chú ý).
     *
     * @param cacMuc danh sách từng loại thông báo kèm số lượng và màn hình đích
     */
    public void capNhatThongBao(List<MucThongBao> cacMuc) {
        cacMucThongBao = List.copyOf(cacMuc);
        int tong = cacMucThongBao.stream().mapToInt(MucThongBao::soLuong).sum();
        chuong.setSoThongBao(tong);
        chuong.setToolTipText(tong > 0 ? "Có " + tong + " thông báo" : "Không có thông báo mới");
    }

    /**
     * Đăng ký hàm chuyển màn hình khi bấm một dòng trong danh sách thông báo.
     *
     * @param khiChon nhận mã màn hình đích (cùng mã với menu bên trái)
     */
    public void setKhiChonThongBao(Consumer<String> khiChon) {
        khiChonThongBao = khiChon == null ? ma -> { } : khiChon;
    }

    private static Font chu(boolean dam, int co) {
        return new Font(FONT, dam ? Font.BOLD : Font.PLAIN, co);
    }

    private JPanel taoDuongDan() {
        JPanel breadcrumb = new JPanel(new GridBagLayout());
        breadcrumb.setOpaque(false);
        JLabel prefix = new JLabel("Quản lý cửa hàng  ›  ");
        prefix.setForeground(CHU_PHU);
        prefix.setFont(chu(false, CO_PHU));
        currentPage.setFont(chu(true, CO_CHINH));
        currentPage.setForeground(NAVY);
        breadcrumb.add(prefix);
        breadcrumb.add(currentPage);
        return breadcrumb;
    }

    private JPanel taoTimKiem() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        searchField.setPreferredSize(new Dimension(420, 40));
        searchField.setFont(chu(false, CO_CHINH));
        searchField.setBackground(PosUI.BG);
        searchField.putClientProperty("JTextField.placeholderText", "Tìm khách hàng, thú cưng, hóa đơn...");
        searchField.putClientProperty("FlatLaf.style",
                "arc: 20; borderWidth: 1; borderColor: #E1E9F5; focusWidth: 1; margin: 8,14,8,14");

        searchField.setEditable(false);
        searchField.setFocusable(false);
        center.add(searchField);
        return center;
    }

    private JPanel taoTaiKhoan(String name, String role, Runnable onLogout, Runnable onDoiMatKhau) {
        // GridBagLayout không fill: mỗi phần tử tự nằm giữa theo chiều dọc, cách đều KHOANG_CACH.
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, KHOANG_CACH / 2, 0, KHOANG_CACH / 2);

        JButton help = nutHuongDan;
        help.setFont(chu(true, CO_PHU));
        help.setForeground(BLUE);
        help.setBackground(PosUI.SOFT_BLUE);
        help.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        help.setFocusPainted(false);
        help.putClientProperty("FlatLaf.style",
                "arc: 12; focusWidth: 0; borderWidth: 1; borderColor: #DEE8F7; margin: 8,12,8,12");
        help.setToolTipText("Mở tài liệu hướng dẫn TiTi Pet");
        help.addActionListener(event -> HuongDanSuDung.moTrang(this));
        right.add(help, gbc);

        chuong.setToolTipText("Không có thông báo mới");
        chuong.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chuong.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                moDanhSachThongBao();
            }
        });
        right.add(chuong, gbc);

        right.add(taoNhanVaiTro(role), gbc);

        JButton account = new JButton(name, SidebarPanel.taiIcon("user.png", 30, null));
        account.setForeground(NAVY);
        account.setFont(chu(true, CO_CHINH));
        account.setBorder(new EmptyBorder(0, 0, 0, 0));
        account.setContentAreaFilled(false);
        account.setFocusPainted(false);
        account.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        account.setToolTipText(role);
        // Mũi tên sổ xuống/thu lại là ảnh trong resources/icons/top-bar, đổi theo trạng thái menu.
        ImageIcon iconXuong = SidebarPanel.taiIcon("top-bar", "down-arrow.png", CO_MUI_TEN, null);
        ImageIcon iconLen = SidebarPanel.taiIcon("top-bar", "up-arrow.png", CO_MUI_TEN, null);
        JButton muiTen = new JButton(iconXuong);
        muiTen.setBorder(new EmptyBorder(0, 0, 0, 0));
        muiTen.setContentAreaFilled(false);
        muiTen.setFocusPainted(false);
        muiTen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        muiTen.setToolTipText(role);
        JPanel khuTaiKhoan = new JPanel(new GridBagLayout());
        khuTaiKhoan.setOpaque(false);
        khuTaiKhoan.add(account);
        GridBagConstraints gbcMuiTen = new GridBagConstraints();
        gbcMuiTen.insets = new Insets(0, 6, 0, 0);
        khuTaiKhoan.add(muiTen, gbcMuiTen);
        right.add(khuTaiKhoan, gbc);

        JPopupMenu accountMenu = new JPopupMenu();
        if (onDoiMatKhau != null) {
            JMenuItem doiMatKhau = new JMenuItem("Đổi mật khẩu");
            doiMatKhau.setFont(chu(false, CO_CHINH));
            doiMatKhau.addActionListener(event -> onDoiMatKhau.run());
            accountMenu.add(doiMatKhau);
        }
        JMenuItem logout = new JMenuItem("Đăng xuất");
        logout.setFont(chu(false, CO_CHINH));
        logout.addActionListener(event -> onLogout.run());
        accountMenu.add(logout);
        long[] dongLuc = {0};
        accountMenu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                muiTen.setIcon(iconLen);
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                muiTen.setIcon(iconXuong);
                dongLuc[0] = System.currentTimeMillis();
            }
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) { }
        });
        // Bấm lúc menu đang mở sẽ đóng menu trước rồi mới tới sự kiện click; bỏ qua click đó để
        // menu thu lại thay vì mở ngay lại.
        java.awt.event.ActionListener bamTaiKhoan = event -> {
            if (System.currentTimeMillis() - dongLuc[0] < 250) return;
            accountMenu.show(account, 0, account.getHeight());
        };
        account.addActionListener(bamTaiKhoan);
        muiTen.addActionListener(bamTaiKhoan);
        return right;
    }

    /** Nhãn vai trò bo tròn, nền cam nhạt chữ cam đậm; chữ nằm giữa theo cả hai chiều. */
    private JComponent taoNhanVaiTro(String role) {
        RoundedPannel nhan = new RoundedPannel(NEN_VAI_TRO, 20);
        nhan.setLayout(new GridBagLayout());
        nhan.setBorder(new EmptyBorder(5, 14, 5, 14));
        JLabel chuNhan = new JLabel(role, SwingConstants.CENTER);
        chuNhan.setFont(chu(true, CO_PHU));
        chuNhan.setForeground(CHU_VAI_TRO);
        nhan.add(chuNhan);
        nhan.setToolTipText("Vai trò: " + role);
        return nhan;
    }

    /** Bấm chuông: liệt kê từng loại đang có việc, bấm một dòng để chuyển tới màn hình xử lý. */
    private void moDanhSachThongBao() {
        JPopupMenu menu = new JPopupMenu();
        boolean coMuc = false;
        for (MucThongBao muc : cacMucThongBao) {
            if (muc.soLuong() <= 0) continue;
            coMuc = true;
            JMenuItem dong = new JMenuItem(muc.nhan() + "  (" + muc.soLuong() + ")");
            dong.setFont(chu(false, CO_CHINH));
            dong.addActionListener(event -> khiChonThongBao.accept(muc.maManHinh()));
            menu.add(dong);
        }
        if (!coMuc) {
            JMenuItem trong = new JMenuItem("Không có thông báo mới");
            trong.setFont(chu(false, CO_CHINH));
            trong.setEnabled(false);
            menu.add(trong);
        }
        // Căn mép phải của danh sách với mép phải của chuông để không tràn khỏi cửa sổ.
        menu.show(chuong, chuong.getWidth() - menu.getPreferredSize().width, chuong.getHeight() + 4);
    }

    public void setTieuDe(String title) {
        currentPage.setText(title);
    }

    /** Nút chuông tròn có chấm đỏ ở góc trên phải; số đếm chỉ vẽ khi lớn hơn 0. */
    private static final class ChuongThongBao extends RoundedPannel {
        private int soThongBao;

        ChuongThongBao() {
            super(PosUI.SOFT_BLUE, 24);
            setLayout(new GridBagLayout());
            setPreferredSize(new Dimension(38, 38));
            add(new JLabel(SidebarPanel.taiIcon("bell.png", 18, null)));
        }

        void setSoThongBao(int so) {
            soThongBao = Math.max(0, so);
            repaint();
        }

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            // Chấm đỏ chỉ hiện khi có thông báo, vẽ sau con để nằm đè lên icon.
            if (soThongBao <= 0) return;
            String chuSo = soThongBao > 99 ? "99+" : String.valueOf(soThongBao);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(chu(true, 10));
            FontMetrics fm = g2.getFontMetrics();
            int cao = 16;
            int rong = Math.max(cao, fm.stringWidth(chuSo) + 8);
            int x = getWidth() - rong;
            g2.setColor(NEN_CHAM_DO);
            g2.fillRoundRect(x, 0, rong, cao, cao, cao);
            g2.setColor(Color.WHITE);
            g2.drawString(chuSo, x + (rong - fm.stringWidth(chuSo)) / 2,
                    (cao - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
