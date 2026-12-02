package com.titipet.bus;

import com.titipet.dao.NhanVienDAO;
import com.titipet.dao.NhanVienDAO.KetQuaCapTam;
import com.titipet.dao.NhanVienDAO.KetQuaDoiMatKhau;
import com.titipet.util.PasswordUtil;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Đổi mật khẩu và quên mật khẩu (mật khẩu tạm qua email). */
public class MatKhauService {
    public static final int HIEU_LUC_TAM_PHUT = 10;
    public static final int SO_MAT_KHAU_CU_BI_CHAN = 3;
    public static final int GIAN_CACH_YEU_CAU_GIAY = 60;
    public static final int DO_DAI_TOI_THIEU = 8;
    public static final String THONG_BAO_QUEN_MAT_KHAU =
            "Nếu mã nhân sự tồn tại và có email, mật khẩu tạm đã được gửi.";

    private static final Logger LOG = Logger.getLogger(MatKhauService.class.getName());
    private static final String HOA = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String THUONG = "abcdefghijkmnpqrstuvwxyz";
    private static final String SO = "23456789";
    private static final String DAC_BIET = "@#$%&*!?";
    private static final int DO_DAI_MAT_KHAU_TAM = 10;

    private final NhanVienDAO nhanVienDAO;
    private final MatKhauEmailService emailService;
    private final SecureRandom random = new SecureRandom();
    /** Thời điểm (ms) yêu cầu gần nhất theo mã nhân sự; chặn cả khi gửi lỗi hoặc mã không tồn tại. */
    private final Map<String, Long> lanYeuCauCuoi = new ConcurrentHashMap<>();

    public MatKhauService() {
        this(new NhanVienDAO(), new MatKhauEmailService());
    }

    public MatKhauService(NhanVienDAO nhanVienDAO, MatKhauEmailService emailService) {
        this.nhanVienDAO = Objects.requireNonNull(nhanVienDAO);
        this.emailService = Objects.requireNonNull(emailService);
    }

