
package com.titipet.gui.panel;

import com.titipet.gui.component.TieuDeManHinhPanel;
import com.titipet.dao.LichThoSpaDAO;
import com.titipet.connectDB.ConnectDB;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class LichThoSpaPanel extends JPanel {

    private final LichThoSpaDAO dao = new LichThoSpaDAO();
    private final String maThoDangNhap;

    private final Color BLUE = new Color(36, 101, 190);
    private final Color DARK_BLUE = new Color(29, 61, 112);
    private final Color BG = new Color(244, 248, 255);
    private final Color LIGHT_BLUE = new Color(235, 243, 255);
    private final Color BORDER = new Color(225, 233, 245);
    private final Color TEXT = new Color(80, 105, 145);

    private JLabel lblChoLam;
    private JLabel lblDangLam;
    private JLabel lblHoanThanh;
    private JLabel lblBanGiao;

    private JPanel pnlChoLam;
    private JPanel pnlDangLam;
    private JPanel pnlHoanThanh;
    private JPanel pnlBanGiao;

    public LichThoSpaPanel() { this(null); }

    public LichThoSpaPanel(String maThoDangNhap) {
        this.maThoDangNhap = maThoDangNhap;
        setLayout(new BorderLayout());
        setBackground(BG);

        // BorderLayout giữ tiêu đề sát đầu trang và ưu tiên chiều cao cho bảng điều phối.
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(12, 25, 15, 25));

        JPanel above = new JPanel();
        above.setLayout(new BoxLayout(above, BoxLayout.Y_AXIS));
        above.setBackground(BG);
        JPanel header = taoHeader();
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setPreferredSize(new Dimension(100, 83));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 83));
        above.add(header);
        above.add(Box.createVerticalStrut(10));
        JPanel notice = taoThongBao();
        notice.setAlignmentX(Component.LEFT_ALIGNMENT);
        notice.setPreferredSize(new Dimension(100, 50));
        notice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        above.add(notice);
        content.add(above, BorderLayout.NORTH);

        JPanel board = taoKhuVucTrangThai();
        board.setMinimumSize(new Dimension(700, 260));
        content.add(board, BorderLayout.CENTER);

        JPanel below = new JPanel();
        below.setLayout(new BoxLayout(below, BoxLayout.Y_AXIS));
        below.setBackground(BG);
        JPanel rules = taoQuyTac();
        rules.setAlignmentX(Component.LEFT_ALIGNMENT);
        rules.setPreferredSize(new Dimension(100, 160));
        rules.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        below.add(rules);
        below.add(Box.createVerticalStrut(8));
        below.add(taoFooter());
        content.add(below, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        taiDuLieu();
    }

    // ================= HEADER =================

        private JPanel taoHeader() {
        TieuDeManHinhPanel p = new TieuDeManHinhPanel("Theo dõi ca dịch vụ theo trạng thái công việc");
        p.setBorder(new EmptyBorder(3, 0, 5, 0));
        return p;
    }

    // ================= NOTICE =================

    private JPanel taoThongBao() {
        JPanel p = new RoundedPanel(12, LIGHT_BLUE);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 15, 12, 15));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel lbl = new JLabel(
            "Thợ Spa chỉ xem và cập nhật các ca được phân công. "
            + "Chuyển trạng thái: Đã tiếp nhận → Đang thực hiện "
            + "→ Hoàn thành → Đã bàn giao."
        );

        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(BLUE);

        p.add(lbl, BorderLayout.CENTER);

        return p;
    }

    // ================= STATUS BOARD =================

    private JPanel taoKhuVucTrangThai() {
        JPanel board = new JPanel(new GridLayout(1, 4, 12, 0));
        board.setBackground(BG);
        board.setPreferredSize(new Dimension(1000, 330));

        pnlChoLam = new JPanel();
        pnlDangLam = new JPanel();
        pnlHoanThanh = new JPanel();
        pnlBanGiao = new JPanel();

        lblChoLam = new JLabel("0");
        lblDangLam = new JLabel("0");
        lblHoanThanh = new JLabel("0");
        lblBanGiao = new JLabel("0");

        board.add(taoCotTrangThai("Chờ thực hiện", lblChoLam,
                pnlChoLam, new Color(230, 239, 255)));

        board.add(taoCotTrangThai("Đang thực hiện", lblDangLam,
                pnlDangLam, new Color(255, 242, 220)));

        board.add(taoCotTrangThai("Đã hoàn thành", lblHoanThanh,
                pnlHoanThanh, new Color(225, 248, 238)));

        board.add(taoCotTrangThai("Đã bàn giao", lblBanGiao,
                pnlBanGiao, new Color(235, 243, 255)));

        return board;
    }

    private JPanel taoCotTrangThai(
            String title,
            JLabel count,
            JPanel danhSach,
            Color badgeColor) {

        JPanel column = new RoundedPanel(14, Color.WHITE);
        column.setLayout(new BorderLayout(0, 10));
        column.setBorder(new EmptyBorder(13, 12, 12, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(DARK_BLUE);

        count.setOpaque(true);
        count.setBackground(badgeColor);
        count.setForeground(BLUE);
        count.setFont(new Font("Segoe UI", Font.BOLD, 13));
        count.setHorizontalAlignment(SwingConstants.CENTER);
        count.setPreferredSize(new Dimension(25, 22));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);

        danhSach.setLayout(new BoxLayout(danhSach, BoxLayout.Y_AXIS));
        danhSach.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(danhSach);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(Color.WHITE);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        column.add(header, BorderLayout.NORTH);
        column.add(scroll, BorderLayout.CENTER);
        
        column.setCursor(new Cursor(Cursor.HAND_CURSOR));

        column.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                hienThiDanhSachCa(title, danhSach);
            }
        });

        return column;
    }
    
    private void hienThiDanhSachCa(String title, JPanel danhSach) {

        JDialog dialog = new JDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            title,
            true
        );

        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(DARK_BLUE);

        JPanel ds = new JPanel();
        ds.setLayout(new BoxLayout(ds, BoxLayout.Y_AXIS));
        ds.setBackground(Color.WHITE);

        boolean coCa = false;

        for (Component c : danhSach.getComponents()) {
            if (c instanceof JPanel) {
                ds.add(c);
                coCa = true;
            }
        }

        if (!coCa) {
            JLabel empty = new JLabel("Chưa có ca");
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            empty.setForeground(TEXT);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            ds.add(empty);
        }

        JScrollPane scroll = new JScrollPane(ds);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        RoundedButton btnDong = new RoundedButton("Đóng", BLUE);
        btnDong.setPreferredSize(new Dimension(100, 36));

        btnDong.addActionListener(e -> dialog.dispose());
        btnDong.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDong.setForeground(Color.WHITE);
        btnDong.setBackground(BLUE);
        btnDong.setFocusPainted(false);
        btnDong.setBorderPainted(false);
        btnDong.setContentAreaFilled(false);
        btnDong.setOpaque(false);
        btnDong.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDong.setPreferredSize(new Dimension(100, 36));

        btnDong.addActionListener(e -> dialog.dispose());
        btnDong.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        bottom.add(btnDong);

        content.add(lblTitle, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
        // Các card đã tạm chuyển vào dialog: dựng lại sau khi dialog đóng.
        taiDuLieu();
    }
    
    private static class RoundedButton extends JButton {

        private Color bgColor;

        public RoundedButton(String text, Color color) {
            super(text);
            this.bgColor = color;

            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ================= RULES =================

    private JPanel taoQuyTac() {
        JPanel p = new RoundedPanel(16, Color.WHITE);
        p.setLayout(new BorderLayout(0, 15));
        p.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("Quy tắc bàn giao thú cưng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(DARK_BLUE);

        JPanel rules = new JPanel(new GridLayout(1, 3, 12, 0));
        rules.setBackground(Color.WHITE);

        rules.add(taoRule(
            "Khách nhận trả: tiếp tục chăm sóc, "
            + "không thu phụ lưu chuồng."
        ));

        rules.add(taoRule(
            "Nếu có đồ dùng đi trong lúc chờ, "
            + "ghi lại và tình trạng chi phí thực tế."
        ));

        rules.add(taoRule(
            "Mọi dịch vụ đều đã thanh toán trước "
            + "khi Spa bắt đầu thực hiện."
        ));

        p.add(title, BorderLayout.NORTH);
        p.add(rules, BorderLayout.CENTER);

        return p;
    }

    private JPanel taoRule(String text) {
        JPanel p = new RoundedPanel(10, LIGHT_BLUE);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel lbl = new JLabel("<html>" + text + "</html>");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT);

        p.add(lbl, BorderLayout.CENTER);

        return p;
    }

    // ================= FOOTER =================

    private JLabel taoFooter() {
        JLabel footer = new JLabel(
            "TiTi Pet"
        );

        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(155, 173, 202));
        // Cùng alignmentX với khối quy tắc để BoxLayout không đẩy khối quy tắc lệch vào trong.
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setHorizontalAlignment(SwingConstants.CENTER);

        return footer;
    }

    // ================= LOAD DATA =================

    public void taiDuLieu() {
        try {
            int[] so = dao.layThongKe(maThoDangNhap);
            lblChoLam.setText(String.valueOf(so[0]));
            lblDangLam.setText(String.valueOf(so[1]));
            lblHoanThanh.setText(String.valueOf(so[2]));
            lblBanGiao.setText(String.valueOf(so[3]));
            taiDanhSachCa();
        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được lịch Spa: " + e.getMessage(),
                    "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taiDanhSachCa() throws java.sql.SQLException {
        List<Object[]> ds = dao.layDanhSachSpa(maThoDangNhap);
        pnlChoLam.removeAll();
        pnlDangLam.removeAll();
        pnlHoanThanh.removeAll();
        pnlBanGiao.removeAll();
        for (Object[] row : ds) {
            String trangThai = String.valueOf(row[9]);
            String banGiao = String.valueOf(row[10]);
            JPanel card = taoCardCa(row);
            if ("CHO_LAM".equals(trangThai)) pnlChoLam.add(card);
            else if ("DANG_LAM".equals(trangThai)) pnlDangLam.add(card);
            else if ("HOAN_THANH".equals(trangThai) && "CHUA_BAN_GIAO".equals(banGiao))
                pnlHoanThanh.add(card);
            else if ("DA_BAN_GIAO".equals(banGiao)) pnlBanGiao.add(card);
        }
        hienThiRong(pnlChoLam);
        hienThiRong(pnlDangLam);
        hienThiRong(pnlHoanThanh);
        hienThiRong(pnlBanGiao);
        revalidate();
        repaint();
    }

    private JPanel taoCardCa(Object[] row) {
        JPanel p = new RoundedPanel(10, BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ma = new JLabel("Lịch " + row[0]);
        ma.setFont(new Font("Segoe UI", Font.BOLD, 14));
        ma.setForeground(BLUE);

        JLabel pet = new JLabel(String.valueOf(row[1]));
        pet.setFont(new Font("Segoe UI", Font.BOLD, 15));
        pet.setForeground(DARK_BLUE);

        JLabel owner = new JLabel(String.valueOf(row[3]));
        owner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        owner.setForeground(TEXT);

        JLabel service = new JLabel(String.valueOf(row[5]));
        service.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        service.setForeground(TEXT);

        JLabel groomer = new JLabel(
            "Thợ: " + (row[6] == null ? "Chưa phân công" : row[6])
        );
        groomer.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        groomer.setForeground(TEXT);

        p.add(ma);
        p.add(Box.createVerticalStrut(5));
        p.add(pet);
        p.add(Box.createVerticalStrut(4));
        p.add(owner);
        p.add(Box.createVerticalStrut(4));
        p.add(service);
        p.add(Box.createVerticalStrut(4));
        p.add(groomer);
        String trangThai = String.valueOf(row[9]);
        String banGiao = String.valueOf(row[10]);
        String tiepTheo = "CHO_LAM".equals(trangThai) ? "DANG_LAM"
                : "DANG_LAM".equals(trangThai) ? "HOAN_THANH"
                : "HOAN_THANH".equals(trangThai) && "CHUA_BAN_GIAO".equals(banGiao)
                ? "DA_BAN_GIAO" : null;
        // Quản lý xem được, nhưng chỉ thợ đang đăng nhập và được phân công mới thao tác.
        if (tiepTheo != null && maThoDangNhap != null
                && maThoDangNhap.equals(row[12])) {
            JButton thaoTac = new JButton("DANG_LAM".equals(tiepTheo) ? "Bắt đầu làm"
                    : "HOAN_THANH".equals(tiepTheo) ? "Hoàn thành" : "Đã bàn giao");
            thaoTac.addActionListener(e -> {
                try {
                    if (!dao.chuyenTrangThai(((Number) row[11]).longValue(),
                            maThoDangNhap, trangThai, tiepTheo))
                        throw new IllegalStateException("Ca đã thay đổi, hãy tải lại.");
                    java.awt.Window dialog = SwingUtilities.getWindowAncestor(thaoTac);
                    if (dialog instanceof JDialog) dialog.dispose();
                    taiDuLieu();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Không cập nhật được trạng thái", JOptionPane.ERROR_MESSAGE);
                }
            });
            p.add(Box.createVerticalStrut(7));
            p.add(thaoTac);
        }
        // Từ chối chỉ khi chưa bắt đầu làm; sẽ hủy lịch và hóa đơn nếu không còn dịch vụ nào.
        if ("CHO_LAM".equals(trangThai) && maThoDangNhap != null
                && maThoDangNhap.equals(row[12])) {
            JButton tuChoi = new JButton("Từ chối dịch vụ");
            tuChoi.addActionListener(e -> tuChoiDichVu(((Number) row[11]).longValue(), tuChoi));
            p.add(Box.createVerticalStrut(5));
            p.add(tuChoi);
        }
        return p;
    }

    private void tuChoiDichVu(long maChiTiet, JButton nguon) {
        String lyDo = JOptionPane.showInputDialog(this, "Nhập lý do từ chối dịch vụ:",
                "Từ chối dịch vụ", JOptionPane.WARNING_MESSAGE);
        if (lyDo == null) return;
        if (lyDo.isBlank()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập lý do từ chối.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Từ chối dịch vụ này? Lịch hẹn sẽ bị hủy nếu không còn dịch vụ nào khác.",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            LichThoSpaDAO.KetQuaTuChoi kq = dao.tuChoiDichVu(maChiTiet, maThoDangNhap, lyDo);
            switch (kq) {
                case KHONG_THANH_CONG -> throw new IllegalStateException("Ca đã thay đổi, hãy tải lại.");
                case DA_HUY_HOA_DON -> JOptionPane.showMessageDialog(this,
                        "Đã hủy hóa đơn Spa. Thu ngân cần hoàn tiền cho khách ngoài hệ thống.");
                case CAN_HOAN_TIEN_THU_CONG -> JOptionPane.showMessageDialog(this,
                        "Đã từ chối dịch vụ. Hóa đơn còn mục khác nên cần quản lý hoàn tiền phần dịch vụ này thủ công.");
            }
            java.awt.Window dialog = SwingUtilities.getWindowAncestor(nguon);
            if (dialog instanceof JDialog) dialog.dispose();
            taiDuLieu();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không từ chối được dịch vụ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiRong(JPanel panel) {
        if (panel.getComponentCount() == 0) {
            JLabel empty = new JLabel("Chưa có ca");
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            empty.setForeground(new Color(145, 165, 195));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);

            panel.add(Box.createVerticalStrut(25));
            panel.add(empty);
        }
    }

    // ================= ROUNDED PANEL =================

    private static class RoundedPanel extends JPanel {

        private final int radius;
        private final Color color;

        public RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.color = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                    radius, radius);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ================= TEST =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ConnectDB.getInstance().connect();

                JFrame frame = new JFrame("TiTi Pet - Điều phối Spa");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(1450, 850);
                frame.setLocationRelativeTo(null);
                frame.setContentPane(new LichThoSpaPanel());
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Không thể kết nối SQL Server:\n" + e.getMessage());
            }
        });
    }
}
