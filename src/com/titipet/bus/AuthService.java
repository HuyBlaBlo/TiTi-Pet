package com.titipet.bus;

import com.titipet.dao.NhanVienDAO;
import com.titipet.entity.NhanVien;
import com.titipet.entity.enums.VaiTro;
import com.titipet.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

public class AuthService {
    private final NhanVienDAO nhanVienDAO;
    private NhanVien nhanVienDangNhap;
    /** Phiên đăng nhập hiện tại dùng chung toàn ứng dụng (dialog không cần nhận AuthService). */
    private static volatile AuthService phienHienTai;

    public AuthService() {
        this(new NhanVienDAO());
    }

    public AuthService(NhanVienDAO nhanVienDAO) {
        this.nhanVienDAO = Objects.requireNonNull(nhanVienDAO);
    }

    /**
     * Xác thực thông tin đăng nhập.
     * Thành công: trả về NhanVien.
     * Thất bại: ném IllegalArgumentException.
     */
    public NhanVien dangNhap(String tenDangNhap, String matKhau){
        nhanVienDangNhap = null;
        validateInput(tenDangNhap,matKhau);
        NhanVien nhanVien;
        try{
            nhanVien = nhanVienDAO
                    .timTheoMaNhanVien(tenDangNhap.trim())
                    .orElseThrow(AuthService::thongTinDangNhapKhongDung);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Không thể kiểm tra thông tin đăng nhập. Vui lòng kiểm tra kết nối CSDL.", e);
        }
        //Kiem tra mat khau
        if(!PasswordUtil.kiemTraMatKhau(matKhau,nhanVien.getMatKhau())){
            throw thongTinDangNhapKhongDung();
        }

        if (nhanVien.isDoiMatKhauLanDau() && nhanVien.isMatKhauTamHetHan()) {
            throw new IllegalArgumentException(
                    "Mật khẩu tạm đã hết hạn, vui lòng bấm Quên mật khẩu để nhận mật khẩu tạm mới.");
        }

        nhanVien.setMatKhau(null);

        nhanVienDangNhap =  nhanVien;
        phienHienTai = this;
        return nhanVienDangNhap;
    }

    //
    private void validateInput(String tenDangNhap, String matKhau) {
        if(null == tenDangNhap || tenDangNhap.isBlank()){
            throw new IllegalArgumentException("Vui lòng nhập mã nhân sự");
        }
        if(null == matKhau || matKhau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu!");
        }
    }

    // Đăng xuất
    public void dangXuat(){
        nhanVienDangNhap = null;
        if (phienHienTai == this) phienHienTai = null;
    }

    // Lấy nhân viên đang đăng nhập
    public Optional<NhanVien> getNhanVienDangNhap(){
        return Optional.ofNullable(nhanVienDangNhap);
    }
    // Kiểm tra đã đăng nhập chưa
    public boolean daDangNhap(){
        return nhanVienDangNhap!=null ;
    }

    // Kiểm tra vai trò
    public boolean coVaiTro(VaiTro vaiTro) {
        return nhanVienDangNhap != null
                && nhanVienDangNhap.getVaiTro() == vaiTro;
    }

    /** Người đang đăng nhập có phải Quản lý không (false nếu chưa đăng nhập). */
    public static boolean laQuanLyHienTai() {
        AuthService phien = phienHienTai;
        return phien != null && phien.coVaiTro(VaiTro.QUAN_LY);
    }

    private static IllegalArgumentException thongTinDangNhapKhongDung(){
        return new IllegalArgumentException("Mã nhân sự hoặc mật khẩu không đúng");
    }

}
