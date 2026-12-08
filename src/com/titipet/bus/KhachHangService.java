package com.titipet.bus;

import com.titipet.dao.KhachHangDAO;
import com.titipet.entity.KhachHang;
import com.titipet.entity.enums.HangTV;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class KhachHangService {
	private final KhachHangDAO khachHangDAO;

    public KhachHangService() {
        this.khachHangDAO = new KhachHangDAO();
    }

    /**
     * Lấy dữ liệu danh sách khách hàng nạp thẳng lên JTable
     */
    public List<Object[]> layDanhSachHienThiBang(String keyword) throws Exception {
        try {
            return khachHangDAO.getDanhSachHienThiBang(keyword);
        } catch (SQLException e) {
            throw new Exception("Lỗi khi tải danh sách khách hàng từ CSDL: " + e.getMessage());
        }
    }
    
    /**
     * Lấy danh sách khách hàng hiển thị bảng, giới hạn số dòng (gioiHan <= 0: lấy toàn bộ)
     */
    public List<Object[]> layDanhSachHienThiBang(String keyword, int gioiHan) throws Exception {
        try {
            return khachHangDAO.getDanhSachHienThiBang(keyword, gioiHan);
        } catch (SQLException e) {
            throw new Exception("Lỗi khi tải danh sách khách hàng từ CSDL: " + e.getMessage());
        }
    }
    
    /**
     * Lấy danh sách toàn bộ khách hàng phục vụ các ComboBox chọn chủ nuôi
     */
    public List<KhachHang> layTatCaKhachHang() throws Exception {
        return khachHangDAO.layTatCaKhachHang();
    }
    
    /**
     * Tra cứu khách hàng theo mã hoặc số điện thoại
     */
    public KhachHang timKhachHangTheoMaHoacSDT(String tuKhoa) throws Exception {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            throw new Exception("Vui lòng nhập mã khách hàng hoặc số điện thoại để tra cứu!");
        }
        try {
            return khachHangDAO.findByIdOrPhone(tuKhoa.trim());
        } catch (SQLException e) {
            throw new Exception("Lỗi khi tìm kiếm khách hàng: " + e.getMessage());
        }
    }
    
    /**
     * Tìm khách theo mã, số điện thoại hoặc họ tên. Trả về danh sách để nhân viên tự chọn,
     * không tự lấy kết quả đầu tiên.
     */
    public List<KhachHang> timKiemKhachHang(String tuKhoa) throws Exception {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã, số điện thoại hoặc họ tên khách hàng.");
        }
        try {
            return khachHangDAO.timKiemKhachHang(tuKhoa);
        } catch (SQLException e) {
            throw new Exception("Lỗi khi tìm kiếm khách hàng: " + e.getMessage());
        }
    }

    /**
     * Thêm mới một khách hàng. Họ tên bắt buộc; số điện thoại không bắt buộc nhưng nếu có
     * thì phải đúng định dạng và không trùng. Mã khách hàng được sinh tự động nếu chưa có.
     */
    public void themKhachHang(KhachHang kh) throws Exception {
        validateThongTinKhachHang(kh);
        kh.setHoTen(kh.getHoTen().trim());
        kh.setSoDienThoai(chuanHoaSdtTuyChon(kh.getSoDienThoai()));

        try {
            // Chỉ kiểm tra trùng khi có số điện thoại; nhiều khách không SĐT là hợp lệ.
            if (kh.getSoDienThoai() != null) {
                KhachHang daTonTai = khachHangDAO.findByIdOrPhone(kh.getSoDienThoai());
                if (daTonTai != null) {
                    throw new Exception("Số điện thoại này đã được đăng ký bởi khách hàng: "
                            + daTonTai.getHoTen() + " (" + daTonTai.getMaKH()
                            + "). Vui lòng tìm và chọn hồ sơ hiện có.");
                }
            }
            if (kh.getHangTV() == null) {
                kh.setHangTV(HangTV.THUONG);
            }

            boolean tuSinhMa = kh.getMaKH() == null || kh.getMaKH().isBlank();
            for (int lan = 1; ; lan++) {
                if (tuSinhMa) kh.setMaKH(khachHangDAO.phatSinhMaKhachHang());
                try {
                    if (!khachHangDAO.insertKhachHang(kh)) {
                        throw new Exception("Thêm khách hàng thất bại! Vui lòng kiểm tra lại kết nối.");
                    }
                    return;
                } catch (SQLException e) {
                    // 2627/2601: trùng khóa. Mã tự sinh bị người khác lấy trước thì thử lại.
                    if (tuSinhMa && lan < 3 && (e.getErrorCode() == 2627 || e.getErrorCode() == 2601)
                            && !e.getMessage().contains("UQ_KhachHang_SDT")
                            && !e.getMessage().contains("UX_KhachHang_SDT")) {
                        continue;
                    }
                    throw e;
                }
            }
        } catch (SQLException e) {
            throw new Exception(dichLoiCsdl(e));
        }
    }

    /** Đổi lỗi SQL Server thành thông báo nghiệp vụ dễ hiểu. */
    private static String dichLoiCsdl(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (e.getErrorCode() == 515 && msg.contains("soDienThoai"))
            return "CSDL chưa cho phép khách hàng không có số điện thoại. "
                    + "Vui lòng chạy script database/patch_spa_booking_flow_20261207.sql.";
        if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601)
            return "Số điện thoại hoặc mã khách hàng đã tồn tại. Vui lòng tìm và chọn hồ sơ hiện có.";
        return "Lỗi CSDL khi lưu khách hàng: " + msg;
    }

    /** Chuỗi trống -> null; có giá trị thì cắt khoảng trắng. */
    private static String chuanHoaSdtTuyChon(String sdt) {
        return (sdt == null || sdt.isBlank()) ? null : sdt.strip();
    }

    /**
     * Cập nhật thông tin khách hàng
     */
    public void capNhatKhachHang(KhachHang kh) throws Exception {
        if (kh.getMaKH() == null || kh.getMaKH().trim().isEmpty()) {
            throw new Exception("Mã khách hàng không được để trống khi thực hiện cập nhật!");
        }
        validateThongTinKhachHang(kh);
        kh.setHoTen(kh.getHoTen().trim());
        kh.setSoDienThoai(chuanHoaSdtTuyChon(kh.getSoDienThoai()));

        try {
            boolean kq = khachHangDAO.updateKhachHang(kh);
            if (!kq) {
                throw new Exception("Cập nhật thông tin thất bại! Không tìm thấy mã khách hàng.");
            }
        } catch (SQLException e) {
            throw new Exception(dichLoiCsdl(e));
        }
    }
    
    /**
     * Nghiệp vụ tính điểm: Cứ 50.000đ = 1 điểm tích lũy
     */
    public int tinhDiemTichLuy(BigDecimal tongTienThanhToan) {
        if (tongTienThanhToan == null || tongTienThanhToan.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return tongTienThanhToan.divideToIntegralValue(BigDecimal.valueOf(50000)).intValue();
    }
    
    /**
     * Nghiệp vụ quy đổi: 1 điểm = 1.000đ giảm giá
     */
    public BigDecimal quyDoiDiemThanhTien(int diemSuDung) {
        if (diemSuDung <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(diemSuDung * 1000L);
    }
    
    /**
     * Nghiệp vụ cộng điểm sau khi thanh toán: sử dụng hàm congDiem() sẵn có trong Entity
     */
    public void congDiemSauThanhToan(String maKH, int diemThem) throws Exception {
        KhachHang kh = timKhachHangTheoMaHoacSDT(maKH);
        if (kh == null) {
            throw new Exception("Không tìm thấy khách hàng để tích điểm!");
        }
        kh.congDiem(diemThem);
        try {
            khachHangDAO.updateDiemTichLuy(kh.getMaKH(), kh.getDiemTichLuy());
        } catch (SQLException e) {
            throw new Exception("Lỗi CSDL khi cập nhật điểm: " + e.getMessage());
        }
    }
    
    /**
     * Nghiệp vụ trừ điểm: sử dụng hàm truDiem() sẵn có trong Entity
     */
    public void truDiemTichLuy(String maKH, int diemTru) throws Exception {
        KhachHang kh = timKhachHangTheoMaHoacSDT(maKH);
        if (kh == null) {
            throw new Exception("Không tìm thấy thông tin khách hàng để trừ điểm!");
        }
        
        // Gọi hàm nghiệp vụ truDiem() trong chính Entity KhachHang
        boolean hopLe = kh.truDiem(diemTru);
        if (!hopLe) {
            throw new Exception("Số điểm yêu cầu trừ (" + diemTru + ") không hợp lệ hoặc vượt quá số điểm hiện có (" + kh.getDiemTichLuy() + ")!");
        }

        try {
            khachHangDAO.updateDiemTichLuy(maKH, kh.getDiemTichLuy());
        } catch (SQLException e) {
            throw new Exception("Lỗi khi cập nhật điểm: " + e.getMessage());
        }
    }
    
    /** Họ tên bắt buộc. Số điện thoại không bắt buộc; nếu nhập thì phải đủ 10 số, bắt đầu bằng 0. */
    private void validateThongTinKhachHang(KhachHang kh) throws Exception {
        if (kh == null || kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            throw new Exception("Họ và tên khách hàng không được để trống!");
        }
        String sdt = chuanHoaSdtTuyChon(kh.getSoDienThoai());
        if (sdt != null && !sdt.matches("^0[0-9]{9}$")) {
            throw new Exception("Số điện thoại không đúng định dạng (phải gồm 10 chữ số và bắt đầu bằng số 0)!");
        }
    }
    
    
}

