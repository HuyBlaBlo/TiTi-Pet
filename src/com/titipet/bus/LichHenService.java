
package com.titipet.bus;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.titipet.dao.LichHenDAO;
import com.titipet.entity.LichHen;

public class LichHenService {

    /** Giờ nhận lịch Spa trong ngày (khớp danh sách khung giờ trên màn hình đặt lịch). */
    public static final LocalTime GIO_MO_CUA = LocalTime.of(8, 0);
    public static final LocalTime GIO_DONG_CUA = LocalTime.of(20, 0);

    private final LichHenDAO lichHenDAO = new LichHenDAO();

    public java.util.List<com.titipet.entity.LichHen> traCuuTheoSoDienThoai(String soDienThoai)
            throws SQLException {
        return lichHenDAO.timLichTheoSoDienThoai(chuanHoaSoDienThoai(soDienThoai));
    }

    /**
     * Tra cứu lịch hẹn theo mã lịch, mã khách hàng, tên, số điện thoại hoặc tên thú cưng.
     * Để trống từ khóa thì trả về lịch của ngày hôm nay.
     */
    public List<LichHen> traCuu(String tuKhoa) throws SQLException {
        String kw = tuKhoa == null ? "" : tuKhoa.strip();
        if (kw.isEmpty()) return lichHenDAO.layLichHenTheoNgay(LocalDate.now());
        return lichHenDAO.timKiemLichHen(kw, null);
    }

    /** Quy tắc chung: số điện thoại Việt Nam phải có 10 số và bắt đầu bằng 0. */
    public static String chuanHoaSoDienThoai(String input) {
        String phone = input == null ? "" : input.strip();
        if (!phone.matches("0[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0.");
        }
        return phone;
    }

    /**
     * Đặt lịch hẹn mới. Kiểm tra nghiệp vụ tại BUS, còn kiểm tra thú cưng thuộc khách, thợ hoạt động và
     * trùng giờ nằm trong transaction của DAO (không phụ thuộc dữ liệu đã tải lên giao diện).
     * @return false nếu thợ Spa đã có lịch trùng khoảng thời gian phục vụ.
     */
    public boolean datLichHen(LichHen lich) throws SQLException {
        kiemTraThongTinDatLich(lich, LocalDateTime.now());
        return lichHenDAO.themLichHen(lich);
    }

    /** Quy tắc thuần, kiểm thử được không cần SQL Server. */
    public static void kiemTraThongTinDatLich(LichHen lich, LocalDateTime bayGio) {
        if (lich == null || lich.getKhachHang() == null || lich.getKhachHang().getMaKH() == null)
            throw new IllegalArgumentException("Vui lòng tìm và chọn khách hàng trước.");
        if (lich.getThuCung() == null || lich.getThuCung().getMaThuCung() == null)
            throw new IllegalArgumentException("Vui lòng chọn hoặc thêm thú cưng cho khách hàng.");
        if (lich.getThuCung().getChuNuoi() != null && lich.getThuCung().getChuNuoi().getMaKH() != null
                && !lich.getKhachHang().getMaKH().equals(lich.getThuCung().getChuNuoi().getMaKH()))
            throw new IllegalArgumentException("Thú cưng không thuộc khách hàng đã chọn.");
        if (lich.getDichVu() == null || lich.getDichVu().getMaDichVu() == null)
            throw new IllegalArgumentException("Vui lòng chọn dịch vụ dự kiến.");
        if (lich.getThoSpa() == null || lich.getThoSpa().getMaNV() == null)
            throw new IllegalArgumentException("Vui lòng chọn thợ Spa phụ trách.");
        LocalDateTime gio = lich.getThoiGianHen();
        if (gio == null) throw new IllegalArgumentException("Vui lòng chọn ngày và khung giờ hẹn.");
        if (gio.isBefore(bayGio)) throw new IllegalArgumentException("Thời gian hẹn không được ở trong quá khứ.");
        LocalTime t = gio.toLocalTime();
        if (t.isBefore(GIO_MO_CUA) || t.isAfter(GIO_DONG_CUA))
            throw new IllegalArgumentException("Chỉ nhận lịch trong khung giờ 08:00 - 20:00.");
    }

    /** Lịch chờ tiếp nhận hôm nay của một khách, để tránh tạo trùng khi khách đã đặt lịch nhưng đến như khách trực tiếp. */
    public List<LichHen> layLichChoHomNayCuaKhach(String maKH) throws SQLException {
        return lichHenDAO.layLichChoTiepNhanCuaKhach(maKH, LocalDate.now());
    }

    /** Báo sớm thợ Spa có bị trùng khoảng thời gian phục vụ hay không (không khóa dữ liệu). */
    public boolean thoSpaBiTrungLich(String maTho, LocalDateTime batDau, LocalDateTime ketThuc,
            String maLichBoQua) throws SQLException {
        return lichHenDAO.thoSpaBiTrungLich(maTho, batDau, ketThuc, maLichBoQua);
    }

    // Nghiệp vụ hủy lịch hẹn
    public boolean huyLichHen(String maLichHen) throws SQLException {

        if (maLichHen == null || maLichHen.trim().isEmpty()) {
            return false;
        }

        return lichHenDAO.huyLichHen(maLichHen);
    }

    /** Hủy lịch kèm lý do (khách hủy, vắng hẹn, ...). */
    public boolean huyLichHen(String maLichHen, String lyDo) throws SQLException {
        if (maLichHen == null || maLichHen.trim().isEmpty()) return false;
        return lichHenDAO.huyLichHen(maLichHen, lyDo);
    }
}
