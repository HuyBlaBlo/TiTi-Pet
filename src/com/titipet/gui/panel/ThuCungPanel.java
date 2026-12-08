package com.titipet.gui.panel;

import com.titipet.bus.KhachHangService;
import com.titipet.bus.ThuCungService;
import com.titipet.entity.NhanVien;
import com.titipet.entity.ThuCung;
import com.titipet.entity.enums.LoaiThuCungApDung;
import com.titipet.entity.enums.VaiTro;
import com.titipet.gui.dialog.CapNhatThuCungDialog;
import com.titipet.gui.dialog.ThemThuCungDialog;
import com.titipet.gui.component.TieuDeManHinhPanel;
import com.titipet.util.RoundedPannel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ThuCungPanel extends JPanel{
	
	// --- CÁC DỊCH VỤ NGHIỆP VỤ ---
	private final NhanVien nhanVienDangNhap;
    private final ThuCungService thuCungService;
    private final KhachHangService khachHangService;
    
 // --- BIẾN KIỂM TRA QUYỀN HẠN ---
    private boolean coQuyenChinhSua = false;

    // --- CÁC THÀNH PHẦN GIAO DIỆN CHÍNH ---
    private JTextField txtTimKiem;                 // Ô tìm kiếm nhanh
    private String locLoai = "Tất cả";             // Bộ lọc loài: "Tất cả", "Chó", "Mèo"
    private JPanel gridContainer;                  // Panel chứa danh sách các thẻ Card
    private JScrollPane scrollPane;                // Cuộn danh sách thẻ

    // --- BẢNG MÀU GIAO DIỆN FLAT DESIGN ---
    private static final Color COLOR_BG = new Color(248, 250, 252);              // Nền xám nhạt toàn trang (#F8FAFC)
    private static final Color COLOR_PRIMARY = new Color(24, 119, 242);          // Xanh dương chủ đạo
    private static final Color COLOR_PRIMARY_HOVER = new Color(13, 100, 210);
    private static final Color COLOR_CARD_BG = Color.WHITE;                      // Nền trắng cho Card
    private static final Color COLOR_CARD_BORDER = new Color(226, 232, 240);      // Viền thẻ
    private static final Color COLOR_TEXT_MAIN = new Color(30, 41, 59);          // Chữ đậm chính (#1E293B)
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);      // Chữ phụ, ghi chú (#64748B)
    private static final Color COLOR_TAG_CHO = new Color(239, 246, 255);         // Tag màu cho Chó
    private static final Color COLOR_TAG_CHO_TEXT = new Color(29, 78, 216);
    private static final Color COLOR_TAG_MEO = new Color(254, 242, 242);         // Tag màu cho Mèo
    private static final Color COLOR_TAG_MEO_TEXT = new Color(185, 28, 28);

    /**
     * Khởi tạo giao diện Quản lý thú cưng
     */
    public ThuCungPanel(NhanVien nv) {
    	this.nhanVienDangNhap = nv;
        this.thuCungService = new ThuCungService();
        this.khachHangService = new KhachHangService();

        // 1. Kiểm tra quyền hạn của nhân viên
        kiemTraPhanQuyen();

        // 2. Xây dựng giao diện
        initComponents();

        // 3. Tải danh sách thẻ thú cưng
        taiDuLieuTheThucung();
    }
    
    /**
     * Xử lý logic phân quyền người dùng:
     * - QUAN_LY, THU_NGAN: Có quyền Thêm mới và Chỉnh sửa hồ sơ.
     * - THO_SPA: Không được phép thêm mới hay chỉnh sửa (chỉ xem thông tin phục vụ dịch vụ).
     */
    private void kiemTraPhanQuyen() {
        if (nhanVienDangNhap == null || nhanVienDangNhap.getVaiTro() == null) {
            // Mặc định cho phép thao tác nếu chạy test hoặc không có phiên đăng nhập
            coQuyenChinhSua = true;
            return;
        }

        VaiTro vaiTro = nhanVienDangNhap.getVaiTro();
        // Quản lý và Thu ngân có quyền Thêm/Sửa; Thợ Spa chỉ có quyền xem
        coQuyenChinhSua = (vaiTro == VaiTro.QUAN_LY || vaiTro == VaiTro.THU_NGAN);
    }

    /**
     * Khởi tạo bố cục và các thành phần giao diện
     */
    private static final int SO_THE_MOI_HANG = 4;
    private static final int CAO_THANH_CONG_CU = 46;

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // 1. THANH CÔNG CỤ: [Ô tìm kiếm (giãn hết chiều ngang)] [Tất cả|Chó|Mèo] [+ Thêm thú cưng]
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setOpaque(false);

        // Ô tìm kiếm lớn, chữ rõ, live search
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(0, CAO_THANH_CONG_CU));
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtTimKiem.setForeground(COLOR_TEXT_MAIN);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo SĐT chủ nuôi, tên chủ nuôi hoặc tên thú cưng...");
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_CARD_BORDER, 1),
                new EmptyBorder(0, 14, 0, 14)
        ));
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { taiDuLieuTheThucung(); }
            @Override
            public void removeUpdate(DocumentEvent e) { taiDuLieuTheThucung(); }
            @Override
            public void changedUpdate(DocumentEvent e) { taiDuLieuTheThucung(); }
        });

        // Bộ lọc loài dạng nút bấm lớn (thay cho ComboBox nhỏ): Tất cả / Chó / Mèo
        JPanel nhomLocLoai = new JPanel(new GridLayout(1, 3, 6, 0));
        nhomLocLoai.setOpaque(false);
        ButtonGroup nhomNut = new ButtonGroup();
        for (String ten : new String[]{"Tất cả", "Chó", "Mèo"}) {
            JToggleButton nut = new JToggleButton(ten);
            nut.setFont(new Font("Segoe UI", Font.BOLD, 14));
            nut.setFocusPainted(false);
            nut.setOpaque(true);
            nut.setBorder(BorderFactory.createLineBorder(COLOR_CARD_BORDER, 1));
            nut.setPreferredSize(new Dimension(84, CAO_THANH_CONG_CU));
            nut.setCursor(new Cursor(Cursor.HAND_CURSOR));
            nut.addChangeListener(e -> {
                nut.setBackground(nut.isSelected() ? COLOR_PRIMARY : Color.WHITE);
                nut.setForeground(nut.isSelected() ? Color.WHITE : COLOR_TEXT_MAIN);
            });
            nut.addActionListener(e -> {
                locLoai = ten;
                taiDuLieuTheThucung();
            });
            nhomNut.add(nut);
            nhomLocLoai.add(nut);
            if ("Tất cả".equals(ten)) nut.setSelected(true);
            nut.setBackground(nut.isSelected() ? COLOR_PRIMARY : Color.WHITE);
            nut.setForeground(nut.isSelected() ? Color.WHITE : COLOR_TEXT_MAIN);
        }

        // Cụm bên phải: bộ lọc loài + nút thêm (Thợ Spa không có quyền nên ẩn hẳn nút)
        JPanel cumPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        cumPhai.setOpaque(false);
        cumPhai.add(nhomLocLoai);

        if (coQuyenChinhSua) {
            JButton btnThem = new JButton("+ Thêm thú cưng");
            btnThem.setPreferredSize(new Dimension(180, CAO_THANH_CONG_CU));
            btnThem.setBackground(COLOR_PRIMARY);
            btnThem.setForeground(Color.WHITE);
            btnThem.setFont(new Font("Segoe UI", Font.BOLD, 15));
            btnThem.setFocusPainted(false);
            btnThem.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnThem.setBorder(BorderFactory.createEmptyBorder());
            btnThem.addActionListener(e -> moDialogThem());
            cumPhai.add(btnThem);
        }

        topBar.add(txtTimKiem, BorderLayout.CENTER);
        topBar.add(cumPhai, BorderLayout.EAST);

        // Header dùng chung nằm trên cùng, thanh công cụ nằm ngay dưới.
        JPanel dauTrang = new JPanel();
        dauTrang.setOpaque(false);
        dauTrang.setLayout(new BoxLayout(dauTrang, BoxLayout.Y_AXIS));
        TieuDeManHinhPanel tieuDe = new TieuDeManHinhPanel(
                "Tra cứu hồ sơ thú cưng theo số điện thoại chủ nuôi");
        tieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        dauTrang.add(tieuDe);
        dauTrang.add(Box.createVerticalStrut(16));
        dauTrang.add(topBar);
        add(dauTrang, BorderLayout.NORTH);

        // 2. KHU VỰC LƯỚI THẺ (CARD GRID PANEL)
        // Sử dụng GridLayout linh hoạt: tự động chia nhiều cột dựa trên kích thước panel
        gridContainer = new JPanel();
        gridContainer.setLayout(new GridLayout(0, SO_THE_MOI_HANG, 18, 18)); // 4 thẻ/hàng rồi xuống hàng
        gridContainer.setBackground(COLOR_BG);

        // Bọc lưới ở phía trên để các thẻ không bị kéo giãn theo chiều dọc
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(COLOR_BG);
        gridWrapper.setBorder(new EmptyBorder(18, 0, 18, 0));
        gridWrapper.add(gridContainer, BorderLayout.NORTH);

        scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setBackground(COLOR_BG);
        scrollPane.getViewport().setBackground(COLOR_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Cuộn mượt

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Nạp dữ liệu từ tầng BUS và hiển thị lên lưới thẻ Card Grid
     */
    public void taiDuLieuTheThucung() {
        gridContainer.removeAll();

        String tuKhoa = txtTimKiem.getText().trim();

        String loaiLoc = locLoai;

        // Chưa nhập từ khóa: không truy vấn CSDL, chỉ hiển thị gợi ý tìm kiếm
        if (tuKhoa.isEmpty()) {
            hienThongBaoGiua("Nhập tên thú cưng, tên chủ nuôi hoặc số điện thoại để tìm kiếm.");
            return;
        }

        gridContainer.setLayout(new GridLayout(0, SO_THE_MOI_HANG, 18, 18));
        try {
            // Lấy danh sách thú cưng từ CSDL theo từ khóa tìm kiếm
            List<ThuCung> ds = thuCungService.layDanhSachCard(tuKhoa);

            int dem = 0;
            for (ThuCung tc : ds) {
                // Áp dụng bộ lọc loài
                if ("Chó".equals(loaiLoc) && tc.getLoaiThuCung() != LoaiThuCungApDung.CHO) continue;
                if ("Mèo".equals(loaiLoc) && tc.getLoaiThuCung() != LoaiThuCungApDung.MEO) continue;

                // Tạo và gắn Card vào container
                gridContainer.add(taoTheThuCung(tc));
                dem++;
            }

            // Nếu không có dữ liệu khớp, hiển thị thông báo rỗng
            if (dem == 0) {
                hienThongBaoGiua("Không tìm thấy thú cưng nào phù hợp.");
                return;
            }

        } catch (Exception ex) {
            System.err.println("[LỖI TẢI THẺ THÚ CƯNG]: " + ex.getMessage());
        }

        // Cập nhật lại giao diện
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    /**
     * Hiển thị một dòng thông báo căn giữa thay cho lưới thẻ (gợi ý / không có kết quả)
     */
    private void hienThongBaoGiua(String noiDung) {
        gridContainer.removeAll();
        gridContainer.setLayout(new BorderLayout());
        JLabel lbl = new JLabel(noiDung, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        lbl.setForeground(COLOR_TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(60, 0, 60, 0));
        gridContainer.add(lbl, BorderLayout.CENTER);
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    /**
     * Tạo một Card độc lập đại diện cho 1 thú cưng
     * 
     * @param tc Đối tượng ThuCung
     * @return JPanel định dạng RoundedPannel dạng thẻ đẹp mắt
     */
    private JPanel taoTheThuCung(ThuCung tc) {
        RoundedPannel card = new RoundedPannel(COLOR_CARD_BG, 14);
        card.setPreferredSize(new Dimension(280, 250));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // --- 1. ĐẦU CARD: TÊN + MÃ (trái), TAG LOÀI (phải) ---
        JPanel topCard = new JPanel(new BorderLayout(8, 0));
        topCard.setOpaque(false);

        JPanel khoiTen = new JPanel();
        khoiTen.setLayout(new BoxLayout(khoiTen, BoxLayout.Y_AXIS));
        khoiTen.setOpaque(false);

        JLabel lblTen = new JLabel(tc.getTenThuCung());
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTen.setForeground(COLOR_TEXT_MAIN);

        JLabel lblMa = new JLabel(tc.getMaThuCung());
        lblMa.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMa.setForeground(COLOR_TEXT_MUTED);

        khoiTen.add(lblTen);
        khoiTen.add(lblMa);

        boolean laCho = (tc.getLoaiThuCung() == LoaiThuCungApDung.CHO);
        JLabel lblTagLoai = new JLabel(laCho ? "Chó" : "Mèo");
        lblTagLoai.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTagLoai.setOpaque(true);
        lblTagLoai.setBackground(laCho ? COLOR_TAG_CHO : COLOR_TAG_MEO);
        lblTagLoai.setForeground(laCho ? COLOR_TAG_CHO_TEXT : COLOR_TAG_MEO_TEXT);
        lblTagLoai.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel tagWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tagWrap.setOpaque(false);
        tagWrap.add(lblTagLoai);

        topCard.add(khoiTen, BorderLayout.CENTER);
        topCard.add(tagWrap, BorderLayout.EAST);
        card.add(topCard, BorderLayout.NORTH);

        // --- 2. THÂN CARD: CÂN NẶNG, CHỦ NUÔI, SĐT, GHI CHÚ ---
        JPanel bodyCard = new JPanel(new GridLayout(4, 1, 0, 4));
        bodyCard.setOpaque(false);

        String canNangStr = tc.getCanNang() > 0 ? (tc.getCanNang() + " kg") : "--";
        String tenChu = (tc.getChuNuoi() != null && tc.getChuNuoi().getHoTen() != null)
                        ? tc.getChuNuoi().getHoTen() : "Chưa có";
        String sdt = (tc.getChuNuoi() != null && tc.getChuNuoi().getSoDienThoai() != null)
                     ? tc.getChuNuoi().getSoDienThoai() : "--";
        String ghiChu = (tc.getGhiChu() != null && !tc.getGhiChu().isBlank()) ? tc.getGhiChu() : "Không có";
        if (ghiChu.length() > 20) ghiChu = ghiChu.substring(0, 17) + "...";

        bodyCard.add(taoDongThongTin("Cân nặng", canNangStr));
        bodyCard.add(taoDongThongTin("Chủ nuôi", tenChu));
        bodyCard.add(taoDongThongTin("SĐT", sdt));
        bodyCard.add(taoDongThongTin("Ghi chú", ghiChu));
        card.add(bodyCard, BorderLayout.CENTER);

        // --- 3. ĐÁY CARD: NÚT SỬA HỒ SƠ TO, TRẢI HẾT CHIỀU NGANG (PHÂN QUYỀN) ---
        if (coQuyenChinhSua) {
            JButton btnSua = new JButton("Chỉnh sửa hồ sơ");
            btnSua.setPreferredSize(new Dimension(0, 40));
            btnSua.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnSua.setForeground(COLOR_PRIMARY);
            btnSua.setBackground(new Color(239, 246, 255));
            btnSua.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY, 1));
            btnSua.setFocusPainted(false);
            btnSua.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnSua.addActionListener(e -> moDialogCapNhat(tc));
            card.add(btnSua, BorderLayout.SOUTH);

            // Click đúp vào Card để mở nhanh hộp thoại sửa
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        moDialogCapNhat(tc);
                    }
                }
            });
        }

        return card;
    }

    /**
     * Hàm trợ giúp: Tạo một dòng thông tin dạng "Nhãn: Giá trị"
     */
    private JPanel taoDongThongTin(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        JLabel lblTieuDe = new JLabel(label);
        lblTieuDe.setPreferredSize(new Dimension(70, 20)); // Nhãn cùng độ rộng để giá trị thẳng hàng
        lblTieuDe.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTieuDe.setForeground(COLOR_TEXT_MUTED);

        JLabel lblGiaTri = new JLabel(value);
        lblGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblGiaTri.setForeground(COLOR_TEXT_MAIN);

        row.add(lblTieuDe, BorderLayout.WEST);
        row.add(lblGiaTri, BorderLayout.CENTER);
        return row;
    }

    /**
     * Mở Dialog thêm thú cưng mới (Có kiểm tra bảo vệ quyền)
     */
    private void moDialogThem() {
        if (!coQuyenChinhSua) {
            JOptionPane.showMessageDialog(this, 
                "Thợ Spa không có quyền tạo mới hồ sơ thú cưng!", 
                "Từ chối truy cập", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        ThemThuCungDialog dlg = new ThemThuCungDialog(parentFrame, thuCungService, khachHangService);
        dlg.setVisible(true);
        taiDuLieuTheThucung();
    }

    /**
     * Mở Dialog cập nhật thú cưng
     */
    private void moDialogCapNhat(ThuCung tc) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CapNhatThuCungDialog dlg = new CapNhatThuCungDialog(parentFrame, thuCungService, khachHangService, tc);
        dlg.setVisible(true);
        taiDuLieuTheThucung(); // Tải lại danh sách sau khi đóng dialog
    }
}
