package com.titipet.gui.dialog;

import com.titipet.bus.KhachHangService;
import com.titipet.entity.KhachHang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Tìm và chọn khách hàng theo mã, số điện thoại hoặc họ tên. Dùng chung cho màn hình Đặt lịch hẹn và
 * Tiếp nhận thú cưng (khách đến trực tiếp). Nhiều khách trùng tên được liệt kê để nhân viên tự chọn;
 * không tìm thấy thì cho thêm khách mới ngay trong dialog. Đóng/hủy dialog thì {@link #getKhachHangDaChon()} là null.
 */
public class TimKhachHangDialog extends JDialog {

    private static final Color COLOR_PRIMARY_BLUE = new Color(24, 119, 242);
    private static final Color COLOR_TEXT_DARK = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(226, 232, 240);

    private final KhachHangService khachHangService;
    private final JTextField txtTuKhoa = new JTextField();
    private final DefaultListModel<KhachHang> model = new DefaultListModel<>();
    private final JList<KhachHang> danhSach = new JList<>(model);
    private final JLabel lblTrangThai = new JLabel(" ");
    private final JButton btnChon = new JButton("Chọn khách hàng");
    private KhachHang khachHangDaChon;

    public TimKhachHangDialog(Window parent, KhachHangService service, String tuKhoaBanDau) {
        super(parent, "Tìm khách hàng", Dialog.ModalityType.APPLICATION_MODAL);
        this.khachHangService = service;
        initComponents();
        if (tuKhoaBanDau != null && !tuKhoaBanDau.isBlank()) {
            txtTuKhoa.setText(tuKhoaBanDau.strip());
            timKiem();
        }
        setLocationRelativeTo(parent);
    }

    /** Khách hàng được chọn (hoặc vừa tạo mới); null nếu người dùng hủy. */
    public KhachHang getKhachHangDaChon() {
        return khachHangDaChon;
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(18, 20, 16, 20));
        root.setBackground(Color.WHITE);

        JLabel title = new JLabel("Tìm khách hàng theo mã, SĐT hoặc họ tên");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(COLOR_TEXT_DARK);

        txtTuKhoa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTuKhoa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER), new EmptyBorder(7, 10, 7, 10)));
        JButton btnTim = new JButton("Tìm");
        btnTim.setFocusPainted(false);
        txtTuKhoa.addActionListener(e -> timKiem());
        btnTim.addActionListener(e -> timKiem());
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        searchRow.add(txtTuKhoa, BorderLayout.CENTER);
        searchRow.add(btnTim, BorderLayout.EAST);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(8));
        top.add(searchRow);
        top.add(Box.createVerticalStrut(6));
        lblTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTrangThai.setForeground(COLOR_TEXT_MUTED);
        top.add(lblTrangThai);

        danhSach.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSach.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        danhSach.setFixedCellHeight(34);
        danhSach.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof KhachHang kh) {
                    String sdt = kh.getSoDienThoai() == null || kh.getSoDienThoai().isBlank()
                            ? "Chưa có SĐT" : kh.getSoDienThoai();
                    setText("  " + kh.getHoTen() + "   •   " + sdt + "   •   Mã: " + kh.getMaKH());
                }
                return this;
            }
        });
        danhSach.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) chon();
            }
        });
        danhSach.addListSelectionListener(e -> btnChon.setEnabled(danhSach.getSelectedValue() != null));
        JScrollPane scroll = new JScrollPane(danhSach);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        scroll.setPreferredSize(new Dimension(520, 190));

        JButton btnThem = new JButton("+ Thêm khách hàng");
        btnThem.setForeground(COLOR_PRIMARY_BLUE);
        btnThem.setFocusPainted(false);
        btnThem.addActionListener(e -> themKhachHang());
        JButton btnHuy = new JButton("Hủy");
        btnHuy.setFocusPainted(false);
        btnHuy.addActionListener(e -> dispose());
        btnChon.setBackground(COLOR_PRIMARY_BLUE);
        btnChon.setForeground(Color.WHITE);
        btnChon.setFocusPainted(false);
        btnChon.setEnabled(false);
        btnChon.addActionListener(e -> chon());

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(btnThem, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(btnHuy);
        right.add(btnChon);
        buttons.add(right, BorderLayout.EAST);

        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(null);
        pack();
        setResizable(false);
    }

    private void timKiem() {
        String tuKhoa = txtTuKhoa.getText().trim();
        model.clear();
        if (tuKhoa.isEmpty()) {
            lblTrangThai.setText("Nhập mã khách hàng, số điện thoại hoặc họ tên để tìm.");
            return;
        }
        try {
            List<KhachHang> ds = khachHangService.timKiemKhachHang(tuKhoa);
            ds.forEach(model::addElement);
            if (ds.isEmpty()) {
                lblTrangThai.setText("Không tìm thấy khách hàng. Bấm \"+ Thêm khách hàng\" để tạo hồ sơ mới.");
            } else if (ds.size() == 1) {
                lblTrangThai.setText("Tìm thấy 1 khách hàng. Kiểm tra đúng người rồi bấm Chọn.");
                danhSach.setSelectedIndex(0);
            } else {
                lblTrangThai.setText("Tìm thấy " + ds.size() + " khách hàng. Vui lòng chọn đúng người.");
            }
        } catch (Exception ex) {
            lblTrangThai.setText(" ");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi tìm khách hàng", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chon() {
        KhachHang kh = danhSach.getSelectedValue();
        if (kh == null) return;
        khachHangDaChon = kh;
        dispose();
    }

    private void themKhachHang() {
        ThemKhachHangDialog dlg = new ThemKhachHangDialog(this, khachHangService, txtTuKhoa.getText());
        dlg.setVisible(true);
        KhachHang moi = dlg.getKhachHangMoi();
        if (moi != null) { // chỉ kết thúc khi đã tạo thành công; hủy thì quay lại màn tìm kiếm
            khachHangDaChon = moi;
            dispose();
        }
    }
}
