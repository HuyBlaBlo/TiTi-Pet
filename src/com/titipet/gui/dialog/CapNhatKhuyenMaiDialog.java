package com.titipet.gui.dialog;

import com.titipet.bus.KhuyenMaiService;
import com.titipet.entity.KhuyenMai;
import com.titipet.entity.enums.PhamVi;
import com.titipet.gui.component.DatePickerField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class CapNhatKhuyenMaiDialog extends JDialog {

    private final KhuyenMaiService khuyenMaiService;
    private final KhuyenMai khuyenMaiHienTai;
    private boolean daCapNhatThanhCong = false;

    // CÁC THÀNH PHẦN FORM
    private JTextField txtTenChuongTrinh;
    private JComboBox<String> cboDanhMucApDung;
    private JComboBox<String> cboKieuGiam;
    private JTextField txtGiaTriGiam;
    private JComboBox<String> cboTrangThai;
    private DatePickerField dpNgayBatDau;
    private DatePickerField dpNgayKetThuc;

    private JButton btnLuuChuongTrinh;
    private LocalDate ngayBatDauCu;
    private LocalDate ngayKetThucCu;

    // BẢNG MÀU THIẾT KẾ FLAT
    private static final Color COLOR_PRIMARY_BLUE = new Color(24, 119, 242);
    private static final Color COLOR_TEXT_DARK = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(203, 213, 225);
    private static final Color COLOR_BG = Color.WHITE;

    private static final DateTimeFormatter DF_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CapNhatKhuyenMaiDialog(Frame parent, KhuyenMaiService khuyenMaiService, KhuyenMai khuyenMai) {
        super(parent, "Chỉnh sửa chương trình", true);
        this.khuyenMaiService = (khuyenMaiService != null) ? khuyenMaiService : new KhuyenMaiService();
        this.khuyenMaiHienTai = khuyenMai;

        initComponents();
        dienDuLieuHienTai();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(560, 490);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        // 1. HEADER
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(COLOR_BG);
        pnlHeader.setBorder(new EmptyBorder(18, 24, 10, 24));

        JLabel lblTitle = new JLabel("Chỉnh sửa chương trình");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(COLOR_TEXT_DARK);

        JButton btnClose = new JButton("X");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnClose.setForeground(COLOR_TEXT_MUTED);
        btnClose.setContentAreaFilled(false);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> dispose());

        pnlHeader.add(lblTitle, BorderLayout.WEST);
        pnlHeader.add(btnClose, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. FORM BODY
        JPanel pnlBody = new JPanel();
        pnlBody.setLayout(new BoxLayout(pnlBody, BoxLayout.Y_AXIS));
        pnlBody.setBackground(COLOR_BG);
        pnlBody.setBorder(new EmptyBorder(10, 24, 16, 24));

        // Hàng 1: Tên chương trình *
        txtTenChuongTrinh = createTextField("");
        pnlBody.add(createFieldGroup("Tên chương trình *", txtTenChuongTrinh));
        pnlBody.add(Box.createVerticalStrut(12));

        // Hàng 2: Danh mục áp dụng | Kiểu giảm
        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);

        cboDanhMucApDung = new JComboBox<>(new String[]{"Tất cả", "Phụ kiện", "Thức ăn", "Dịch vụ"});
        cboDanhMucApDung.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboDanhMucApDung.setBackground(Color.WHITE);
        cboDanhMucApDung.setPreferredSize(new Dimension(0, 38));

        cboKieuGiam = new JComboBox<>(new String[]{"Phần trăm (%)", "Số tiền cố định (đ)"});
        cboKieuGiam.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboKieuGiam.setBackground(Color.WHITE);
        cboKieuGiam.setPreferredSize(new Dimension(0, 38));

        row2.add(createFieldGroup("Danh mục áp dụng", cboDanhMucApDung));
        row2.add(createFieldGroup("Kiểu giảm", cboKieuGiam));
        pnlBody.add(row2);
        pnlBody.add(Box.createVerticalStrut(12));

        // Hàng 3: Giá trị giảm * | Trạng thái
        JPanel row3 = new JPanel(new GridLayout(1, 2, 16, 0));
        row3.setOpaque(false);

        txtGiaTriGiam = createTextField("10");

        cboTrangThai = new JComboBox<>(new String[]{"Đang bật", "Tắt"});
        cboTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboTrangThai.setBackground(Color.WHITE);
        cboTrangThai.setPreferredSize(new Dimension(0, 38));

        row3.add(createFieldGroup("Giá trị giảm *", txtGiaTriGiam));
        row3.add(createFieldGroup("Trạng thái", cboTrangThai));
        pnlBody.add(row3);
        pnlBody.add(Box.createVerticalStrut(12));

        // Hàng 4: Ngày bắt đầu * | Ngày kết thúc *
        JPanel row4 = new JPanel(new GridLayout(1, 2, 16, 0));
        row4.setOpaque(false);

        dpNgayBatDau = new DatePickerField(null);
        dpNgayKetThuc = new DatePickerField(null);
        dpNgayBatDau.setOnDateSelected(d -> {
            dpNgayKetThuc.setMinDate(d.isBefore(LocalDate.now()) ? LocalDate.now() : d);
            if (dpNgayKetThuc.getDate() != null && dpNgayKetThuc.getDate().isBefore(d)) {
                dpNgayKetThuc.setDate(d);
                JOptionPane.showMessageDialog(this,
                        "Ngày kết thúc đã được điều chỉnh về " + d.format(DF_DATE)
                                + " vì không được trước ngày bắt đầu.",
                        "Điều chỉnh ngày", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        row4.add(createFieldGroup("Ngày bắt đầu *", dpNgayBatDau));
        row4.add(createFieldGroup("Ngày kết thúc *", dpNgayKetThuc));
        pnlBody.add(row4);

        add(pnlBody, BorderLayout.CENTER);

        // 3. FOOTER ACTION
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(COLOR_BG);
        pnlFooter.setBorder(new EmptyBorder(4, 24, 22, 24));

        btnLuuChuongTrinh = new JButton("Lưu chương trình") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PRIMARY_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLuuChuongTrinh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLuuChuongTrinh.setForeground(Color.WHITE);
        btnLuuChuongTrinh.setPreferredSize(new Dimension(0, 42));
        btnLuuChuongTrinh.setContentAreaFilled(false);
        btnLuuChuongTrinh.setBorderPainted(false);
        btnLuuChuongTrinh.setFocusPainted(false);
        btnLuuChuongTrinh.setOpaque(false);
        btnLuuChuongTrinh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuuChuongTrinh.addActionListener(e -> xuLyCapNhatKhuyenMai());

        pnlFooter.add(btnLuuChuongTrinh, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel createFieldGroup(String labelText, JComponent inputComponent) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(COLOR_TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        inputComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(inputComponent);
        return panel;
    }

    private JTextField createTextField(String text) {
        JTextField tf = new JTextField(text);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(COLOR_TEXT_DARK);
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setHorizontalAlignment(SwingConstants.LEFT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(0, 10, 0, 10)
        ));
        return tf;
    }

    private void dienDuLieuHienTai() {
        if (khuyenMaiHienTai == null) return;

        txtTenChuongTrinh.setText(khuyenMaiHienTai.getTenChuongTrinh());

        if (khuyenMaiHienTai.getPhamVi() != null) {
            switch (khuyenMaiHienTai.getPhamVi()) {
                case PHU_KIEN -> cboDanhMucApDung.setSelectedIndex(1);
                case THUC_AN -> cboDanhMucApDung.setSelectedIndex(2);
                case DICH_VU -> cboDanhMucApDung.setSelectedIndex(3);
                default -> cboDanhMucApDung.setSelectedIndex(0);
            }
        }

        if (khuyenMaiHienTai.getGiamTram() != null) {
            txtGiaTriGiam.setText(khuyenMaiHienTai.getGiamTram().stripTrailingZeros().toPlainString());
        }

        cboTrangThai.setSelectedIndex(khuyenMaiHienTai.isTrangThai() ? 0 : 1);

        LocalDate homNay = LocalDate.now();
        ngayBatDauCu = khuyenMaiHienTai.getNgayBatDau() != null
                ? khuyenMaiHienTai.getNgayBatDau().toLocalDate() : null;
        ngayKetThucCu = khuyenMaiHienTai.getNgayKetThuc() != null
                ? khuyenMaiHienTai.getNgayKetThuc().toLocalDate() : null;
        dpNgayBatDau.setDate(ngayBatDauCu);
        dpNgayKetThuc.setDate(ngayKetThucCu);

        // Quy tắc: chương trình đã bắt đầu (đang chạy/hết hạn) thì khóa ngày bắt đầu,
        // không cho dời về quá khứ; chưa bắt đầu thì chỉ được chọn từ hôm nay.
        boolean daBatDau = ngayBatDauCu != null && ngayBatDauCu.isBefore(homNay);
        if (daBatDau) {
            dpNgayBatDau.setEnabled(false);
            dpNgayBatDau.setToolTipText("Chương trình đã bắt đầu, không thể đổi ngày bắt đầu");
        } else {
            dpNgayBatDau.setMinDate(homNay);
        }
        // Ngày kết thúc mới: từ hôm nay trở đi và không trước ngày bắt đầu
        LocalDate batDauHienThi = ngayBatDauCu;
        dpNgayKetThuc.setMinDate(batDauHienThi != null && batDauHienThi.isAfter(homNay) ? batDauHienThi : homNay);
    }

    private void xuLyCapNhatKhuyenMai() {
        String ten = txtTenChuongTrinh.getText().trim();
        String strGiaTri = txtGiaTriGiam.getText().trim();

        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên chương trình!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            txtTenChuongTrinh.requestFocus();
            return;
        }

        BigDecimal giaTri;
        try {
            giaTri = new BigDecimal(strGiaTri.replace(",", "").replace(".", ""));
            if (giaTri.compareTo(BigDecimal.ZERO) <= 0) throw new Exception();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Giá trị giảm không hợp lệ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            txtGiaTriGiam.requestFocus();
            return;
        }

        LocalDate dBD = dpNgayBatDau.getDate();
        LocalDate dKT = dpNgayKetThuc.getDate();
        if (dBD == null || dKT == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate homNay = LocalDate.now();
        // Chỉ kiểm tra "không quá khứ" cho ngày người dùng đã thay đổi (tránh báo lỗi oan)
        if (!dBD.equals(ngayBatDauCu) && dBD.isBefore(homNay)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu mới không được trước ngày hôm nay!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!dKT.equals(ngayKetThucCu) && dKT.isBefore(homNay)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc mới không được trước ngày hôm nay!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dKT.isBefore(dBD)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc không được trước ngày bắt đầu!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime ngayBD = dBD.atStartOfDay();
        LocalDateTime ngayKT = dKT.atTime(LocalTime.MAX);

        PhamVi phamVi;
        int idxDanhMuc = cboDanhMucApDung.getSelectedIndex();
        switch (idxDanhMuc) {
            case 1 -> phamVi = PhamVi.PHU_KIEN;
            case 2 -> phamVi = PhamVi.THUC_AN;
            case 3 -> phamVi = PhamVi.DICH_VU;
            default -> phamVi = PhamVi.TOAN_DON;
        }

        khuyenMaiHienTai.setTenChuongTrinh(ten);
        khuyenMaiHienTai.setPhamVi(phamVi);
        khuyenMaiHienTai.setGiamTram(giaTri);
        khuyenMaiHienTai.setNgayBatDau(ngayBD);
        khuyenMaiHienTai.setNgayKetThuc(ngayKT);
        khuyenMaiHienTai.setTrangThai(cboTrangThai.getSelectedIndex() == 0);

        try {
            boolean thanhCong = khuyenMaiService.capNhatKhuyenMai(khuyenMaiHienTai);
            if (thanhCong) {
                daCapNhatThanhCong = true;
                JOptionPane.showMessageDialog(this, "Cập nhật chương trình khuyến mãi thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isDaCapNhatThanhCong() {
        return daCapNhatThanhCong;
    }

}