    /** Quy tắc mật khẩu mới; ném IllegalArgumentException tiếng Việt khi vi phạm. */
    public static void kiemTraQuyTac(String matKhauMoi) {
        if (matKhauMoi == null || matKhauMoi.length() < DO_DAI_TOI_THIEU) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất " + DO_DAI_TOI_THIEU + " ký tự.");
        }
        if (matKhauMoi.chars().noneMatch(Character::isUpperCase)) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 1 chữ hoa.");
        }
        if (matKhauMoi.chars().noneMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 1 chữ số.");
        }
        if (matKhauMoi.chars().noneMatch(c -> !Character.isLetterOrDigit(c))) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 1 ký tự đặc biệt (không phải chữ hoặc số).");
        }
    }

    public void doiMatKhau(String maNV, String matKhauHienTai, String matKhauMoi, String nhapLai) {
        if (maNV == null || maNV.isBlank()) {
            throw new IllegalArgumentException("Chưa xác định nhân viên cần đổi mật khẩu.");
        }
        if (matKhauHienTai == null || matKhauHienTai.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        kiemTraQuyTac(matKhauMoi);
        if (!matKhauMoi.equals(nhapLai)) {
            throw new IllegalArgumentException("Mật khẩu nhập lại không khớp.");
        }
        if (matKhauMoi.equals(matKhauHienTai)) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng mật khẩu hiện tại.");
        }
        KetQuaDoiMatKhau kq;
        try {
            kq = nhanVienDAO.doiMatKhau(maNV, matKhauHienTai, matKhauMoi,
                    PasswordUtil.bamMatKhau(matKhauMoi), SO_MAT_KHAU_CU_BI_CHAN);
        } catch (SQLException ex) {
            throw new IllegalStateException("Không thể đổi mật khẩu. Vui lòng kiểm tra kết nối CSDL.", ex);
        }
        switch (kq) {
            case THANH_CONG -> { }
            case SAI_MAT_KHAU_HIEN_TAI -> throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
            case TRUNG_MAT_KHAU_CU -> throw new IllegalArgumentException(
                    "Mật khẩu mới không được trùng mật khẩu hiện tại hoặc " + SO_MAT_KHAU_CU_BI_CHAN
                            + " mật khẩu gần nhất.");
            case KHONG_TIM_THAY -> throw new IllegalArgumentException("Không tìm thấy tài khoản nhân viên.");
        }
    }

    /**
     * Quên mật khẩu. Kết quả bình thường luôn như nhau (không lộ tài khoản có tồn tại hay không).
     * Ném IllegalStateException (tiếng Việt) khi thiếu cấu hình, gửi mail lỗi hoặc lỗi CSDL;
     * khi đó không có mật khẩu tạm nào được ghi.
     */
    public void quenMatKhau(String maNV) {
        if (maNV == null || maNV.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã nhân sự.");
        }
        String ma = maNV.strip().toUpperCase(java.util.Locale.ROOT);
        emailService.kiemTraCauHinh(); // không phụ thuộc tài khoản nên không làm lộ thông tin
        if (biGioiHan(ma)) {
            LOG.info("Quên mật khẩu: bỏ qua do yêu cầu quá nhanh, ma=" + antoanLog(ma));
            return;
        }
        String matKhauTam = taoMatKhauTam();
        try {
            KetQuaCapTam kq = nhanVienDAO.capMatKhauTam(ma, PasswordUtil.bamMatKhau(matKhauTam),
                    HIEU_LUC_TAM_PHUT, HIEU_LUC_TAM_PHUT * 60 - GIAN_CACH_YEU_CAU_GIAY,
                    (hoTen, email) -> emailService.guiMatKhauTam(ma, hoTen, email, matKhauTam, HIEU_LUC_TAM_PHUT));
            if (kq != KetQuaCapTam.DA_CAP) {
                LOG.info("Quên mật khẩu: không cấp (" + kq + "), ma=" + antoanLog(ma));
            }
        } catch (NhanVienDAO.GuiThuException ex) {
            lanYeuCauCuoi.remove(ma); // gửi lỗi: cho thử lại ngay sau khi sửa cấu hình/mạng
            if (ex.getCause() instanceof IllegalStateException ise) throw ise;
            throw new IllegalStateException("Không gửi được email. Vui lòng thử lại sau.");
        } catch (SQLException ex) {
            lanYeuCauCuoi.remove(ma);
            LOG.log(Level.WARNING, "Quên mật khẩu: lỗi CSDL, ma=" + antoanLog(ma));
            throw new IllegalStateException("Không thể xử lý yêu cầu. Vui lòng kiểm tra kết nối CSDL.", ex);
        }
    }

    private boolean biGioiHan(String ma) {
        long now = System.currentTimeMillis();
        Long truoc = lanYeuCauCuoi.put(ma, now);
        if (truoc != null && now - truoc < GIAN_CACH_YEU_CAU_GIAY * 1000L) {
            lanYeuCauCuoi.put(ma, truoc); // không kéo dài thời gian chờ vì bấm lặp
            return true;
        }
        return false;
    }

    private String taoMatKhauTam() {
        StringBuilder sb = new StringBuilder();
        sb.append(chon(HOA)).append(chon(THUONG)).append(chon(SO)).append(chon(DAC_BIET));
        String tatCa = HOA + THUONG + SO + DAC_BIET;
        while (sb.length() < DO_DAI_MAT_KHAU_TAM) sb.append(chon(tatCa));
        char[] c = sb.toString().toCharArray();
        for (int i = c.length - 1; i > 0; i--) { // xáo trộn Fisher-Yates
            int j = random.nextInt(i + 1);
            char t = c[i]; c[i] = c[j]; c[j] = t;
        }
        return new String(c);
    }

    private char chon(String s) {
        return s.charAt(random.nextInt(s.length()));
    }

    private static String antoanLog(String ma) {
        return ma.replaceAll("[^A-Za-z0-9_-]", "?");
    }
}
