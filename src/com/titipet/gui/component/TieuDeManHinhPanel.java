package com.titipet.gui.component;

import com.titipet.gui.PosUI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Phần tiêu đề (header) dùng chung cho mọi màn hình trong khu vực nội dung.
 *
 * <p>Giao diện lấy từ tiêu đề của Trang chủ:
 * <pre>
 * TI TI PET • WORKSPACE                       [📆 dd/MM/yyyy]  [● Ca đang mở]  [phần thêm...]
 * Tên màn hình
 * Dòng mô tả
 * </pre>
 *
 * <p>Cách dùng trong một panel:
 * <pre>
 * TieuDeManHinhPanel tieuDe = new TieuDeManHinhPanel("Mô tả ngắn của màn hình");
 * tieuDe.themBenPhai(nutLamMoi);          // tùy chọn: nút/nhãn riêng của panel
 * add(tieuDe, BorderLayout.NORTH);
 * </pre>
 *
 * <p>Tên màn hình (dòng lớn) do {@code MainFrame} đặt tự động theo tên menu của
 * {@code SidebarPanel}, nên panel không phải gõ lại. Trạng thái ca cũng do
 * {@code MainFrame} đẩy xuống qua {@link #setCaDangMo(boolean)}.
 */
public class TieuDeManHinhPanel extends JPanel {

    // ===== Hằng số giao diện (tập trung một chỗ, lấy đúng từ TrangChuPanel) =====
    private static final String FONT = "Segoe UI";
    private static final Color MAU_BRAND = PosUI.BLUE;
    private static final Color MAU_TIEU_DE = PosUI.NAVY;
    private static final Color MAU_MO_TA = PosUI.MUTED;
    /** Xanh lá của trạng thái "đang mở ca" (trùng màu MainFrame dùng trước đây). */
    private static final Color MAU_CA_MO = new Color(22, 163, 74);
    /** Xám của trạng thái "chưa mở ca". */
    private static final Color MAU_CA_DONG = PosUI.MUTED;

    private static final int CO_BRAND = 10;
    private static final int CO_TIEU_DE = 27;
    private static final int CO_MO_TA = 12;
    private static final int CO_BADGE = 12;
    private static final int CO_ICON = 17;
    private static final int CO_CHAM = 10;
    private static final int KHOANG_ICON_CHU = 6;
    private static final int KHOANG_BADGE = 10;

    private static final String CHU_BRAND = "TI TI PET • WORKSPACE";
    private static final String CHU_CA_MO = "Ca đang mở";
    private static final String CHU_CA_DONG = "Chưa mở ca";
    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JLabel nhanTieuDe = nhan("", CO_TIEU_DE, MAU_TIEU_DE, true);
    private final JLabel nhanMoTa = nhan("", CO_MO_TA, MAU_MO_TA, false);
    private final JLabel nhanNgay = nhan("", CO_BADGE, MAU_MO_TA, false);
    private final JLabel nhanCa = nhan(CHU_CA_DONG, CO_BADGE, MAU_CA_DONG, true);
    private final JPanel benPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, KHOANG_BADGE, 0));

    /** true khi panel tự đặt tiêu đề riêng; khi đó MainFrame không ghi đè bằng tên menu. */
    private boolean tieuDeTuDat;
    private boolean caDangMo;

    /**
     * Header có tên màn hình tự lấy từ menu (do {@code MainFrame} đặt khi đăng ký panel).
     *
     * @param moTa dòng mô tả ngắn dưới tiêu đề (có thể rỗng)
     */
    public TieuDeManHinhPanel(String moTa) {
        super(new BorderLayout());
        setOpaque(false);

        JPanel ben = new JPanel();
        ben.setOpaque(false);
        ben.setLayout(new BoxLayout(ben, BoxLayout.Y_AXIS));
        ben.add(nhan(CHU_BRAND, CO_BRAND, MAU_BRAND, true));
        ben.add(nhanTieuDe);
        ben.add(nhanMoTa);
        add(ben, BorderLayout.WEST);

        benPhai.setOpaque(false);
        nhanNgay.setIcon(layIconLich());
        nhanNgay.setIconTextGap(KHOANG_ICON_CHU);
        nhanCa.setIconTextGap(KHOANG_ICON_CHU);
        benPhai.add(nhanNgay);
        benPhai.add(nhanCa);
        add(benPhai, BorderLayout.EAST);

        setMoTa(moTa);
        capNhatNgay();
        setCaDangMo(false);
    }

    /**
     * Header có tiêu đề do panel tự đặt (ví dụ Trang chủ đổi tiêu đề theo vai trò).
     * Tiêu đề này sẽ không bị ghi đè bởi tên menu.
     *
     * @param tieuDe tiêu đề lớn
     * @param moTa   dòng mô tả ngắn dưới tiêu đề
     */
    public TieuDeManHinhPanel(String tieuDe, String moTa) {
        this(moTa);
        setTieuDe(tieuDe);
    }

    /** Đặt tiêu đề lớn do panel tự chọn; từ lúc này tên menu không ghi đè nữa. */
    public void setTieuDe(String tieuDe) {
        tieuDeTuDat = true;
        nhanTieuDe.setText(tieuDe == null ? "" : tieuDe);
    }

    /**
     * Đặt tiêu đề theo tên menu. Chỉ có tác dụng nếu panel chưa tự đặt tiêu đề
     * bằng {@link #setTieuDe(String)}. Dành cho {@code MainFrame}.
     */
    public void setTieuDeTheoMenu(String tenMenu) {
        if (!tieuDeTuDat) {
            nhanTieuDe.setText(tenMenu == null ? "" : tenMenu);
        }
    }

    /** Đổi dòng mô tả dưới tiêu đề. Chuỗi rỗng vẫn giữ chiều cao dòng để các màn hình đều nhau. */
    public void setMoTa(String moTa) {
        nhanMoTa.setText(moTa == null || moTa.isBlank() ? " " : moTa);
    }

    /**
     * Cập nhật badge ca: xanh lá + "Ca đang mở", hoặc xám + "Chưa mở ca".
     * Chấm tròn là Icon vẽ tay nên trạng thái không phụ thuộc vào so khớp chuỗi.
     */
    public void setCaDangMo(boolean dangMo) {
        caDangMo = dangMo;
        Color mau = dangMo ? MAU_CA_MO : MAU_CA_DONG;
        nhanCa.setText(dangMo ? CHU_CA_MO : CHU_CA_DONG);
        nhanCa.setForeground(mau);
        nhanCa.setIcon(new ChamTron(CO_CHAM, mau));
    }

    /** @return true nếu header đang hiển thị trạng thái "Ca đang mở". */
    public boolean isCaDangMo() {
        return caDangMo;
    }

    /** Ẩn/hiện badge ca (Trang chủ của Thợ Spa không có khái niệm ca riêng). */
    public void setHienThiCa(boolean hien) {
        nhanCa.setVisible(hien);
    }

    /** Đưa badge ngày về ngày hiện tại (gọi lại khi màn hình mở qua nửa đêm). */
    public void capNhatNgay() {
        nhanNgay.setText(LocalDate.now().format(DINH_DANG_NGAY));
    }

    /**
     * Gắn thêm nút/nhãn riêng của panel vào hàng bên phải, sau badge ngày và badge ca.
     *
     * @param cacThanhPhan các component cần thêm, theo thứ tự từ trái sang phải
     */
    public void themBenPhai(Component... cacThanhPhan) {
        for (Component c : cacThanhPhan) {
            benPhai.add(c);
        }
        benPhai.revalidate();
        benPhai.repaint();
    }

    /**
     * Tìm mọi header nằm trong một panel (quét theo kiểu lớp, không so khớp chuỗi).
     * MainFrame dùng hàm này một lần khi đăng ký panel để lập danh sách header.
     */
    public static List<TieuDeManHinhPanel> timTrong(Container goc) {
        List<TieuDeManHinhPanel> ketQua = new ArrayList<>();
        timTrong(goc, ketQua);
        return ketQua;
    }

    private static void timTrong(Component c, List<TieuDeManHinhPanel> ketQua) {
        if (c instanceof TieuDeManHinhPanel t) {
            ketQua.add(t);
            return;
        }
        if (c instanceof Container cha) {
            for (Component con : cha.getComponents()) {
                timTrong(con, ketQua);
            }
        }
    }

    /**
     * Header chỉ cao đúng nội dung. Nếu không giới hạn, BoxLayout của panel cha
     * sẽ kéo giãn header theo chiều dọc.
     */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private static JLabel nhan(String chu, int co, Color mau, boolean dam) {
        JLabel l = new JLabel(chu);
        l.setFont(new Font(FONT, dam ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static Icon layIconLich() {
        ImageIcon anh = PosUI.assetIcon("resources/icons/home-page/calendar.png", CO_ICON, CO_ICON);
        return anh;
    }

    /**
     * Chấm tròn tô màu, vẽ bằng Graphics2D (bật khử răng cưa). Dùng Icon thay vì ký tự "●"
     * để màu chấm đổi độc lập với chữ và không còn phải so khớp chuỗi.
     */
    private static final class ChamTron implements Icon {
        private final int duongKinh;
        private final Color mau;

        ChamTron(int duongKinh, Color mau) {
            this.duongKinh = duongKinh;
            this.mau = mau;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(mau);
            g2.fillOval(x, y, duongKinh, duongKinh);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return duongKinh;
        }

        @Override
        public int getIconHeight() {
            return duongKinh;
        }
    }
}
