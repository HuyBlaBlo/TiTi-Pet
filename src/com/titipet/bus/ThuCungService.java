package com.titipet.bus;

import com.titipet.dao.ThuCungDAO;
import com.titipet.entity.ThuCung;

import java.sql.SQLException;
import java.util.List;

public class ThuCungService {
	private final ThuCungDAO thuCungDAO;

    public ThuCungService() {
        this.thuCungDAO = new ThuCungDAO();
    }

    public List<ThuCung> layDanhSachCard(String tuKhoa) throws Exception {
        return thuCungDAO.layDanhSachCard(tuKhoa);
    }

    public void themThuCung(ThuCung tc) throws Exception {
        validateThuCung(tc);

        // Tự động cấp mã nếu chưa có; mã tự sinh bị trùng (người khác lấy trước) thì sinh lại, tối đa 3 lần
        boolean tuSinhMa = tc.getMaThuCung() == null || tc.getMaThuCung().isBlank();
        for (int lan = 1; ; lan++) {
            if (tuSinhMa) tc.setMaThuCung(thuCungDAO.phatSinhMaThuCungTuDong());
            try {
                if (!thuCungDAO.themThuCung(tc)) {
                    throw new SQLException("Thêm hồ sơ thú cưng thất bại!");
                }
                return;
            } catch (SQLException e) {
                if (tuSinhMa && lan < 3 && (e.getErrorCode() == 2627 || e.getErrorCode() == 2601)) continue;
                throw e;
            }
        }
    }

    public void capNhatThuCung(ThuCung tc) throws Exception {
        if (tc == null || tc.getMaThuCung() == null || tc.getMaThuCung().isBlank()) {
            throw new IllegalArgumentException("Không xác định được thú cưng cần cập nhật!");
        }
        validateThuCung(tc);

        boolean ok = thuCungDAO.capNhatThuCung(tc);
        if (!ok) {
            throw new SQLException("Cập nhật hồ sơ thú cưng thất bại!");
        }
    }

    /** Thú cưng của một khách hàng, dùng cho màn hình đặt lịch / tiếp nhận. */
    public List<ThuCung> layTheoKhachHang(String maKH) throws Exception {
        if (maKH == null || maKH.isBlank()) return List.of();
        return thuCungDAO.layTheoKhachHang(maKH);
    }

    public boolean thuocKhachHang(String maThuCung, String maKH) throws Exception {
        return thuCungDAO.thuocKhachHang(maThuCung, maKH);
    }

    public String sinhMaMoi() throws Exception {
        return thuCungDAO.phatSinhMaThuCungTuDong();
    }

    private void validateThuCung(ThuCung tc) {
        if (tc == null) {
            throw new IllegalArgumentException("Dữ liệu thú cưng không hợp lệ!");
        }
        if (tc.getTenThuCung() == null || tc.getTenThuCung().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên thú cưng!");
        }
        // canNang == 0: chưa biết cân nặng (lưu NULL). Đã nhập thì phải lớn hơn 0.
        if (tc.getCanNang() < 0 || Double.isNaN(tc.getCanNang())) {
            throw new IllegalArgumentException("Cân nặng phải lớn hơn 0 kg (hoặc để trống nếu chưa biết)!");
        }
        if (tc.getChuNuoi() == null || tc.getChuNuoi().getMaKH() == null || tc.getChuNuoi().getMaKH().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn chủ nuôi!");
        }
    }
}
