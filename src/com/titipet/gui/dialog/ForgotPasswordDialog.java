package com.titipet.gui.dialog;

import com.titipet.bus.MatKhauService;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/** Dialog quên mật khẩu: nhập mã nhân sự, gửi mật khẩu tạm qua email. */
public class ForgotPasswordDialog extends JDialog {
    private final MatKhauService matKhauService;
    private final JTextField txtMaNV = new JTextField(20);
    private final JButton btnGui = new JButton("Gửi mật khẩu tạm");
    private final JButton btnDong = new JButton("Đóng");
    private final JLabel lblThongBao = new JLabel(" ");
    private boolean dangGui;

    public ForgotPasswordDialog(Window owner, MatKhauService matKhauService, String maNVGoiY) {
        super(owner, "Quên mật khẩu", ModalityType.APPLICATION_MODAL);
        this.matKhauService = matKhauService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        if (maNVGoiY != null) txtMaNV.setText(maNVGoiY.strip());
        taoGiaoDien();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    private void taoGiaoDien() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        root.add(new JLabel("<html>Nhập mã nhân sự. Mật khẩu tạm (hiệu lực "
                + MatKhauService.HIEU_LUC_TAM_PHUT + " phút) sẽ được gửi qua email của nhân viên.</html>"),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new BorderLayout(10, 0));
        form.add(new JLabel("Mã nhân sự"), BorderLayout.WEST);
        txtMaNV.putClientProperty("JTextField.placeholderText", "VD: NV002");
        form.add(txtMaNV, BorderLayout.CENTER);
        root.add(form, BorderLayout.CENTER);

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.add(btnGui);
        nut.add(btnDong);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(lblThongBao, BorderLayout.NORTH);
        south.add(nut, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnGui);

        btnGui.addActionListener(e -> gui());
        btnDong.addActionListener(e -> dispose());
    }

    private void gui() {
        if (dangGui) return;
        String ma = txtMaNV.getText();
        if (ma.isBlank()) {
            lblThongBao.setForeground(mau("Actions.Red", Color.RED));
            lblThongBao.setText("Vui lòng nhập mã nhân sự.");
            return;
        }
        dangGui = true;
        btnGui.setEnabled(false);
        txtMaNV.setEditable(false);
        lblThongBao.setForeground(mau("Component.accentColor", Color.BLUE));
        lblThongBao.setText("Đang gửi...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                matKhauService.quenMatKhau(ma);
                return null;
            }

            @Override
            protected void done() {
                dangGui = false;
                btnGui.setEnabled(true);
                txtMaNV.setEditable(true);
                try {
                    get();
                    lblThongBao.setForeground(mau("Actions.Green", Color.GREEN));
                    lblThongBao.setText("<html>" + MatKhauService.THONG_BAO_QUEN_MAT_KHAU + "</html>");
                    pack();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    lblThongBao.setText(" ");
                    String msg = (cause instanceof IllegalArgumentException || cause instanceof IllegalStateException)
                            ? cause.getMessage() : "Lỗi hệ thống. Vui lòng thử lại sau.";
                    JOptionPane.showMessageDialog(ForgotPasswordDialog.this, msg, "Không thể gửi mật khẩu tạm",
                            JOptionPane.WARNING_MESSAGE);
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
