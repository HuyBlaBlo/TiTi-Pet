package com.titipet.bus;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Properties;

/**
 * Gửi mật khẩu tạm qua Gmail SMTP (STARTTLS). Cấu hình đọc từ biến môi trường:
 * TITIPET_SMTP_HOST (mặc định smtp.gmail.com), TITIPET_SMTP_PORT (mặc định 587),
 * TITIPET_SMTP_USER, TITIPET_SMTP_PASSWORD (mật khẩu ứng dụng Gmail), TITIPET_SMTP_FROM.
 * Không ghi mật khẩu ra log/console.
 */
public class MatKhauEmailService {
    private static final int TIMEOUT_MS = 10_000;

    /** Đọc biến môi trường qua hàm để test thay thế được. */
    private final java.util.function.Function<String, String> env;

    public MatKhauEmailService() {
        this(System::getenv);
    }

    public MatKhauEmailService(java.util.function.Function<String, String> env) {
        this.env = env;
    }

    /** Ném IllegalStateException (tiếng Việt) nếu thiếu cấu hình bắt buộc. */
    public void kiemTraCauHinh() {
        layCauHinh();
    }

    /**
     * Gửi thư. Ném IllegalStateException khi thiếu cấu hình hoặc gửi thất bại,
     * thông báo tiếng Việt, không chứa mật khẩu.
     */
    public void guiMatKhauTam(String maNV, String hoTen, String emailNhan,
                              String matKhauTam, int hieuLucPhut) {
        CauHinh cfg = layCauHinh();
        Properties props = new Properties();
        props.put("mail.smtp.host", cfg.host());
        props.put("mail.smtp.port", String.valueOf(cfg.port()));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        props.put("mail.smtp.connectiontimeout", String.valueOf(TIMEOUT_MS));
        props.put("mail.smtp.timeout", String.valueOf(TIMEOUT_MS));
        props.put("mail.smtp.writetimeout", String.valueOf(TIMEOUT_MS));
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(cfg.user(), cfg.password());
            }
        });
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(cfg.from(), "TiTi Pet", StandardCharsets.UTF_8.name()));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(emailNhan, true));
            message.setSubject("[TiTi Pet] Mật khẩu tạm thời của bạn", StandardCharsets.UTF_8.name());
            message.setText(noiDung(maNV, hoTen, matKhauTam, hieuLucPhut), StandardCharsets.UTF_8.name());
            message.setSentDate(new Date());
            Transport.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException ex) {
            // Không đưa ex.getMessage() ra giao diện: có thể chứa chi tiết máy chủ/tài khoản.
            throw new IllegalStateException(
                    "Không gửi được email. Vui lòng kiểm tra kết nối Internet, cấu hình SMTP "
                            + "và địa chỉ email của nhân viên.", ex);
        }
    }

    static String noiDung(String maNV, String hoTen, String matKhauTam, int hieuLucPhut) {
        return "Xin chào " + (hoTen == null ? "" : hoTen) + ",\n\n"
                + "Bạn vừa yêu cầu cấp lại mật khẩu cho hệ thống TiTi Pet.\n\n"
                + "Mã nhân sự: " + maNV + "\n"
                + "Mật khẩu tạm: " + matKhauTam + "\n"
                + "Hiệu lực: " + hieuLucPhut + " phút kể từ khi nhận được email này.\n\n"
                + "Hãy đăng nhập bằng mật khẩu tạm trong thời hạn trên. Sau khi đăng nhập, hệ thống sẽ "
                + "yêu cầu bạn đổi sang mật khẩu mới ngay.\n\n"
                + "Nếu bạn không yêu cầu, hãy bỏ qua email này và báo quản lý cửa hàng.\n\n"
                + "TiTi Pet";
    }

    private CauHinh layCauHinh() {
        String user = giaTri("TITIPET_SMTP_USER");
        String password = env.apply("TITIPET_SMTP_PASSWORD");
        if (user == null || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình gửi email. Cần đặt biến môi trường TITIPET_SMTP_USER và "
                            + "TITIPET_SMTP_PASSWORD (mật khẩu ứng dụng Gmail), có thể thêm TITIPET_SMTP_FROM.");
        }
        String host = giaTri("TITIPET_SMTP_HOST");
        String portText = giaTri("TITIPET_SMTP_PORT");
        int port = 587;
        if (portText != null) {
            try {
                port = Integer.parseInt(portText);
                if (port < 1 || port > 65535) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                throw new IllegalStateException("TITIPET_SMTP_PORT không hợp lệ (cần số từ 1 đến 65535).");
            }
        }
        String from = giaTri("TITIPET_SMTP_FROM");
        return new CauHinh(host == null ? "smtp.gmail.com" : host, port, user, password,
                from == null ? user : from);
    }

    private String giaTri(String ten) {
        String v = env.apply(ten);
        return v == null || v.isBlank() ? null : v.strip();
    }

    private record CauHinh(String host, int port, String user, String password, String from) { }
}
