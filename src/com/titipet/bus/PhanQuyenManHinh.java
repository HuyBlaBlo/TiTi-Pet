package com.titipet.bus;

import com.titipet.entity.NhanVien;
import com.titipet.entity.enums.VaiTro;
import java.util.Objects;

/** kiểm tra quyền mở màn hình*/
public final class PhanQuyenManHinh {
    private final AuthService authService;

    public PhanQuyenManHinh(AuthService authService) {
        this.authService = Objects.requireNonNull(authService);
    }

    /**
     * truyền vào là 1 màn hinh được phân quyền
     * @param maManHinh
     * @return
     */
    public boolean duocTruyCap(String maManHinh) {
        VaiTro vaiTro = authService
                .getNhanVienDangNhap()
                .map(nhanVien ->nhanVien.getVaiTro())
                .orElse(null);
        return duocTruyCap(vaiTro, maManHinh);
    }

    public static boolean duocTruyCap(VaiTro vaiTro, String maManHinh) {
        if (vaiTro == null || maManHinh == null)
            return false;

        return switch (maManHinh) {
                    case "trang-chu" -> true;
                    case "chot-ca", "lich-hen", "tiep-nhan-spa", "ban-hang",
                         "doi-tra", "hoa-don", "khach-hang", "thu-cung", "kho",
                         "dich-vu-san-pham", "khuyen-mai" ->
                            vaiTro == VaiTro.QUAN_LY || vaiTro == VaiTro.THU_NGAN;
                    // Mỗi thợ Spa chỉ nhìn thấy công việc được giao theo mã nhân viên đăng nhập.
                    // Thu ngân chỉ xem toàn bộ ca (không có nút thao tác vì không phải thợ được giao).
                    case "dieu-phoi-spa" -> vaiTro == VaiTro.QUAN_LY || vaiTro == VaiTro.THU_NGAN
                            || vaiTro == VaiTro.THO_SPA;
                    case "thong-ke" -> vaiTro == VaiTro.QUAN_LY;
                    // Mã màn hình mới phải khai báo quyền ở trên, chưa khai báo thì mặc định bị chặn.
                    default -> false;
        };
    }
}
