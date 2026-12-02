package com.titipet.gui.dialog;

import com.titipet.bus.MatKhauService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

/**
 * Dialog đổi mật khẩu. Chế độ bắt buộc (sau khi đăng nhập bằng mật khẩu tạm) không có nút Hủy
 * và đóng bằng nút X được coi là hủy: bên gọi phải đăng xuất.
 */
public class ChangePasswordDialog extends JDialog {
    private final MatKhauService matKhauService;
    private final String maNV;
    private final boolean batBuoc;
    private final JPasswordField txtHienTai = new JPasswordField(22);
    private final JPasswordField txtMoi = new JPasswordField(22);
    private final JPasswordField txtNhapLai = new JPasswordField(22);
    private final JButton btnDoi = new JButton("Đổi mật khẩu");
    private final JButton btnHuy = new JButton("Hủy");
    private final JLabel lblThongBao = new JLabel(" ");
    private boolean thanhCong;
    private boolean dangXuLy;

    public ChangePasswordDialog(Window owner, MatKhauService matKhauService, String maNV, boolean batBuoc) {
        super(owner, batBuoc ? "Đổi mật khẩu bắt buộc" : "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);
        this.matKhauService = matKhauService;
        this.maNV = maNV;
        this.batBuoc = batBuoc;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (!dangXuLy) dispose(); // batBuoc: bên gọi thấy chưa thành công nên đăng xuất
            }
        });
        taoGiaoDien();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    /** Sau khi setVisible(true) trả về: true nếu đã đổi mật khẩu thành công. */
    public boolean daDoiThanhCong() {
        return thanhCong;
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        String huongDan = batBuoc
                ? "<html>Bạn đang dùng mật khẩu tạm. Nhập mật khẩu tạm làm mật khẩu hiện tại và đặt mật khẩu mới để tiếp tục.<br>Đóng cửa sổ sẽ đăng xuất.</html>"
                : "<html>Mật khẩu mới: tối thiểu 8 ký tự, có chữ hoa, chữ số và ký tự đặc biệt;<br>không trùng 3 mật khẩu gần nhất.</html>";
        root.add(new JLabel(huongDan), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        themDong(form, 0, "Mật khẩu hiện tại" + (batBuoc ? " (mật khẩu tạm)" : ""), txtHienTai);
        themDong(form, 1, "Mật khẩu mới", txtMoi);
        themDong(form, 2, "Nhập lại mật khẩu mới", txtNhapLai);
        root.add(form, BorderLayout.CENTER);

        lblThongBao.setForeground(mau("Actions.Red", Color.RED));
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.add(btnDoi);
        if (!batBuoc) nut.add(btnHuy);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(lblThongBao, BorderLayout.NORTH);
        south.add(nut, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnDoi);

        btnDoi.addActionListener(e -> doiMatKhau());
        btnHuy.addActionListener(e -> dispose());
    }

    private void themDong(JPanel form, int row, String nhan, JPasswordField field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 12);
        form.add(new JLabel(nhan), c);
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        form.add(field, c);
    }

    private void doiMatKhau() {
        if (dangXuLy) return;
        String hienTai = new String(txtHienTai.getPassword());
        String moi = new String(txtMoi.getPassword());
        String nhapLai = new String(txtNhapLai.getPassword());
        if (!moi.equals(nhapLai)) {
            lblThongBao.setText("Mật khẩu nhập lại không khớp.");
            return;
        }
        dangXuLy = true;
        btnDoi.setEnabled(false);
        btnHuy.setEnabled(false);
        lblThongBao.setForeground(mau("Component.accentColor", Color.BLUE));
        lblThongBao.setText("Đang xử lý...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                matKhauService.doiMatKhau(maNV, hienTai, moi, nhapLai);
                return null;
            }

            @Override
            protected void done() {
                dangXuLy = false;
                try {
                    get();
                    thanhCong = true;
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    btnDoi.setEnabled(true);
                    btnHuy.setEnabled(true);
                    lblThongBao.setForeground(mau("Actions.Red", Color.RED));
                    lblThongBao.setText(" ");
                    String msg = (cause instanceof IllegalArgumentException || cause instanceof IllegalStateException)
                            ? cause.getMessage() : "Lỗi hệ thống khi đổi mật khẩu.";
                    JOptionPane.showMessageDialog(ChangePasswordDialog.this, msg, "Không thể đổi mật khẩu",
                            JOptionPane.WARNING_MESSAGE);
                } finally {
                    if (!thanhCong) {
                        txtHienTai.setText("");
                        txtMoi.setText("");
                        txtNhapLai.setText("");
                    }
                }
            }
        }.execute();
    }

    /** Lấy màu theo theme FlatLaf thay vì đặt màu cứng. */
    private static Color mau(String key, Color fallback) {
        Color c = UIManager.getColor(key);
        return c != null ? c : fallback;
    }
}
